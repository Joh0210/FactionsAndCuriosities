package de.joh.fnc.common.util;

import de.joh.fnc.api.event.ShouldCauseWildMagicEvent;
import de.joh.fnc.api.util.BloodMagicHelper;
import de.joh.fnc.api.util.FinalRestHelper;
import de.joh.fnc.common.effect.smite.DispellingSmite;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.spell.component.HeartburnComponent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * This file creates the entire Common Configs of this mod.
 * @author Joh0210
 */
public class CommonConfig {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.ConfigValue<Boolean> LIVING_BOMB_BREAK_BLOCKS;

    /**
     * How many ticks should be waited, till Wild Magic can be applied again?
     */
    public static final ModConfigSpec.ConfigValue<Integer> WILD_MAGIC_COOLDOWN;

    /**
     * How likely is a wild magic effect if the target is part of the Wild Faction?
     * @see ShouldCauseWildMagicEvent
     */
    public static final ModConfigSpec.ConfigValue<Integer> WILD_MAGIC_CHANCE;

    /**
     * How likely is a wild magic effect when the Target has a Wild Magic Potion Effect ({@link EffectInit#GOOD_WILD_MAGIC}, {@link EffectInit#WILD_MAGIC}, {@link EffectInit#BAD_WILD_MAGIC})?
     * @see ShouldCauseWildMagicEvent
     */
    public static final ModConfigSpec.ConfigValue<Integer> FORCED_WILD_MAGIC_CHANCE;

    /**
     * How many HP should be healed with the Glittering Potato?
     */
    public static final ModConfigSpec.ConfigValue<Integer> GLITTERING_POTATO_HEAL_AMOUNT;

    /**
     * How likely is it for the Glittering Potato to explode?
     */
    public static final ModConfigSpec.ConfigValue<Integer> GLITTERING_POTATO_HURT_CHANCE;

    /**
     * How likely is the Second Chance Trigger of an SecondChance-Ring
     * @see de.joh.fnc.common.item.SecondChanceItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SECOND_CHANCE;

    /**
     * Additional, independent chance (in %) of every roll of a SecondChance-Ring with Dragon Magic
     * @see de.joh.fnc.common.item.SecondChanceItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SECOND_CHANCE_DRAGON_MAGIC;

    /**
     * Cooldown of the Second Chance Items
     * @see de.joh.fnc.common.item.SecondChanceItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SECOND_CHANCE_COOLDOWN;

    /**
     * How likely is it for the Glittering Potato to explode?
     */
    public static final ModConfigSpec.ConfigValue<Integer> BLOOD_LUST_BRACELET_DURATION;

    /**
     * What is the maximum amount of Damage Smites can do in total (Smite Stacking included)
     */
    public static final ModConfigSpec.ConfigValue<Integer> MAX_SMITE_DAMAGE;

    /**
     * Duration of Smite Effects (in s)
     */
    public static final ModConfigSpec.ConfigValue<Integer>  SMITE_DURATION;

    /**
     * Frenzy Dmg Boost (in %)
     */
    public static final ModConfigSpec.ConfigValue<Integer>  FRENZY_BOOST;

