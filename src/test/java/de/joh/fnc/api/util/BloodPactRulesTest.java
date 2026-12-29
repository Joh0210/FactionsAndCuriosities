package de.joh.fnc.api.util;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the Blood Pact rules that need no Minecraft classes.
 * @author Joh0210
 */
class BloodPactRulesTest {
    private static final String FEY = "mna:fey";
    private static final String DEMONS = "mna:demons";
    private static final double EPSILON = 1.0E-9;

    @Test
    void healthFactorWithoutItems() {
        assertEquals(0.8, BloodPactRules.healthFactor(0, 0.8, 0.95, false), EPSILON);
    }

    @Test
    void healthFactorWithFourAndEightItems() {
        assertEquals(0.8 * Math.pow(0.95, 4), BloodPactRules.healthFactor(4, 0.8, 0.95, false), EPSILON);
        // the examples of the design: 65 % and 53 %
        assertEquals(65, Math.round(BloodPactRules.healthFactor(4, 0.8, 0.95, false) * 100));
        assertEquals(53, Math.round(BloodPactRules.healthFactor(8, 0.8, 0.95, false) * 100));
    }

    @Test
    void healthFactorOfTwoFullPacts() {
        double one = BloodPactRules.healthFactor(8, 0.8, 0.95, false);
        assertEquals(28, Math.round(BloodPactRules.totalHealthFactor(List.of(one, one)) * 100));
    }

    @Test
    void dragonMagicRemovesThePerPactFactor() {
        assertEquals(1.0, BloodPactRules.healthFactor(0, 0.8, 0.95, true), EPSILON);
        assertEquals(Math.pow(0.95, 3), BloodPactRules.healthFactor(3, 0.8, 0.95, true), EPSILON);
    }

    @Test
    void healthFactorRespectsConfigValues() {
        assertEquals(0.5 * 0.9 * 0.9, BloodPactRules.healthFactor(2, 0.5, 0.9, false), EPSILON);
    }

    @Test
    void noPactsMeansNoCost() {
        assertEquals(1.0, BloodPactRules.totalHealthFactor(List.of()), EPSILON);
    }

    @Test
    void emptyPactHasNoFaction() {
        assertNull(BloodPactRules.effectiveFaction(FEY, 0));
        assertEquals(FEY, BloodPactRules.effectiveFaction(FEY, 1));
    }

    @Test
    void canAcceptChecksFactionAndCapacity() {
        assertTrue(BloodPactRules.canAccept(null, 0, 8, FEY));
        assertTrue(BloodPactRules.canAccept(FEY, 7, 8, FEY));
        assertFalse(BloodPactRules.canAccept(FEY, 8, 8, FEY));
        assertFalse(BloodPactRules.canAccept(DEMONS, 3, 8, FEY));
        // a stale faction of an empty pact does not matter
        assertTrue(BloodPactRules.canAccept(DEMONS, 0, 8, FEY));
        assertFalse(BloodPactRules.canAccept(null, 0, 8, null));
    }

    @Test
    void selectPactPrefersThePactOfTheFaction() {
        List<BloodPactRules.PactState> pacts = List.of(
                new BloodPactRules.PactState(null, 0),
                new BloodPactRules.PactState(DEMONS, 2),
                new BloodPactRules.PactState(FEY, 3));
        assertEquals(2, BloodPactRules.selectPact(pacts, FEY, 8));
        assertEquals(1, BloodPactRules.selectPact(pacts, DEMONS, 8));
        assertEquals(0, BloodPactRules.selectPact(pacts, "mna:undead", 8));
    }

    @Test
    void selectPactFallsBackToAnEmptyPactWhenTheFactionPactIsFull() {
        List<BloodPactRules.PactState> pacts = List.of(
                new BloodPactRules.PactState(FEY, 8),
                new BloodPactRules.PactState(null, 0));
        assertEquals(1, BloodPactRules.selectPact(pacts, FEY, 8));
        assertEquals(-1, BloodPactRules.selectPact(List.of(new BloodPactRules.PactState(FEY, 8)), FEY, 8));
        assertEquals(-1, BloodPactRules.selectPact(List.of(), FEY, 8));
    }

    @Test
    void interactUnbindsAnItemOfThisPact() {
        UUID pact = UUID.randomUUID();
        UUID item = UUID.randomUUID();
        assertEquals(BloodPactRules.Interaction.UNBIND,
                BloodPactRules.interact(pact, FEY, List.of(item), 8, item, FEY, pact));
    }

    @Test
    void interactBindsOrphanedItems() {
        UUID item = UUID.randomUUID();
        assertEquals(BloodPactRules.Interaction.BIND, BloodPactRules.interact(null, null, List.of(), 8, item, FEY, null));
        assertEquals(BloodPactRules.Interaction.BIND,
                BloodPactRules.interact(UUID.randomUUID(), FEY, List.of(UUID.randomUUID()), 8, item, FEY, null));
    }

    @Test
    void interactRebindsAnItemOfAnotherPact() {
        UUID item = UUID.randomUUID();
        assertEquals(BloodPactRules.Interaction.BIND,
                BloodPactRules.interact(UUID.randomUUID(), null, List.of(), 8, item, FEY, UUID.randomUUID()));
    }

    @Test
    void interactRemovesAStaleEntry() {
        UUID item = UUID.randomUUID();
        assertEquals(BloodPactRules.Interaction.REMOVE_STALE,
                BloodPactRules.interact(UUID.randomUUID(), FEY, List.of(item), 8, item, FEY, UUID.randomUUID()));
    }

    @Test
    void interactRefusesWrongFactionFullPactsAndNormalItems() {
        UUID pact = UUID.randomUUID();
        assertEquals(BloodPactRules.Interaction.WRONG_FACTION,
                BloodPactRules.interact(pact, DEMONS, List.of(UUID.randomUUID()), 8, UUID.randomUUID(), FEY, null));

        List<UUID> full = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            full.add(UUID.randomUUID());
        }
        assertEquals(BloodPactRules.Interaction.PACT_FULL,
                BloodPactRules.interact(pact, FEY, full, 8, UUID.randomUUID(), FEY, null));
        assertEquals(BloodPactRules.Interaction.NOT_A_PACT_ITEM,
                BloodPactRules.interact(pact, FEY, List.of(), 8, null, null, null));
    }

    @Test
    void foreignFactionsIgnoreOwnAndMissingFactions() {
        Set<String> foreign = BloodPactRules.foreignFactions(Arrays.asList(null, "fnc:blood_mage", FEY, FEY, DEMONS), "fnc:blood_mage");
        assertEquals(List.of(FEY, DEMONS), new ArrayList<>(foreign));
        assertTrue(BloodPactRules.foreignFactions(Arrays.asList(null, null), FEY).isEmpty());
    }
}
