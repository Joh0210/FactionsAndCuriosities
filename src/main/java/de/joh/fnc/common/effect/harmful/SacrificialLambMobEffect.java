package de.joh.fnc.common.effect.harmful;

import com.mna.api.entities.DamageHelper;
import de.joh.fnc.api.util.BloodMagicHelper;
import de.joh.fnc.api.util.EffectEndListener;
import de.joh.fnc.common.init.AttachmentInit;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.util.CommonConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * If the opponent takes damage, it is used as a sacrifice for the blood mage who casted the original spell:
 * {@link CommonConfig#BLOOD_PER_DRAINED_HP} per HP lost, multiplied by the {@link BloodMagicHelper#getBloodModifier} of the blood mage.
 * @author Joh0210
 */
public class SacrificialLambMobEffect extends MobEffect implements EffectEndListener {
    public SacrificialLambMobEffect() {
        super(MobEffectCategory.HARMFUL, 0x440000);
    }

    @Override
    public void onEffectEnd(@NotNull LivingEntity livingEntity, int amplifier) {
        livingEntity.getData(AttachmentInit.GAMBLER_BLOW).setSacrificialLambSource(null);
    }

    public static void sacrificeLamb(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (!target.level().isClientSide() && target.hasEffect(EffectInit.SACRIFICIAL_LAMB)) {
            UUID source = target.getData(AttachmentInit.GAMBLER_BLOW).getSacrificialLambSource();
            if (source != null && !source.equals(target.getUUID())) {
                Player bloodMage = target.level().getPlayerByUUID(source);
                if (bloodMage != null) {
                    // overkill yields no blood
                    float lost = Math.min(DamageHelper.getHealthDamage(event), target.getHealth());
                    BloodMagicHelper.regenerateMana(bloodMage, target, lost * CommonConfig.BLOOD_PER_DRAINED_HP.get().floatValue());
                }
            }
        }
    }
}
