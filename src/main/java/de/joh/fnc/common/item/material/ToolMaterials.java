package de.joh.fnc.common.item.material;

import com.mna.items.ItemInit;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class ToolMaterials {
    public static final SimpleTier WILD = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 1.0F, 17,
            () -> Ingredient.of(Items.NETHERITE_INGOT));

    public static final SimpleTier LIVE_RIP = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 1902, 9.0F, 3.0F, 26,
            () -> Ingredient.of(ItemInit.BRIMSTONE_CHARM.get()));

    //todo:
//    public static final SimpleTier BRIMSTONE = new SimpleTier(
//            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2902, 9.0F, 7.0F, 19,
//            () -> Ingredient.of(ItemInit.BRIMSTONE_CHARM.get()));
}
