package de.joh.fnc.common.effect.beneficial;

import de.joh.fnc.api.util.EffectEndListener;
import de.joh.fnc.api.util.ModTags;
import de.joh.fnc.common.capability.GamblerBlowCapability;
import de.joh.fnc.common.init.AttachmentInit;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Postponement: All damage is ignored while the spell's effect is active.
 * Once the spell ends, the combined damage is immediately inflicted.
 * @author Joh0210
 */
public class PostponementMobEffect extends MobEffect implements EffectEndListener {
    private static final ResourceKey<DamageType> POSTPONEMENT_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("postponement_damage"));

    public PostponementMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x00FF88);
    }

    /**
     * @return Is the damage postponed until the effect ends?
     */
    public static boolean isPostponed(@NotNull LivingEntity entity, @NotNull DamageSource source) {
        return entity.hasEffect(EffectInit.POSTPONEMENT) && !source.is(POSTPONEMENT_DAMAGE) && !source.is(ModTags.DamageTypes.BYPASSES_DAMAGE_ADJUSTMENT);
    }

    /**
     * Stores the damage before armor, enchantments and effects, because they reduce it when it is dealt later.
     */
    public static boolean postponement(LivingDamageEvent.Pre event){
        LivingEntity entity = event.getEntity();
        if (isPostponed(entity, event.getSource())) {
            DamageContainer container = event.getContainer();
            entity.getData(AttachmentInit.GAMBLER_BLOW).addPostponedDamage(event.getNewDamage()
                    + container.getReduction(DamageContainer.Reduction.ARMOR)
                    + container.getReduction(DamageContainer.Reduction.ENCHANTMENTS)
                    + container.getReduction(DamageContainer.Reduction.MOB_EFFECTS));
            event.setNewDamage(0);
            return true;
        }
        return false;
    }

    @Override
    public void onEffectEnd(@NotNull LivingEntity livingEntity, int amplifier) {
        EffectEndListener.runAfterEffects(livingEntity, () -> dealPostponedDamage(livingEntity));
    }

    /**
     * Deals the damage that was postponed so far. Called when the effect ends or is renewed.
     */
    public static void dealPostponedDamage(@NotNull LivingEntity livingEntity) {
        GamblerBlowCapability cap = livingEntity.getData(AttachmentInit.GAMBLER_BLOW);
        float damage = cap.getPostponedDamage();
        if (damage > 0) {
            cap.setPostponedDamage(0);
            DamageSource damageSource = new DamageSource(
                    livingEntity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(POSTPONEMENT_DAMAGE)
            );
            livingEntity.hurt(damageSource, damage);
        }
        livingEntity.addEffect(new MobEffectInstance(com.mna.effects.EffectInit.CHRONO_EXHAUSTION, 1200));
    }
}
