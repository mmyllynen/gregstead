package com.firemerald.additionalplacements.common.neoforge;

import java.util.Arrays;
import java.util.EnumSet;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

@EventBusSubscriber
public final class MacawHeightmaps {
    private static final TagKey<Block> STRUCTURAL = TagKey.create(Registries.BLOCK,
            Identifier.parse("additionalplacements:macaw_roof_supports"));
    private static final EnumSet<Types> MAPS = EnumSet.of(
            Types.MOTION_BLOCKING, Types.MOTION_BLOCKING_NO_LEAVES, Types.OCEAN_FLOOR);

    // Saved heightmaps survive tag changes. Repair before the server sends the chunk.
    // Only read the chunk itself: neighboring chunks may not yet be accessible here.
    @SubscribeEvent
    public static void onLoad(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide() || event.isNewChunk()) return;
        var chunk = event.getChunk();
        for (var section : chunk.getSections()) {
            if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(STRUCTURAL))) continue;

            long[][] before = new long[MAPS.size()][];
            int i = 0;
            for (var type : MAPS) {
                before[i++] = chunk.getOrCreateHeightmapUnprimed(type).getRawData().clone();
            }
            Heightmap.primeHeightmaps(chunk, MAPS);
            i = 0;
            for (var type : MAPS) {
                if (!Arrays.equals(before[i++], chunk.getOrCreateHeightmapUnprimed(type).getRawData())) {
                    chunk.markUnsaved();
                    break;
                }
            }
            return;
        }
    }
}
