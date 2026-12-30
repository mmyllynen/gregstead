package regression;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static regression.MachineStateProbe.check;

/** Read-only crafting, machine and EMI checks against the loaded pack. */
final class WoodProbe {
    static final String BOP = "biomesoplenty:";
    static final String SD = "storagedrawers:";
    static final String[] MOD = "origin_oak fir pine maple redwood mahogany jacaranda palm willow dead magic umbran hellbark empyreal".split(" ");
    static final String[] VANILLA = "oak spruce birch jungle acacia dark_oak bamboo cherry mangrove crimson warped pale_oak".split(" ");
    final List<String> failures = new ArrayList<>();
    int cases;

    static Item item(String id) {
        Item result = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
        check(result != Items.AIR, "unknown item " + id);
        return result;
    }

    void expect(boolean ok, String detail) {
        cases++;
        if (!ok) failures.add(detail);
    }

    void craft(ServerLevel level, String output, int count, String grid, Item wood, Item other) {
        var stacks = new ArrayList<ItemStack>();
        for (char c : grid.replace("/", "").toCharArray()) {
            stacks.add(c == ' ' ? ItemStack.EMPTY : new ItemStack(c == 'W' ? wood : other));
        }
        int width = grid.split("/")[0].length();
        var input = CraftingInput.of(width, stacks.size()/width, stacks);
        var matches = level.getServer().getRecipeManager().recipeMap()
                .getRecipesFor(RecipeType.CRAFTING, input, level).toList();
        var result = matches.isEmpty() ? ItemStack.EMPTY : matches.getFirst().value().assemble(input);
        expect(matches.size()==1 && result.is(item(output)) && result.getCount()==count,
                wood+" + "+other+" "+grid+" -> "+result+" expected "+count+" "+output+" "+matches.stream().map(h -> h.id().identifier()).toList());
    }

    void drawers(ServerLevel level, String wood, String result) {
        for (boolean half : new boolean[]{true,false}) {
            String id = SD+result+(half ? "_half" : "_full")+"_drawers_";
            Item material = item(wood+(half ? "_slab" : "_planks"));
            craft(level,id+1,1,"WWW/ X /WWW",material,Items.CHEST);
            craft(level,id+2,2,"WXW/WWW/WXW",material,Items.CHEST);
            craft(level,id+4,4,"XWX/WWW/XWX",material,Items.CHEST);
        }
        craft(level,SD+result+"_trim",4,"WXW/XWX/WXW",item(wood+"_planks"),Items.STICK);
    }

    void machine(ServerLevel level, GTRecipeType type, String input, int in, String output, int out) {
        var cap = ItemRecipeCapability.CAP;
        var source = new ItemStack(item(input), in);
        var target = new ItemStack(item(output), out);
        boolean found = level.getServer().getRecipeManager().recipeMap().byType(type).stream()
                .map(RecipeHolder::value).anyMatch(r ->
                    r.getInputContents(cap).stream().anyMatch(c -> c.content instanceof SizedIngredient i &&
                            i.count()==in && i.ingredient().test(source)) &&
                    r.getOutputContents(cap).stream().anyMatch(c -> c.content instanceof SizedIngredient i &&
                            i.count()==out && i.ingredient().test(target)));
        expect(found,type+" "+source+" -> "+target);
    }

