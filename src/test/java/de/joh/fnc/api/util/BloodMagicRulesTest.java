package de.joh.fnc.api.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the conversion of health into blood that need no Minecraft classes. The constants are the default
 * values of the config.
 * @author Joh0210
 */
class BloodMagicRulesTest {
    private static final double EPSILON = 1.0E-9;
    private static final double BLOOD_PER_SACRIFICED_HP = 4.0;
    private static final double BLOOD_PER_DRAINED_HP = 2.0;
    private static final int BONUS_PER_TIER = 50;
    private static final int BLOOD_MAGE_FACTOR = 200;

    private static double modifier(int tier, boolean bloodMage) {
        return BloodMagicRules.modifier(tier, bloodMage, BONUS_PER_TIER, BLOOD_MAGE_FACTOR);
    }

    @Test
    void lowestTierWithoutFactionHasNoBonus() {
        assertEquals(1.0, modifier(1, false), EPSILON);
    }

    @Test
    void tierAndFactionBothRaiseTheYield() {
        for (int tier = 1; tier <= 5; tier++) {
            assertTrue(modifier(tier, true) > modifier(tier, false), "faction bonus at tier " + tier);
            if (tier > 1) {
                assertTrue(modifier(tier, true) > modifier(tier - 1, true), "Blood Mage, tier " + tier);
                assertTrue(modifier(tier, false) > modifier(tier - 1, false), "other faction, tier " + tier);
            }
        }
    }

    @Test
    void tierAndFactionTogetherAreWorthMoreThanBothBonusesOnTheirOwn() {
        double tierBonus = modifier(5, false) - 1.0;
        double factionBonus = modifier(1, true) - 1.0;
        assertTrue(modifier(5, true) > 1.0 + tierBonus + factionBonus);
    }

    @Test
    void bloodPerHPOfBloodMages() {
        // Blood Mages start at tier 3
        assertEquals(16.0, BLOOD_PER_SACRIFICED_HP * modifier(3, true), EPSILON);
        assertEquals(20.0, BLOOD_PER_SACRIFICED_HP * modifier(4, true), EPSILON);
        assertEquals(24.0, BLOOD_PER_SACRIFICED_HP * modifier(5, true), EPSILON);
        assertEquals(12.0, BLOOD_PER_DRAINED_HP * modifier(5, true), EPSILON);
    }

    @Test
    void bloodPerHPOfOtherFactions() {
        assertEquals(4.0, BLOOD_PER_SACRIFICED_HP * modifier(1, false), EPSILON);
        assertEquals(12.0, BLOOD_PER_SACRIFICED_HP * modifier(5, false), EPSILON);
    }

    @Test
    void tiersBelowTheFirstCountAsTheFirst() {
        assertEquals(1.0, modifier(0, false), EPSILON);
        assertEquals(1.0, modifier(-3, false), EPSILON);
    }

    @Test
    void modifierRespectsConfigValues() {
        assertEquals(1.0, BloodMagicRules.modifier(5, true, 0, 100), EPSILON);
        assertEquals(1.2 * 1.5, BloodMagicRules.modifier(3, true, 10, 150), EPSILON);
    }

    @Test
    void onlyLostHealthCounts() {
        assertEquals(5.0f, BloodMagicRules.healthLost(20.0f, 15.0f));
        // prevented damage
        assertEquals(0.0f, BloodMagicRules.healthLost(20.0f, 20.0f));
        // overkill
        assertEquals(3.0f, BloodMagicRules.healthLost(3.0f, 0.0f));
        assertEquals(3.0f, BloodMagicRules.healthLost(3.0f, -10.0f));
        // survived with a totem: more health than before
        assertEquals(0.0f, BloodMagicRules.healthLost(5.0f, 9.0f));
    }
}
