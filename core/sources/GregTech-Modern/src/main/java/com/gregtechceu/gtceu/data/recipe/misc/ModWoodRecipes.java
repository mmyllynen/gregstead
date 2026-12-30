package com.gregtechceu.gtceu.data.recipe.misc;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.gregtechceu.gtceu.data.recipe.WoodTypeEntry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class ModWoodRecipes {
    private static final String BOP = "biomesoplenty";
    private static final List<String> SPECIES = List.of("origin_oak", "fir", "pine", "maple", "redwood",
            "mahogany", "jacaranda", "palm", "willow", "dead", "magic", "umbran", "hellbark", "empyreal");

    private static Item item(String namespace, String name) {
        return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(namespace, name));
    }

    static void addWoodTypes(List<WoodTypeEntry> entries) {
        for (String name : SPECIES) {
            String prefix = name + "_";
            if (item(BOP, prefix + "planks") == Items.AIR) continue;
            entries.add(new WoodTypeEntry.Builder(BOP, name)
                    .planks(item(BOP, prefix + "planks"), prefix + "planks")
                    .log(item(BOP, prefix + "log"))
                    .strippedLog(item(BOP, "stripped_" + prefix + "log"))
                    .wood(item(BOP, prefix + "wood"))
                    .strippedWood(item(BOP, "stripped_" + prefix + "wood"))
                    .door(item(BOP, prefix + "door"), prefix + "door")
                    .trapdoor(item(BOP, prefix + "trapdoor"), prefix + "trapdoor")
                    .slab(item(BOP, prefix + "slab"), prefix + "slab")
                    .fence(item(BOP, prefix + "fence"), prefix + "fence")
                    .fenceGate(item(BOP, prefix + "fence_gate"), prefix + "fence_gate")
                    .stairs(item(BOP, prefix + "stairs"), prefix + "stairs")
                    .boat(item(BOP, prefix + "boat"), prefix + "boat")
                    .chestBoat(item(BOP, prefix + "chest_boat"), prefix + "chest_boat")
                    .sign(item(BOP, prefix + "sign"), prefix + "sign")
                    .hangingSign(item(BOP, prefix + "hanging_sign"), prefix + "hanging_sign")
                    .button(item(BOP, prefix + "button"), prefix + "button")
                    .pressurePlate(item(BOP, prefix + "pressure_plate"), prefix + "pressure_plate")
                    .registerAllMaterialInfo().build());
        }
    }

    // Only the additional species belong in these recipes. Vanilla woods already
    // have matching drawers, and GT treated wood has separate processing rules.
    private static Ingredient drawerWood(boolean slab) {
        var items = new ArrayList<Item>();
        items.add(slab ? GTBlocks.RUBBER_SLAB.asItem() : GTBlocks.RUBBER_PLANK.asItem());
        for (String name : SPECIES) {
            Item wood = item(BOP, name + (slab ? "_slab" : "_planks"));
            if (wood != Items.AIR) items.add(wood);
        }
        return Ingredient.of(items.stream());
    }

    private static void drawers(RecipeOutput out, String size, Ingredient wood) {
        for (int count : new int[]{1, 2, 4}) {
            String id = size + "_drawers_" + count;
            Item result = item("storagedrawers", "oak_" + id);
            if (result == Items.AIR) continue;
            String[] pattern = switch (count) {
                case 1 -> new String[]{"WWW", " C ", "WWW"};
                case 2 -> new String[]{"WCW", "WWW", "WCW"};
                default -> new String[]{"CWC", "WWW", "CWC"};
            };
            VanillaRecipeHelper.addShapedRecipe(out, "mod_wood_" + id, new ItemStack(result, count),
                    pattern, 'W', wood, 'C', Tags.Items.CHESTS_WOODEN);
        }
    }

    static void register(RecipeOutput out) {
        if (item("storagedrawers", "oak_full_drawers_1") != Items.AIR) {
            Ingredient planks = drawerWood(false);
            drawers(out, "full", planks);
            drawers(out, "half", drawerWood(true));
            Item trim = item("storagedrawers", "oak_trim");
            if (trim != Items.AIR) {
                VanillaRecipeHelper.addShapedRecipe(out, "mod_wood_trim", new ItemStack(trim, 4),
                        "WSW", "SWS", "WSW", 'W', planks, 'S', Tags.Items.RODS_WOODEN);
            }
        }

        for (DyeColor color : DyeColor.values()) {
            String name = color.getSerializedName();
            Item chaise = item("mcwfurnitures", name + "_chaise");
            if (chaise != Items.AIR) {
                VanillaRecipeHelper.addShapedRecipe(out, "macaw_" + name + "_chaise", new ItemStack(chaise, 4),
                        "CCC", "W W", 'C', item("minecraft", name + "_wool"), 'W', ItemTags.PLANKS);
            }
        }
        Item sled = item("mcwholidays", "wooden_sled");
        if (sled != Items.AIR) {
            VanillaRecipeHelper.addShapedRecipe(out, "macaw_wooden_sled", new ItemStack(sled),
                    "SWW", " SS", 'S', Items.STICK, 'W', ItemTags.WOODEN_SLABS);
        }
    }

    static void removeOriginals(Consumer<Identifier> remove) {
        for (DyeColor color : DyeColor.values()) {
            String name = color.getSerializedName() + "_chaise";
            if (item("mcwfurnitures", name) != Items.AIR) remove.accept(Identifier.fromNamespaceAndPath("mcwfurnitures", name));
        }
        if (item("mcwholidays", "wooden_sled") != Items.AIR) remove.accept(Identifier.parse("mcwholidays:wooden_sled"));
    }
}
