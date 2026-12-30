package regression;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;

import static regression.MachineStateProbe.check;

/** Existing-world upgrade test. Install with the old mod, then verify after restart. */
final class RoofProbe {
    private static final String[] ROOFS = {
        "mcwroofs:deepslate_lower_roof", "mcwroofs:deepslate_upper_lower_roof",
        "mcwpaths:stone_running_bond_slab", "mcwpaths:stone_running_bond_stairs",
        "minecraft:bricks", "mcwpaths:stone_running_bond_slab"
    };

    static void run(Minecraft mc, String mode) {
        if (!mode.matches("[a-z-]+")) throw new IllegalArgumentException(mode);
        var server = mc.getSingleplayerServer();
        var out = new StringBuilder();
        try {
            check(server.getWorldData().getLevelName().equals("Gregstead-Regression"), "world");
            boolean install = mode.equals("install");
            boolean baseline = mode.equals("baseline");
            server.submit(() -> {
                var level = server.overworld();
                if (install) {
                    for (var pos : BlockPos.betweenClosed(12, 175, 8, 18, 182, 12)) {
                        check(level.isEmptyBlock(pos), "occupied " + pos);
                    }
                    for (String id : ROOFS) {
                        check(BuiltInRegistries.BLOCK.getValue(Identifier.parse(id)) != Blocks.AIR, id);
                    }
                }
                for (int i = 0; i <= ROOFS.length; i++) {
                    for (int z = 8; z <= 12; z++) {
                        var floor = new BlockPos(12+i, 175, z);
                        var roof = floor.above(6);
                        if (install) {
                            level.setBlock(floor, Blocks.SEA_LANTERN.defaultBlockState(), 3);
                            if (i < ROOFS.length) {
                                var block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(ROOFS[i]));
                                level.setBlock(roof, block.defaultBlockState(), 3);
                                if (i == 2 || i == 5) level.setBlock(roof.below(2), block.defaultBlockState(), 3);
                                if (i == 5) level.setBlock(roof.above(), Blocks.GRAVEL.defaultBlockState(), 3);
                            }
                            continue;
                        }
                        int height = i == 6 || (baseline && i < 4) ? 176 : i == 5 ? 183 : 182;
                        for (var type : new Types[]{Types.MOTION_BLOCKING,Types.MOTION_BLOCKING_NO_LEAVES,Types.OCEAN_FLOOR}) {
                            int actual = level.getHeight(type, floor.getX(), z);
                            if (z == 10) out.append(i+" "+type+" "+actual+"\n");
                            check(height == actual, floor+" "+type+" "+actual+" expected "+height);
                        }
                        if (mode.equals("toggle") && i == 0 && z == 10) {
                            var state = level.getBlockState(roof);
                            level.setBlock(roof, Blocks.AIR.defaultBlockState(), 3);
                            try {
                                check(level.getHeight(Types.MOTION_BLOCKING,12,z)==176,"removed");
                            } finally {
                                level.setBlock(roof,state,3);
                            }
                            check(level.getHeight(Types.MOTION_BLOCKING,12,z)==182,"replaced");
                        }
                        var precipitation = level.precipitationAt(floor.above());
                        if (!baseline) check((precipitation == net.minecraft.world.level.biome.Biome.Precipitation.NONE) == (i != 6), "weather "+floor+" "+precipitation);
                        if (z == 10) out.append("weather "+precipitation+" rain="+level.isRainingAt(floor.above())+"\n");
                    }
                }
                return true;
            }).join();
            if (!install) {
                try (var renderer = new WeatherEffectRenderer()) {
                    var weather = new WeatherRenderState();
                    renderer.extractRenderState(mc.level, 1, mc.player.getEyePosition(), weather);
                    var columns = new java.util.ArrayList<>(weather.rainColumns);
                    columns.addAll(weather.snowColumns);
                    int covered = 0, open = 0;
                    for (var c : columns) {
                        if (c.x()<12 || c.x()>18 || c.z()<8 || c.z()>12) continue;
                        int y = mc.level.getHeight(Types.MOTION_BLOCKING,c.x(),c.z());
                        check(c.bottomY()==y,"renderer vs particle height");
                        if(c.x()==18) {check(y==176,"outside");open++;}
                        else {check(y==(baseline && c.x()<16 ? 176 : c.x()==17 ? 183 : 182),"inside "+c);covered++;}
                    }
                    out.append("covered="+covered+" open="+open+" rain="+weather.rainColumns.size()+" snow="+weather.snowColumns.size()+"\n");
                    check(covered>0 && open>0,"camera");
                    if (mode.startsWith("all-")) {
                        check(covered == 30 && open == 5, "look straight up from 15.5 176 10.5");
                        check(!weather.snowColumns.isEmpty() && !weather.rainColumns.isEmpty(), "mixed weather");
                        var iris = Class.forName("net.irisshaders.iris.Iris");
                        var config = iris.getMethod("getIrisConfig").invoke(null);
                        boolean shaders = (boolean) config.getClass().getMethod("areShadersEnabled").invoke(config);
                        check(shaders == mode.endsWith("-on"), "shader mode");
                    }
                }
            }
            MachineStateProbe.write("roof-"+mode+".txt","PASS\n"+out);
        } catch(Throwable ex) {
            MachineStateProbe.write("roof-"+mode+".txt","FAIL "+ex+"\n"+out);
            ex.printStackTrace();
        }
    }
}
