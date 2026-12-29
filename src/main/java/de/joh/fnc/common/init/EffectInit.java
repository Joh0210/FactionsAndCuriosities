package de.joh.fnc.common.init;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.smite.SmiteMobEffect;
import de.joh.fnc.common.effect.beneficial.*;
import de.joh.fnc.common.effect.harmful.*;
import de.joh.fnc.common.effect.neutral.*;
import de.joh.fnc.common.effect.smite.*;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Inits of all mod effects.
 * @author Joh0210
 */
public class EffectInit {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, FactionsAndCuriosities.MOD_ID);

    // beneficial
    public static final DeferredHolder<MobEffect, MobEffect> MAXIMIZED = EFFECTS.register("maximized", MaximizedMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> GOOD_WILD_MAGIC = EFFECTS.register("good_wild_magic", GoodWildMagicMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> EXPLOSION_RESISTANCE = EFFECTS.register("explosion_resistance", ExplosionResistanceMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> EMPOWERED = EFFECTS.register("empowered", EmpoweredMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> PALADIN_SMITE = EFFECTS.register("paladin_smite", PaladinSmiteMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> COUNTER_ATTACK = EFFECTS.register("counter_attack", CounterAttackMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> FRENZY = EFFECTS.register("frenzy", FrenzyMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> POSTPONEMENT = EFFECTS.register("postponement", PostponementMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> KINDLED_HEART = EFFECTS.register("kindled_heart", KindledHeartMobEffect::new);

    // neutral
    public static final DeferredHolder<MobEffect, MobEffect> GAMBLERS_BLOW_OFFENSIVE = EFFECTS.register("gamblers_blow_offensive", GamblersBlowMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> GAMBLERS_BLOW_DEFENSIVE = EFFECTS.register("gamblers_blow_defensive", GamblersBlowMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> WILD_MAGIC_COOLDOWN = EFFECTS.register("wild_magic_cooldown", WildMagicCooldownMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> WILD_MAGIC = EFFECTS.register("wild_magic", WildMagicMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> RANDOM_SPELL_ADJUSTMENT = EFFECTS.register("random_spell_adjustment", RandomSpellAdjustmentMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> RANDOM_ORE_MINER = EFFECTS.register("random_ore_miner", RandomOreMinerMobEffect::new);

    // harmful
    public static final DeferredHolder<MobEffect, MobEffect> LIVING_BOMB = EFFECTS.register("living_bomb", LivingBombMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> MINIMIZED = EFFECTS.register("minimized", MinimizedMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> BAD_WILD_MAGIC = EFFECTS.register("bad_wild_magic", BadWildMagicMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> HEX = EFFECTS.register("hex", HexMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> FINAL_DUAL = EFFECTS.register("final_dual", FinalDualMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> SACRIFICIAL_LAMB = EFFECTS.register("sacrificial_lamb", SacrificialLambMobEffect::new);


    // smite
    public static final DeferredHolder<MobEffect, SmiteMobEffect> BURNING_SMITE = EFFECTS.register("burning_smite", BurningSmite::new);
    public static final DeferredHolder<MobEffect, SmiteMobEffect> CRIPPLING_SMITE = EFFECTS.register("crippling_smite", CripplingSmite::new);
    public static final DeferredHolder<MobEffect, SmiteMobEffect> DISPELLING_SMITE = EFFECTS.register("dispelling_smite", DispellingSmite::new);
    public static final DeferredHolder<MobEffect, SmiteMobEffect> SILENCING_SMITE = EFFECTS.register("silencing_smite", SilencingSmite::new);
    public static final DeferredHolder<MobEffect, SmiteMobEffect> HEXING_SMITE = EFFECTS.register("hexing_smite", HexingSmite::new);
    public static final DeferredHolder<MobEffect, SmiteMobEffect> BOOMING_SMITE = EFFECTS.register("booming_smite", BoomingSmite::new);
    public static final DeferredHolder<MobEffect, SmiteMobEffect> FINAL_REST_SMITE = EFFECTS.register("final_rest_smite", FinalRestSmite::new);


    public static void register(IEventBus eventBus){
        EFFECTS.register(eventBus);
    }
}
