package de.joh.fnc.common.init;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.common.item.*;
import de.joh.fnc.common.item.material.ToolMaterials;
import de.joh.tnl.api.item.CurioRegistry;
import de.joh.tnl.api.item.CurioSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Init of all mod items.
 * @author Joh0210
 */
public class ItemInit {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, FactionsAndCuriosities.MOD_ID);

    /**
     * Must be declared before the items, because it is filled while they are registered.
     */
    private static final CurioRegistry CURIOS = new CurioRegistry(ITEMS, true);

    public static final DeferredHolder<Item, Item> DEBUG_ROD = ITEMS.register("debug_orb_wild_magic", DebugOrbWildMagicItem::new);
    public static final DeferredHolder<Item, Item> DEBUG_ROD_SPELL_ADJUSTMENT = ITEMS.register("debug_orb_spell_adjustment", DebugOrbSpellAdjustmentItem::new);
    public static final DeferredHolder<Item, Item> DEBUG_ROD_SMITE = ITEMS.register("debug_orb_smite", DebugOrbSmiteItem::new);
    public static final DeferredHolder<Item, Item> SHIELD_ICON = ITEMS.register("shield_icon", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> DICE = ITEMS.register("dice_six", () -> new DiceItem(6));
    public static final DeferredHolder<Item, Item> DICE_20 = ITEMS.register("dice_twenty", () -> new DiceItem(20));
    public static final DeferredHolder<Item, Item> MISCHIEF_HELMET = ITEMS.register("mischief_helmet", () -> new MischiefArmorItem(ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> MISCHIEF_CHESTPLATE = ITEMS.register("mischief_chestplate", () -> new MischiefArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final DeferredHolder<Item, Item> MISCHIEF_LEGGING = ITEMS.register("mischief_legging", () -> new MischiefArmorItem(ArmorItem.Type.LEGGINGS));
    public static final DeferredHolder<Item, Item> MISCHIEF_BOOTS = ITEMS.register("mischief_boots", () -> new MischiefArmorItem(ArmorItem.Type.BOOTS));
    public static final DeferredHolder<Item, Item> BLACK_CAT_BRACELET = registerCurio("black_cat_bracelet", CurioSlot.BRACELET, BlackCatBraceletItem::new);
    public static final DeferredHolder<Item, Item> SECOND_PROTECTION_RING = registerCurio("second_protection_ring", CurioSlot.RING, () -> new SecondChanceItem(SecondChanceItem.Type.PROTECTION));
    public static final DeferredHolder<Item, Item> FRENZY_RING = registerCurio("frenzy_ring", CurioSlot.RING, () -> new FrenzyItem(false));
    public static final DeferredHolder<Item, Item> FRENZY_RING_MAJOR = registerCurio("frenzy_ring_greater", CurioSlot.RING, () -> new FrenzyItem(true));
    public static final DeferredHolder<Item, Item> HEAVY_WEAPON_RING = registerCurio("heavy_weapon_ring", CurioSlot.RING, () -> new HeavyWeaponRingItem(false));
    public static final DeferredHolder<Item, Item> HEAVY_WEAPON_RING_GREATER = registerCurio("heavy_weapon_ring_greater", CurioSlot.RING, () -> new HeavyWeaponRingItem(true));
    public static final DeferredHolder<Item, Item> TIME_BELT = registerCurio("time_belt", CurioSlot.BELT, TimeBeltItem::new);
    public static final DeferredHolder<Item, Item> GLASS_CANNON_BELT = registerCurio("glass_cannon_belt", CurioSlot.BELT, () -> new DamageAdjustmentBeltItem(true));
    public static final DeferredHolder<Item, Item> STURDY_BELT = registerCurio("sturdy_belt", CurioSlot.BELT, () -> new DamageAdjustmentBeltItem(false));
    public static final DeferredHolder<Item, Item> AURA_FRAUD_RING = registerCurio("aura_fraud_ring", CurioSlot.RING, AuraFraudItem::new);
    public static final DeferredHolder<Item, Item> SECOND_ATTACK_RING = registerCurio("second_attack_ring", CurioSlot.RING, () -> new SecondChanceItem(SecondChanceItem.Type.ATTACK));
    public static final DeferredHolder<Item, Item> SECOND_DROP_RING = registerCurio("second_drop_ring", CurioSlot.RING, () -> new SecondChanceItem(SecondChanceItem.Type.POTION));
    public static final DeferredHolder<Item, Item> BLOOD_LUST_BRACELET = registerCurio("blood_lust_bracelet", CurioSlot.BRACELET, BloodLustBraceletItem::new);
    public static final DeferredHolder<Item, Item> SMITING_RING = registerCurio("smiting_ring", CurioSlot.RING, SmitingRingItem::new);
    public static final DeferredHolder<Item, Item> FOUR_LEAF_CLOVER_RING = registerCurio("four_leaf_clover_ring", CurioSlot.RING, FourLeafCloverRingItem::new);
    public static final DeferredHolder<Item, Item> DECK_OF_MANY = ITEMS.register("deck_of_many", DeckOfManyItem::new);
    public static final DeferredHolder<Item, Item> WILD_PICKAXE = ITEMS.register("wild_pickaxe", WildPickaxeItem::new);
    public static final DeferredHolder<Item, Item> RING_OF_WILD_LUCK = registerCurio("ring_of_wild_luck", CurioSlot.RING, RingOfWildLuckItem::new);
    public static final DeferredHolder<Item, Item> LUCKY_HORSESHOE = registerCurio("lucky_horseshoe", CurioSlot.NECKLACE, LuckyHorseshoeItem::new);
    public static final DeferredHolder<Item, Item> GLITTERING_POTATO = ITEMS.register("glittering_potato", GlitteringPotatoItem::new);
    public static final DeferredHolder<Item, Item> BRIMSTONE_SWORD = ITEMS.register("brimstone_sword", () -> new PaladinSwordItem(ToolMaterials.LIVE_RIP, 2, -2.4F, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredHolder<Item, Item> SACRIFICIAL_DAGGER = ITEMS.register("sacrificial_dagger", SacrificialDaggerItem::new);
    public static final DeferredHolder<Item, Item> SACRIFICE_BRACELET = registerCurio("sacrifice_bracelet", CurioSlot.BRACELET, SacrificeBraceletItem::new);
    public static final DeferredHolder<Item, Item> BLOOD_PACT = registerCurio("blood_pact", CurioSlot.RING, BloodPactItem::new);

    public static final DeferredHolder<Item, Item> DIVINE_HELMET = ITEMS.register("divine_helmet", () -> new DivineArmorItem(ArmorItem.Type.HELMET));
    public static final DeferredHolder<Item, Item> DIVINE_CHESTPLATE = ITEMS.register("divine_chestplate", () -> new DivineArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final DeferredHolder<Item, Item> DIVINE_LEGGING = ITEMS.register("divine_legging", () -> new DivineArmorItem(ArmorItem.Type.LEGGINGS));
    public static final DeferredHolder<Item, Item> DIVINE_BOOTS = ITEMS.register("divine_boots", () -> new DivineArmorItem(ArmorItem.Type.BOOTS));


    public static final DeferredHolder<Item, Item> BLESSED_BOW = ITEMS.register("blessed_bow", BlessedBowItem::new);

    static {
        // The tiers of one item
        CURIOS.family(FRENZY_RING, FRENZY_RING_MAJOR);
        CURIOS.family(HEAVY_WEAPON_RING, HEAVY_WEAPON_RING_GREATER);
        // With Dragon Magic on both belts, they would raise the dealt and lower the taken damage at the same time
        CURIOS.family(GLASS_CANNON_BELT, STURDY_BELT);
        // Exception to "every curio only once": every worn pact holds its own items and has its own health cost
        CURIOS.stackable(BLOOD_PACT);
    }

    /**
     * Registers an item that can be equipped in the given Curios slot. The data generators add it to the item tag of
     * the slot, and they fail for every ICurioItem that is registered without a slot.
     */
    private static DeferredHolder<Item, Item> registerCurio(String name, CurioSlot slot, Supplier<? extends Item> item) {
        return CURIOS.register(name, slot, item);
    }

    /**
     * @return the Curios slot of every item that was registered with {@link #registerCurio}, in registration order
     */
    public static Map<DeferredHolder<Item, Item>, CurioSlot> getCurioSlots() {
        return CURIOS.getSlots();
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