    /**
     * By which factor does Dragon Magic multiply the duration of the Frenzy granted by the Frenzy Rings
     * @see de.joh.fnc.common.item.FrenzyItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> FRENZY_RING_DRAGON_MAGIC_DURATION_MULTIPLIER;

    /**
     * How likely (in %) does the Ring of the Four Leaf Clover with Dragon Magic also block BAD Wild Magic/Spell Adjustment Effects
     * @see de.joh.fnc.common.item.FourLeafCloverRingItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> FOUR_LEAF_CLOVER_RING_DRAGON_MAGIC_BAD_PROTECTION_CHANCE;

    /**
     * Looting and Fortune levels the Lucky Horseshoe always grants, independent of the Wild Magic Luck
     * @see de.joh.fnc.common.item.LuckyHorseshoeItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> LUCKY_HORSESHOE_BASE_BONUS;

    /**
     * How many levels of Wild Magic Luck grant one additional level of Looting and Fortune at the Lucky Horseshoe
     * @see de.joh.fnc.common.item.LuckyHorseshoeItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> LUCKY_HORSESHOE_LUCK_PER_LEVEL;

    /**
     * Maximum number of Looting and Fortune levels the Wild Magic Luck adds at the Lucky Horseshoe (before Dragon Magic)
     * @see de.joh.fnc.common.item.LuckyHorseshoeItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> LUCKY_HORSESHOE_MAX_LUCK_BONUS;

    /**
     * By which factor (in %) does Dragon Magic multiply the bonus of the Lucky Horseshoe
     * @see de.joh.fnc.common.item.LuckyHorseshoeItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> LUCKY_HORSESHOE_DRAGON_MAGIC_FACTOR;

    /**
     * By how much does the Belt of Time extend durations (in %)
     * @see de.joh.fnc.common.item.TimeBeltItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> TIME_BELT_DURATION_BOOST;

    /**
     * By how much does the Smiting Ring raise the maximum Damage of Smites
     * @see de.joh.fnc.common.item.SmitingRingItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SMITING_RING_MAX_DAMAGE_BONUS;

    /**
     * By how much does the Smiting Ring raise the maximum Damage of Smites additionally with Dragon Magic
     * @see de.joh.fnc.common.item.SmitingRingItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SMITING_RING_DRAGON_MAGIC_MAX_DAMAGE_BONUS;

    /**
     * By how much (in percentage points) does Dragon Magic raise the damage bonus of the Heavy Weapon Rings additionally
     * @see de.joh.fnc.common.item.HeavyWeaponRingItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> HEAVY_WEAPON_RING_DRAGON_MAGIC_DAMAGE_BONUS;

    /**
     * Determines the factor by which Dispelling Smite's magnitude is increased when determining whether a mob effect can be removed.
     * <br> Duration (in s) * Amplifier <= Spell-Magnitude * this Factor
     * <br> -> If the equation is True, the effect can be removed
     * @see DispellingSmite
     */
    public static final ModConfigSpec.ConfigValue<Integer>  DISPELLING_SMITE_MAGNITUDE_MOD;

    /**
     * Share of the maximum health (in %) that Heartburn costs when the caster targets itself.
     * @see HeartburnComponent
     */
    public static final ModConfigSpec.ConfigValue<Integer> HEARTBURN_SELF_COST;

    /**
     * Share of the maximum health (in %) that Heartburn costs when it targets another entity.
     * @see HeartburnComponent
     */
    public static final ModConfigSpec.ConfigValue<Integer> HEARTBURN_OTHER_COST;

    /**
     * Share of the maximum health (in %) that Kindled Heart heals on an entity other than the caster.
     * The caster itself is always healed by 100%.
     * @see HeartburnComponent
     */
    public static final ModConfigSpec.ConfigValue<Integer> HEARTBURN_OTHER_HEAL;

    /**
     * Seconds after Kindled Heart ends, before Heartburn can be applied to the same entity again.
     * @see HeartburnComponent
     */
    public static final ModConfigSpec.ConfigValue<Integer> HEARTBURN_COOLDOWN;

    /**
     * Final Rest threshold (in % of the maximum health) at magnitude 1.
     * @see FinalRestHelper
     */
    public static final ModConfigSpec.ConfigValue<Integer> FINAL_REST_BASE_THRESHOLD;

    /**
     * By how much every magnitude above 1 raises the Final Rest threshold (in % of the maximum health).
     * @see FinalRestHelper
     */
    public static final ModConfigSpec.ConfigValue<Integer> FINAL_REST_THRESHOLD_PER_MAGNITUDE;

