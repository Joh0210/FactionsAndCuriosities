package de.joh.fnc.api.util;

import de.joh.fnc.common.event.DamageEventHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Deals damage whose amount cannot be changed by other event handlers: the damage is a normal hit (so totems, death
 * messages and the damage handling of bosses still work), but changes of other handlers to its amount are reverted
 * ({@link #lockHurtAmount(LivingIncomingDamageEvent)}, {@link #recordDamageAmount(LivingDamageEvent.Pre)}, {@link #lockDamageAmount(LivingDamageEvent.Pre)}).
 * <br>Armor, shields, effects, enchantments and invulnerability frames are not handled here: the damage type should
 * ignore them with its tags.
 * <br>Only absorption is still applied, because it is part of the health of the target.
 * @see FinalRestHelper
 * @see BloodMagicHelper#sacrificeSelf
 * @author Joh0210
 */
public class LockedDamageHelper {
    /**
     * The target that is currently hurt with locked damage, while {@link LivingEntity#hurt} runs.
     */
    @Nullable
    private static LivingEntity lockedTarget = null;
    @Nullable
    private static DamageSource lockedSource = null;
    private static float lockedHurtAmount = 0;
    private static float lockedDamageAmount = -1;

    /**
     * Hurts the target with the given amount, which other event handlers cannot change.
     * @return Did the target take the damage? (see {@link LivingEntity#hurt})
     */
    public static boolean hurt(@NotNull LivingEntity target, @NotNull DamageSource source, float amount) {
        // a locked hit can cause further locked hits (e.g. through a death), so the outer lock is restored afterwards
        LivingEntity previousTarget = lockedTarget;
        DamageSource previousSource = lockedSource;
        float previousHurtAmount = lockedHurtAmount;
        float previousDamageAmount = lockedDamageAmount;

        lockedTarget = target;
        lockedSource = source;
        lockedHurtAmount = amount;
        lockedDamageAmount = -1;
        try {
            return target.hurt(source, amount);
        } finally {
            lockedTarget = previousTarget;
            lockedSource = previousSource;
            lockedHurtAmount = previousHurtAmount;
            lockedDamageAmount = previousDamageAmount;
        }
    }

    /**
     * Sets locked damage back to its amount. Called last in the {@link LivingIncomingDamageEvent}.
     * @see DamageEventHandler
     */
    public static void lockHurtAmount(LivingIncomingDamageEvent event) {
        if (isLocked(event.getEntity(), event.getSource())) {
            event.setAmount(lockedHurtAmount);
        }
    }

    /**
     * Remembers the locked damage. Called first in the {@link LivingDamageEvent.Pre}.
     * @see DamageEventHandler
     */
    public static void recordDamageAmount(LivingDamageEvent.Pre event) {
        if (isLocked(event.getEntity(), event.getSource())) {
            lockedDamageAmount = event.getNewDamage();
        }
    }

    /**
     * Sets locked damage back to the amount remembered by {@link #recordDamageAmount(LivingDamageEvent.Pre)}. Called last in the {@link LivingDamageEvent.Pre}.
     * @see DamageEventHandler
     */
    public static void lockDamageAmount(LivingDamageEvent.Pre event) {
        if (isLocked(event.getEntity(), event.getSource()) && lockedDamageAmount >= 0) {
            event.setNewDamage(lockedDamageAmount);
        }
    }

    private static boolean isLocked(LivingEntity entity, DamageSource source) {
        return lockedTarget != null && entity == lockedTarget && source == lockedSource;
    }
}
