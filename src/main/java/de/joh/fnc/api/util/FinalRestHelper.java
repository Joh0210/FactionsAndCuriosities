package de.joh.fnc.api.util;

import de.joh.fnc.common.effect.smite.FinalRestSmite;
import de.joh.fnc.common.event.CommonEventHandler;
import de.joh.fnc.common.event.DamageEventHandler;
import de.joh.fnc.common.spell.component.FinalRestComponent;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Final Rest: kills a target whose health (absorption included) is at or below a share of its maximum health.
 * <br>The threshold only depends on the magnitude ({@link #getThreshold(float)}, set via the {@link CommonConfig}), never on damage,
 * so it does not scale with damage bonuses of other factions.
 * <ul>
 *     <li>Entities in {@link ModTags.EntityTypes#FINAL_REST_IMMUNE} are not affected.</li>
 *     <li>Entities in {@link ModTags.EntityTypes#FINAL_REST_RESISTANT} (by default {@code #forge:bosses}) are not killed, but take a fixed
 *     share of the threshold health as damage ({@link CommonConfig#FINAL_REST_RESISTANT_DAMAGE}), so their phases and death still play out.</li>
 *     <li>All other entities are killed.</li>
 * </ul>
 * The damage (damage type {@link #DAMAGE_TYPE}) is a normal hit that ignores armor, shields, effects, enchantments and invulnerability frames,
 * so totems and the damage handling of bosses still work. Its amount is locked: changes of other event handlers are reverted
 * ({@link #lockHurtAmount(LivingHurtEvent)}, {@link #recordDamageAmount(LivingDamageEvent)}, {@link #lockDamageAmount(LivingDamageEvent)}).
 * @see FinalRestComponent
 * @see FinalRestSmite
 * @author Joh0210
 */
public class FinalRestHelper {
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("final_rest"));

    /**
     * Ticks between the hit of a Final Rest Smite and its check: Smites are applied before the hit deals its damage,
     * so the check waits until the damage of the hit has been dealt.
     */
    public static final int SMITE_DELAY = 5;

    private static final List<PendingCheck> PENDING_CHECKS = new ArrayList<>();

    /**
     * The target that is currently hurt by Final Rest, while {@link LivingEntity#hurt} runs.
     */
    @Nullable
    private static LivingEntity lockedTarget = null;
    private static float lockedHurtAmount = 0;
    private static float lockedDamageAmount = -1;

    /**
     * @param magnitude Magnitude of the spell part
     * @return Share of the maximum health (0-1) at or below which Final Rest triggers
     */
    public static float getThreshold(float magnitude) {
        float threshold = CommonConfig.FINAL_REST_BASE_THRESHOLD.get() + CommonConfig.FINAL_REST_THRESHOLD_PER_MAGNITUDE.get() * (magnitude - 1);
        return Mth.clamp(threshold, 0, CommonConfig.FINAL_REST_MAX_THRESHOLD.get()) * 0.01f;
    }

    /**
     * Kills the target (or damages it, if it is resistant) if its health is at or below the threshold of the magnitude.
     * @param target Target of Final Rest
     * @param caster Caster, credited with the kill
     * @param magnitude Magnitude of the spell part
     * @return Did Final Rest trigger?
     */
    public static boolean apply(@NotNull LivingEntity target, @Nullable LivingEntity caster, float magnitude) {
        if (target.level().isClientSide() || !target.isAlive() || target.getType().is(ModTags.EntityTypes.FINAL_REST_IMMUNE)) {
            return false;
        }

        float threshold = getThreshold(magnitude) * target.getMaxHealth();
        float health = target.getHealth() + target.getAbsorptionAmount();
        if (threshold <= 0 || health > threshold) {
            return false;
        }

        float amount;
        if (target.getType().is(ModTags.EntityTypes.FINAL_REST_RESISTANT)) {
            amount = threshold * CommonConfig.FINAL_REST_RESISTANT_DAMAGE.get() * 0.01f;
            if (amount <= 0) {
                return false;
            }
        } else {
            // more than the remaining health, so rounding cannot leave the target alive
            amount = target.getMaxHealth() + target.getAbsorptionAmount();
        }

        var damageType = target.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE_TYPE);
        DamageSource source = caster == null ? new DamageSource(damageType) : new DamageSource(damageType, caster);

        boolean hurt;
        lockedTarget = target;
        lockedHurtAmount = amount;
        lockedDamageAmount = -1;
        try {
            hurt = target.hurt(source, amount);
        } finally {
            lockedTarget = null;
            lockedDamageAmount = -1;
        }

        if (hurt && target.level() instanceof ServerLevel level) {
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.6F + level.random.nextFloat() * 0.2F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GLASS.defaultBlockState()),
                    target.getX(), target.getY(0.5), target.getZ(), 30, target.getBbWidth() * 0.4, target.getBbHeight() * 0.3, target.getBbWidth() * 0.4, 0.1);
        }
        return hurt;
    }

    /**
     * Applies Final Rest to the target after {@link #SMITE_DELAY} ticks. A target that is already waiting for its check is not added again.
     * @see FinalRestSmite
     */
    public static void schedule(@NotNull LivingEntity target, @Nullable LivingEntity caster, float magnitude) {
        if (target.level().isClientSide() || PENDING_CHECKS.stream().anyMatch(check -> check.target == target)) {
            return;
        }
        PENDING_CHECKS.add(new PendingCheck(target, caster, magnitude, SMITE_DELAY));
    }

    /**
     * Runs the scheduled checks that are due. Called once per server tick.
     * @see CommonEventHandler
     */
    public static void tickScheduledChecks() {
        if (PENDING_CHECKS.isEmpty()) {
            return;
        }

        // collect first: a kill can cause further hits and schedule new checks
        List<PendingCheck> due = new ArrayList<>();
        PENDING_CHECKS.removeIf(check -> {
            if (check.target.isRemoved()) {
                return true;
            }
            if (--check.ticksLeft <= 0) {
                due.add(check);
                return true;
            }
            return false;
        });

        for (PendingCheck check : due) {
            LivingEntity caster = check.caster != null && !check.caster.isRemoved() ? check.caster : null;
            apply(check.target, caster, check.magnitude);
        }
    }

    /**
     * Forgets all scheduled checks, e.g. when the server stops.
     */
    public static void clearScheduledChecks() {
        PENDING_CHECKS.clear();
    }

    /**
     * Sets the damage of Final Rest back to its amount. Called last in the {@link LivingHurtEvent}.
     * @see DamageEventHandler
     */
    public static void lockHurtAmount(LivingHurtEvent event) {
        if (isLocked(event.getEntity(), event.getSource())) {
            event.setAmount(lockedHurtAmount);
        }
    }

    /**
     * Remembers the damage of Final Rest that is left after absorption. Called first in the {@link LivingDamageEvent}.
     * @see DamageEventHandler
     */
    public static void recordDamageAmount(LivingDamageEvent event) {
        if (isLocked(event.getEntity(), event.getSource())) {
            lockedDamageAmount = event.getAmount();
        }
    }

    /**
     * Sets the damage of Final Rest back to the amount remembered by {@link #recordDamageAmount(LivingDamageEvent)}. Called last in the {@link LivingDamageEvent}.
     * @see DamageEventHandler
     */
    public static void lockDamageAmount(LivingDamageEvent event) {
        if (isLocked(event.getEntity(), event.getSource()) && lockedDamageAmount >= 0) {
            event.setAmount(lockedDamageAmount);
        }
    }

    private static boolean isLocked(LivingEntity entity, DamageSource source) {
        return lockedTarget != null && entity == lockedTarget && source.is(DAMAGE_TYPE);
    }

    private static class PendingCheck {
        private final LivingEntity target;
        @Nullable
        private final LivingEntity caster;
        private final float magnitude;
        private int ticksLeft;

        private PendingCheck(LivingEntity target, @Nullable LivingEntity caster, float magnitude, int ticksLeft) {
            this.target = target;
            this.caster = caster;
            this.magnitude = magnitude;
            this.ticksLeft = ticksLeft;
        }
    }
}