    /**
     * Upper limit of the Final Rest threshold (in % of the maximum health), also for magnitudes above the maximum.
     * @see FinalRestHelper
     */
    public static final ModConfigSpec.ConfigValue<Integer> FINAL_REST_MAX_THRESHOLD;

    /**
     * Damage Final Rest deals to resistant targets instead of killing them (in % of the threshold health).
     * @see FinalRestHelper
     */
    public static final ModConfigSpec.ConfigValue<Integer> FINAL_REST_RESISTANT_DAMAGE;

    /**
     * Base amount of blood per HP of the own health sacrificed with the Sacrificial Dagger or the Sacrifice Bracelet
     * @see BloodMagicHelper#getBloodModifier
     */
    public static final ModConfigSpec.ConfigValue<Double> BLOOD_PER_SACRIFICED_HP;

    /**
     * Base amount of blood per HP lost by a target of Blood Damage or Sacrificial Lamb
     * @see BloodMagicHelper#getBloodModifier
     */
    public static final ModConfigSpec.ConfigValue<Double> BLOOD_PER_DRAINED_HP;

    /**
     * How much more blood (in %) does every tier above the first yield?
     * @see BloodMagicHelper#getBloodModifier
     */
    public static final ModConfigSpec.ConfigValue<Integer> BLOOD_BONUS_PER_TIER;

    /**
     * Factor (in %) on the blood gained by players allied with the Blood Mages, multiplied with the bonus of the tier
     * @see BloodMagicHelper#getBloodModifier
     */
    public static final ModConfigSpec.ConfigValue<Integer> BLOOD_MAGE_FACTOR;

    /**
     * Ticks between two sacrifices of the Sacrifice Bracelet
     * @see de.joh.fnc.common.item.SacrificeBraceletItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SACRIFICE_BRACELET_INTERVAL;

    /**
     * The Sacrifice Bracelet only sacrifices health while the wearer has more than this share of their maximum health (in %)
     * @see de.joh.fnc.common.item.SacrificeBraceletItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SACRIFICE_BRACELET_HEALTH_THRESHOLD;

    /**
     * Factor on the maximum health of the wearer per worn Blood Pact (without Dragon Magic)
     * @see de.joh.fnc.common.item.BloodPactItem
     */
    public static final ModConfigSpec.ConfigValue<Double> BLOOD_PACT_HEALTH_FACTOR_PER_PACT;

    /**
     * Factor on the maximum health of the wearer per item bound to a worn Blood Pact
     * @see de.joh.fnc.common.item.BloodPactItem
     */
    public static final ModConfigSpec.ConfigValue<Double> BLOOD_PACT_HEALTH_FACTOR_PER_ITEM;

