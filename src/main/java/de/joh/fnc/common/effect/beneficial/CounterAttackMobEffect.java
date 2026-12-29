package de.joh.fnc.common.effect.beneficial;

import de.joh.fnc.api.util.EffectEndListener;
import de.joh.fnc.common.init.AttachmentInit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Allows you to counterattack when attacked. While the effect is active, a charge is used to cast the stored spell on attackers.
 * @author Joh0210
 */
public class CounterAttackMobEffect extends MobEffect implements EffectEndListener {
    public CounterAttackMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xc0c0c0);
    }

    @Override
    public void onEffectEnd(@NotNull LivingEntity living, int amplifier) {
        if(living instanceof Player){
            living.getData(AttachmentInit.PLAYER_SMITE).removeCounterAttackFromShape();
        }
    }
}
