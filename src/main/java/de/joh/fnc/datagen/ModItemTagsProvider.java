package de.joh.fnc.datagen;

import de.joh.fnc.common.init.ItemInit;
import de.joh.fnc.common.util.RLoc;
import de.joh.fnc.FactionsAndCuriosities;
import de.joh.tnl.api.datagen.MnaItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author Joh0210
 */
public class ModItemTagsProvider extends MnaItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, FactionsAndCuriosities.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        List<Item> modItems = DataGenerators.itemEntries().map(DeferredHolder::get).toList();
        addCurioSlotTags(ItemInit.getCurioSlots(), modItems);
        addRelicTag(modItems);
        addEquipmentTags();

        // Reagent of the rituals pact and twisted_fealty
        tag(ItemTags.create(RLoc.create("paladin_equipment"))).add(Items.SHIELD, Items.IRON_SWORD);

        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("mna", "battlemage_amulet_valid_swords"))).add(ItemInit.BRIMSTONE_SWORD.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("mna", "cannon_hundredpct_boost"))).add(ItemInit.BRIMSTONE_SWORD.get());
    }

    /**
     * Vanilla only allows enchantments for items in these tags (they are part of the {@code minecraft:enchantable} tags).
     */
    private void addEquipmentTags() {
        tag(ItemTags.HEAD_ARMOR).add(ItemInit.MISCHIEF_HELMET.get(), ItemInit.DIVINE_HELMET.get());
        tag(ItemTags.CHEST_ARMOR).add(ItemInit.MISCHIEF_CHESTPLATE.get(), ItemInit.DIVINE_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR).add(ItemInit.MISCHIEF_LEGGING.get(), ItemInit.DIVINE_LEGGING.get());
        tag(ItemTags.FOOT_ARMOR).add(ItemInit.MISCHIEF_BOOTS.get(), ItemInit.DIVINE_BOOTS.get());

        tag(ItemTags.SWORDS).add(ItemInit.BRIMSTONE_SWORD.get());
        tag(ItemTags.PICKAXES).add(ItemInit.WILD_PICKAXE.get());
        tag(ItemTags.BOW_ENCHANTABLE).add(ItemInit.BLESSED_BOW.get());
        tag(ItemTags.DURABILITY_ENCHANTABLE).add(ItemInit.BLESSED_BOW.get());
    }
}