    /**
     * How many items can be bound to one Blood Pact
     * @see de.joh.fnc.common.item.BloodPactItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> BLOOD_PACT_CAPACITY;

    /**
     * How many ticks the Blood Pact must be used to bind or unbind the item in the off hand
     * @see de.joh.fnc.common.item.BloodPactItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> BLOOD_PACT_BIND_DURATION;

    /**
     * Every how many ticks a worn Blood Pact raises the ire of the Blood Mages against a wearer of another faction (0: never)
     * @see de.joh.fnc.common.item.BloodPactItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> BLOOD_PACT_IRE_INTERVAL;

    static {
        BUILDER.push("General Configs");

        BUILDER.push("Living Bomb");
        LIVING_BOMB_BREAK_BLOCKS = BUILDER.define("Should the living bomb effect break blocks?", false);
        BUILDER.pop();

        BUILDER.push("Wild Magic");
        WILD_MAGIC_COOLDOWN = BUILDER.defineInRange("How many seconds should be waited, till Wild Magic could be applied again?", 30, 2, 300);
        WILD_MAGIC_CHANCE = BUILDER.defineInRange("How likely is a wild magic effect if the target is part of the Wild Faction?", 10, 0, 100);
        FORCED_WILD_MAGIC_CHANCE = BUILDER.defineInRange("How likely is a wild magic effect when the target has a Wild Magic Potion Effect?", 50, 0, 100);
        BUILDER.pop();

        BUILDER.push("Glittering Potato");
        GLITTERING_POTATO_HEAL_AMOUNT = BUILDER.defineInRange("How many HP should be healed with the Glittering Potato?", 4, 1, 20);
        GLITTERING_POTATO_HURT_CHANCE = BUILDER.defineInRange("How likely is it for the Glittering Potato to explode?", 20, 0, 100);
        BUILDER.pop();

        BUILDER.push("Second Chance");
        SECOND_CHANCE = BUILDER.defineInRange("How likely is the Second Chance Trigger of an SecondChance-Ring", 20, 1, 100);
        SECOND_CHANCE_DRAGON_MAGIC = BUILDER.comment("Dragon Magic gives every roll a second, independent chance. The roll only fails if both chances fail: 100 - (100 - this) * (100 - base chance) / 100.").defineInRange("Additional Second Chance Trigger with Dragon Magic (in %)", 10, 1, 100);
        SECOND_CHANCE_COOLDOWN =BUILDER.defineInRange("Cooldown of the Second Chance Items", 5, 1, 100);
        BUILDER.pop();

        BUILDER.push("BloodLustBracelet");
        BLOOD_LUST_BRACELET_DURATION = BUILDER.defineInRange("How long is the regeneration effect of the Blood Lust Bracelet? ", 10, 1, 100);
        BUILDER.pop();

        BUILDER.push("FrenzyBoost");
        FRENZY_BOOST = BUILDER.defineInRange("Boost of one Frenzy Stack (of the Frenzy Ring, in %)? ", 15, 1, 1000);
        FRENZY_RING_DRAGON_MAGIC_DURATION_MULTIPLIER = BUILDER.comment("Multiplies the duration of the Frenzy granted by both Frenzy Rings (30 seconds / 1 minute), e.g. 5 makes it 2.5 minutes / 5 minutes. The maximum number of Stacks is not changed.").defineInRange("By which factor does Dragon Magic multiply the duration of Frenzy?", 5, 1, 100);
        BUILDER.pop();

        BUILDER.push("Four Leaf Clover Ring");
        FOUR_LEAF_CLOVER_RING_DRAGON_MAGIC_BAD_PROTECTION_CHANCE = BUILDER.comment("The ring always blocks VERY_BAD Wild Magic/Spell Adjustment Effects. With Dragon Magic it also blocks BAD ones with this chance. Mana is only consumed if an Effect is actually blocked.").defineInRange("How likely does Dragon Magic make the ring block BAD Effects as well (in %)?", 50, 1, 100);
        BUILDER.pop();

        BUILDER.push("Lucky Horseshoe");
        LUCKY_HORSESHOE_BASE_BONUS = BUILDER.comment("The horseshoe grants the same bonus to Looting and Fortune: base bonus + min(Wild Magic Luck / luck per level, maximum luck bonus), with Dragon Magic multiplied by the Dragon Magic factor, rounded up once at the end. Negative luck only leaves the base bonus.").defineInRange("How many levels of Looting and Fortune does the Lucky Horseshoe always grant?", 1, 0, 10);
        LUCKY_HORSESHOE_LUCK_PER_LEVEL = BUILDER.defineInRange("How many levels of Wild Magic Luck grant one additional level of Looting and Fortune?", 2, 1, 10);
        LUCKY_HORSESHOE_MAX_LUCK_BONUS = BUILDER.defineInRange("How many levels of Looting and Fortune can the Wild Magic Luck add at most (before Dragon Magic)?", 4, 0, 100);
        LUCKY_HORSESHOE_DRAGON_MAGIC_FACTOR = BUILDER.defineInRange("By which factor does Dragon Magic multiply the bonus of the Lucky Horseshoe (in %)?", 150, 100, 1000);
        BUILDER.pop();

        BUILDER.push("Belt of Time");
        TIME_BELT_DURATION_BOOST = BUILDER.comment("Applies to the duration of beneficial spell components (also beyond their maximum) and to how long Smites stay charged. Doubled by Dragon Magic.").defineInRange("By how much does the Belt of Time extend durations (in %)?", 50, 1, 1000);
        BUILDER.pop();

        BUILDER.push("Smiting Ring");
        SMITING_RING_MAX_DAMAGE_BONUS = BUILDER.defineInRange("By how much does the Smiting Ring raise the maximum Damage of Smites?", 5, 1, 100);
        SMITING_RING_DRAGON_MAGIC_MAX_DAMAGE_BONUS = BUILDER.defineInRange("By how much does Dragon Magic raise the maximum Damage of Smites additionally?", 5, 1, 100);
        BUILDER.pop();

        BUILDER.push("Heavy Weapon Ring");
        HEAVY_WEAPON_RING_DRAGON_MAGIC_DAMAGE_BONUS = BUILDER.comment("Added to the damage bonus of both Heavy Weapon Rings (25% / 50%), e.g. 10 makes them 35% / 60%.").defineInRange("By how much does Dragon Magic raise the damage bonus of the Heavy Weapon Rings additionally (in %)?", 15, 1, 500);
        BUILDER.pop();

        BUILDER.push("Smite");
        MAX_SMITE_DAMAGE = BUILDER.defineInRange("What is the maximum amount of Damage Smites can do in total (Smite Stacking included)", 10, 1, 100);
        SMITE_DURATION = BUILDER.defineInRange("Duration of Smite Effects (in s)", 30, 5, 300);
        DISPELLING_SMITE_MAGNITUDE_MOD = BUILDER.comment("Determines the factor by which Dispelling Smite's magnitude is increased when determining whether a mob effect can be removed.").comment("Duration (in s) * Amplifier <= Spell-Magnitude * this Factor").comment("If the equation is true, the effect can be removed").defineInRange("Dispelling Smite Mod", 30, 5, 300);
        BUILDER.pop();

        BUILDER.push("Heartburn");
        HEARTBURN_SELF_COST = BUILDER.defineInRange("How much of the maximum health does Heartburn cost when the caster targets itself (in %)?", 33, 1, 99);
        HEARTBURN_OTHER_COST = BUILDER.defineInRange("How much of the maximum health does Heartburn cost when it targets another entity (in %)?", 10, 0, 99);
        HEARTBURN_OTHER_HEAL = BUILDER.comment("The caster itself is always healed by 100% of its maximum health.").defineInRange("How much of the maximum health does Kindled Heart heal on another entity (in %)?", 100, 0, 100);
        HEARTBURN_COOLDOWN = BUILDER.defineInRange("How many seconds after Kindled Heart ends must pass before Heartburn can be applied to the same entity again?", 60, 0, 3600);
        BUILDER.pop();

        BUILDER.push("Final Rest");
        FINAL_REST_BASE_THRESHOLD = BUILDER.comment("Final Rest and Final Rest Smite kill a target whose health (absorption included) is at or below this threshold.").defineInRange("Threshold at magnitude 1 (in % of the maximum health)", 5, 0, 100);
        FINAL_REST_THRESHOLD_PER_MAGNITUDE = BUILDER.defineInRange("By how much does every further magnitude raise the threshold (in % of the maximum health)?", 5, 0, 100);
        FINAL_REST_MAX_THRESHOLD = BUILDER.comment("Also limits magnitudes raised above their maximum, e.g. by Empowered Magic.").defineInRange("Maximum threshold (in % of the maximum health)", 25, 0, 100);
        FINAL_REST_RESISTANT_DAMAGE = BUILDER.comment("Entities in the entity type tag fnc:final_rest_resistant (by default #forge:bosses) are not killed. Below the threshold they take this share of the threshold health as damage instead, e.g. 50 at a threshold of 25% deals 12.5% of the maximum health. The damage cannot be changed by armor, effects or damage adjustments. 0 makes them immune.").defineInRange("Damage dealt to resistant entities (in % of the threshold health)", 50, 0, 100);
        BUILDER.pop();

        BUILDER.push("Blood Magic");
        BLOOD_PER_SACRIFICED_HP = BUILDER.comment("Blood gained = HP lost * base blood per HP * (1 + (tier - 1) * bonus per tier) * factor for Blood Mages. With the default values a Blood Mage gains 16 / 20 / 24 blood per HP of their own health at tier 3 / 4 / 5, and half as much from the health of others.").defineInRange("Base amount of blood per HP sacrificed with the Sacrificial Dagger or the Sacrifice Bracelet", 4.0, 0.0, 1000.0);
        BLOOD_PER_DRAINED_HP = BUILDER.comment("Only health that was actually lost counts. The magnitude of Blood Damage is multiplied on top.").defineInRange("Base amount of blood per HP lost by a target of Blood Damage or Sacrificial Lamb", 2.0, 0.0, 1000.0);
        BLOOD_BONUS_PER_TIER = BUILDER.comment("Applies to players of all factions.").defineInRange("How much more blood does every tier above the first yield (in %)?", 50, 0, 1000);
        BLOOD_MAGE_FACTOR = BUILDER.comment("Multiplied with the bonus of the tier. 100 makes Blood Mages as efficient as everyone else.").defineInRange("By which factor is the blood gained by Blood Mages multiplied (in %)?", 200, 100, 10000);
        BUILDER.pop();

        BUILDER.push("Sacrifice Bracelet");
        SACRIFICE_BRACELET_INTERVAL = BUILDER.comment("Each sacrifice drains 1 HP (without knockback or invulnerability frames) and yields as much blood as the Sacrificial Dagger.").defineInRange("How many ticks lie between two sacrifices of the Sacrifice Bracelet?", 5, 1, 1200);
        SACRIFICE_BRACELET_HEALTH_THRESHOLD = BUILDER.defineInRange("Above which share of the maximum health does the Sacrifice Bracelet sacrifice health (in %)?", 50, 0, 99);
        BUILDER.pop();

        BUILDER.push("Blood Pact");
        BLOOD_PACT_HEALTH_FACTOR_PER_PACT = BUILDER.comment("The maximum health of the wearer is multiplied by this factor for every worn Blood Pact, and by the per-item factor for every item bound to it: max health * product over worn pacts (per-pact factor * per-item factor ^ bound items). Dragon Magic removes the per-pact factor of that pact.").defineInRange("Factor on the maximum health per worn Blood Pact", 0.8, 0.05, 1.0);
        BLOOD_PACT_HEALTH_FACTOR_PER_ITEM = BUILDER.defineInRange("Factor on the maximum health per item bound to a worn Blood Pact", 0.95, 0.05, 1.0);
        BLOOD_PACT_CAPACITY = BUILDER.comment("All items of one pact belong to the same faction. Lowering this value does not unbind items that are already bound.").defineInRange("How many items can be bound to one Blood Pact?", 8, 1, 64);
        BLOOD_PACT_BIND_DURATION = BUILDER.defineInRange("How many ticks must the Blood Pact be used to bind or unbind the item in the off hand?", 40, 1, 200);
        BLOOD_PACT_IRE_INTERVAL = BUILDER.comment("Players of other factions can wear a Blood Pact and use its bound items, like every other faction item. Like those, it raises the ire of the Blood Mages while worn. 0 disables it.").defineInRange("Every how many ticks does a worn Blood Pact raise the ire of the Blood Mages against a wearer of another faction?", 100, 0, 72000);
        BUILDER.pop();

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static int getWildMagicCooldown(){
        return WILD_MAGIC_COOLDOWN.get() * 20;
    }
}
