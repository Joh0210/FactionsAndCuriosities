package de.joh.fnc.common.effect.neutral;

import de.joh.fnc.api.wildmagic.WildMagicHelper;
import de.joh.fnc.common.init.AttachmentInit;
import de.joh.fnc.common.init.EffectInit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Random;

public class GamblersBlowMobEffect extends MobEffect {
    public GamblersBlowMobEffect() {
        super(MobEffectCategory.NEUTRAL, 0x009000);
    }

    public static void eventHandleDamageAdjustment(LivingIncomingDamageEvent event){
        float amount = event.getAmount();

        LivingEntity defender = event.getEntity();
        MobEffectInstance defensive = defender.getEffect(EffectInit.GAMBLERS_BLOW_DEFENSIVE);
        if(defensive != null){
            int precision = defender.getData(AttachmentInit.GAMBLER_BLOW).getDefensivePrecision();
            amount *= generateModifier(defender, defensive.getAmplifier(), precision, false);
        }

        if(event.getSource().getEntity() instanceof LivingEntity attacker){
            MobEffectInstance offensive = attacker.getEffect(EffectInit.GAMBLERS_BLOW_OFFENSIVE);
            if(offensive != null){
                int precision = attacker.getData(AttachmentInit.GAMBLER_BLOW).getOffensivePrecision();
                amount *= generateModifier(attacker, offensive.getAmplifier(), precision, true);
            }
        }

        event.setAmount(amount);
    }

    public static float generateModifier(LivingEntity user, int level, int precision, boolean higherBetter) {
        int luck = (user != null) ? WildMagicHelper.getWildMagicLuck(user) : 0;
        int rolls = Math.abs(luck) + 1;

        boolean isLucky = luck >= 0;
        boolean chooseHigher = isLucky == higherBetter;

        float bestModifier = generateRandomFloat(level, precision);

        for (int i = 1; i < rolls; i++) {
            float currentRoll = generateRandomFloat(level, precision);

            if (chooseHigher) {
                bestModifier = Math.max(bestModifier, currentRoll);
            } else {
                bestModifier = Math.min(bestModifier, currentRoll);
            }
        }

        return bestModifier;
    }

    public static float generateRandomFloat(int level, int precision) {
        float max = 1.25f + (level * 0.25f);

        Random random = new Random();
        precision = Math.max(1, precision);
        float ret = 0.0f;

        for(int i = 0; i < precision; i++) {
            float n = 1.0f + random.nextFloat() * (max - 1.0f);
            if (random.nextBoolean()) {
                n = 1.0f / n;
            }
            ret += n;
        }

        return ret / precision;
    }
}
