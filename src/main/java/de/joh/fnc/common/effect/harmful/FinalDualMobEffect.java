package de.joh.fnc.common.effect.harmful;

import de.joh.fnc.api.util.EffectEndListener;
import de.joh.fnc.common.capability.GamblerBlowCapability;
import de.joh.fnc.common.init.AttachmentInit;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.EffectCure;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class FinalDualMobEffect extends MobEffect implements EffectEndListener {
    public FinalDualMobEffect()
    {
        super(MobEffectCategory.HARMFUL, 0x880000 );
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity livingEntity, int amplifier) {
        if(livingEntity.level().isClientSide) return true;

        // returning false removes the effect
        GamblerBlowCapability cap = livingEntity.getData(AttachmentInit.GAMBLER_BLOW);
        if (cap.getFinalDualEnemie() == null) {
            return false;
        }

        Player enemy = livingEntity.level().getPlayerByUUID(cap.getFinalDualEnemie());
        if (enemy == null || enemy.getData(AttachmentInit.GAMBLER_BLOW).isFinalDualLost()) {
            return false;
        }

        float dmg = (amplifier * 2.0f) / cap.getFinalDualPrecision();

        String damageType = switch (cap.getFinalDualPrecision()) {
            case 2 -> "final_dual_bypass_armor";
            case 3 -> "final_dual_bypass_all";
            default -> "final_dual";
        };

        DamageSource damageSource = new DamageSource(
                livingEntity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(
                        ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create(damageType))
                ),
                enemy,
                enemy
        );

        livingEntity.hurt(damageSource, dmg);
        enemy.hurt(damageSource, dmg);
        return true;
    }


    /**
     * The effect cannot be cured, e.g. by milk.
     */
    @Override
    public void fillEffectCures(@NotNull Set<EffectCure> cures, @NotNull MobEffectInstance effectInstance) {
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int i = 20;
        return duration % i == 0;
    }

    @Override
    public void onEffectEnd(@NotNull LivingEntity livingEntity, int amplifier) {
        livingEntity.getData(AttachmentInit.GAMBLER_BLOW).setFinalDualEnemie(null);
    }
}
