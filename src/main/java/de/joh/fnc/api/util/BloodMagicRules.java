package de.joh.fnc.api.util;

/**
 * The rules of the conversion of health into blood that need no Minecraft classes: how the tier and the faction of a
 * player change the amount of blood they gain.
 * <br>Used by {@link BloodMagicHelper}, and covered by unit tests.
 * @author Joh0210
 */
public final class BloodMagicRules {
    /**
     * Lowest tier of a player in Mana and Artifice, the tier without any bonus
     */
    public static final int MIN_TIER = 1;

    private BloodMagicRules() {
    }

    /**
     * The tier and the faction are multiplied, so a high tier Blood Mage gains more than both bonuses on their own.
     * @param tier Tier of the player, values below {@link #MIN_TIER} count as {@link #MIN_TIER}
     * @param bloodMage Is the player allied with the Blood Mages?
     * @param bonusPerTier Bonus of every tier above the first (in %)
     * @param bloodMageFactor Factor for Blood Mages (in %)
     * @return Factor on the base amount of blood
     */
    public static double modifier(int tier, boolean bloodMage, int bonusPerTier, int bloodMageFactor) {
        double tierFactor = 1.0 + (Math.max(MIN_TIER, tier) - MIN_TIER) * bonusPerTier * 0.01;
        return tierFactor * (bloodMage ? bloodMageFactor * 0.01 : 1.0);
    }

    /**
     * Blood is only gained for health that was actually lost, so prevented damage and overkill yield nothing.
     * @param healthBefore Health of the victim before the damage
     * @param healthAfter Health of the victim after the damage
     * @return The health that was lost, never negative
     */
    public static float healthLost(float healthBefore, float healthAfter) {
        return Math.max(0.0f, healthBefore - Math.max(0.0f, healthAfter));
    }
}