    void server(ServerLevel level) {
        var saw = BuiltInRegistries.ITEM.getTagOrEmpty(ToolHelper.getToolFromSymbol('s').craftingTags.getFirst())
                .iterator().next().value();
        for (String id : List.of("gtceu:treated_wood_planks", "gtceu:treated_wood_slab", BOP+"fir_log", "minecraft:stone")) {
            ItemStack w = new ItemStack(item(id));
            var grid = CraftingInput.of(3,3,List.of(w,w,w,ItemStack.EMPTY,new ItemStack(Items.CHEST),ItemStack.EMPTY,w,w,w));
            expect(level.getServer().getRecipeManager().recipeMap().getRecipesFor(RecipeType.CRAFTING, grid, level)
                    .noneMatch(h -> h.value().assemble(grid).is(item(SD+"oak_full_drawers_1")) ||
                            h.value().assemble(grid).is(item(SD+"oak_half_drawers_1"))), "invalid drawer material "+id);
        }
        for (String name : VANILLA) drawers(level,"minecraft:"+name,name);
        drawers(level,"gtceu:rubber","oak");
        for (String name : MOD) {
            String wood = BOP+name;
            drawers(level,wood,"oak");
            craft(level,wood+"_planks",4,"W",item(wood+"_log"),Items.AIR);
            craft(level,wood+"_planks",6,"X/W",item(wood+"_log"),saw);
            craft(level,wood+"_slab",2,"XW",item(wood+"_planks"),saw);
            craft(level,wood+"_door",3,"WW/WW/WW",item(wood+"_planks"),Items.AIR);
            for (String form : List.of("log","wood")) {
                String stripped = BOP+"stripped_"+name+"_"+form;
                machine(level,LATHE_RECIPES,wood+"_"+form,1,stripped,1);
                machine(level,CUTTER_RECIPES,wood+"_"+form,1,wood+"_planks",6);
                machine(level,CUTTER_RECIPES,stripped,1,wood+"_planks",6);
            }
            machine(level,CUTTER_RECIPES,wood+"_planks",1,wood+"_slab",2);
            machine(level,ASSEMBLER_RECIPES,wood+"_planks",3,wood+"_stairs",4);
        }
        for (DyeColor color : DyeColor.values()) {
            String name = color.getSerializedName();
            for (Item plank : List.of(Items.OAK_PLANKS,item(BOP+"fir_planks"))) {
                craft(level,"mcwfurnitures:"+name+"_chaise",4,"XXX/W W",plank,item("minecraft:"+name+"_wool"));
            }
        }
        for (Item slab : List.of(Items.SPRUCE_SLAB,item(BOP+"fir_slab"))) {
            craft(level,"mcwholidays:wooden_sled",1,"XWW/ XX",slab,Items.STICK);
        }
        expect(level.getServer().levelKeys().stream().anyMatch(k -> k.identifier().toString().equals("gregstead_mushroom:vanilla")), "Mushroom Dimension");
    }

    void emi(String input, String output) {
        var target = item(output);
        expect(EmiApi.getRecipeManager().getRecipesByInput(EmiStack.of(item(input))).stream()
            .anyMatch(r -> r.getOutputs().stream().anyMatch(s -> s.getKey()==target)), "EMI "+input+" -> "+output);
    }

    static void run(Minecraft mc) {
        var p = new WoodProbe();
        try {
            var server = mc.getSingleplayerServer();
            check(server.getWorldData().getLevelName().equals("Gregstead-Regression"),"world");
            server.submit(() -> { p.server(server.overworld()); return true; }).join();
            p.emi("gtceu:rubber_planks",SD+"oak_trim");
            p.emi("gtceu:rubber_slab",SD+"oak_half_drawers_1");
            p.emi(BOP+"fir_planks","mcwfurnitures:red_chaise");
            p.emi(BOP+"fir_slab","mcwholidays:wooden_sled");
            for (String name : MOD) {
                p.emi(BOP+name+"_planks",SD+"oak_full_drawers_1");
                p.emi(BOP+name+"_slab",SD+"oak_half_drawers_4");
                p.emi(BOP+name+"_log",BOP+name+"_planks");
            }
        } catch (Throwable ex) {
            p.failures.add(ex.toString());
            ex.printStackTrace();
        }
        MachineStateProbe.write("wood-results.txt",(p.failures.isEmpty() ? "PASS" : "FAIL")+" checks="+p.cases+
            " failures="+p.failures.size()+"\n"+String.join("\n",p.failures));
    }
}
