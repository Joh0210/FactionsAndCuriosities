package de.joh.fnc.api.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * The rules of the Blood Pact that need no Minecraft classes: the health cost, which pact can take an item, and what
 * binding or unbinding an item does. Factions are given as their registry ID strings.
 * <br>Used by {@link BloodPactHelper}, and covered by unit tests.
 * @author Joh0210
 */
public final class BloodPactRules {
    private BloodPactRules() {
    }

    /**
     * Result of using a pact on an item (pact in the main hand, item in the off hand)
     */
    public enum Interaction {
        /**
         * The item is bound to this pact: the binding is removed and the item becomes an orphaned pact item.
         */
        UNBIND,
        /**
         * The item is bound to this pact now.
         */
        BIND,
        /**
         * The pact still lists the item, but the item was bound to another pact in the meantime: the stale entry is removed.
         */
        REMOVE_STALE,
        /**
         * Normal items can never become pact items.
         */
        NOT_A_PACT_ITEM,
        /**
         * The pact has no free slot.
         */
        PACT_FULL,
        /**
         * The pact holds items of another faction.
         */
        WRONG_FACTION
    }

    /**
     * A pact as seen by {@link #selectPact}
     * @param faction Faction of the pact, null if it holds no items
     * @param boundItems Number of items bound to the pact
     */
    public record PactState(@Nullable String faction, int boundItems) {
    }

    /**
     * @param boundItems Number of items bound to the pact
     * @param perPact Factor per worn pact
     * @param perItem Factor per bound item
     * @param dragonMagic Does the pact have Dragon Magic? Then the per-pact factor is not applied.
     * @return Factor on the maximum health of the wearer caused by one worn pact
     */
    public static double healthFactor(int boundItems, double perPact, double perItem, boolean dragonMagic) {
        return (dragonMagic ? 1.0 : perPact) * Math.pow(perItem, Math.max(0, boundItems));
    }

    /**
     * @param factors {@link #healthFactor} of every worn pact
     * @return Factor on the maximum health of the wearer caused by all worn pacts
     */
    public static double totalHealthFactor(@NotNull Collection<Double> factors) {
        double total = 1.0;
        for (double factor : factors) {
            total *= factor;
        }
        return total;
    }

    /**
     * @return The faction of a pact: a pact without items has no faction, even if its stored faction was not cleared.
     */
    @Nullable
    public static String effectiveFaction(@Nullable String pactFaction, int boundItems) {
        return boundItems <= 0 ? null : pactFaction;
    }

    /**
     * @param pactFaction Stored faction of the pact (null if empty)
     * @param boundItems Number of items bound to the pact
     * @param capacity Maximum number of items per pact
     * @param itemFaction Faction of the item
     * @return Can the pact take another item of this faction?
     */
    public static boolean canAccept(@Nullable String pactFaction, int boundItems, int capacity, @Nullable String itemFaction) {
        if (itemFaction == null || boundItems >= capacity) {
            return false;
        }
        String faction = effectiveFaction(pactFaction, boundItems);
        return faction == null || faction.equals(itemFaction);
    }

    /**
     * Chooses the pact a newly crafted item is bound to. A pact that already holds items of the faction is preferred
     * over an empty one, so empty pacts stay free for other factions.
     * @param pacts The worn pacts, in slot order
     * @param itemFaction Faction of the item
     * @param capacity Maximum number of items per pact
     * @return Index of the chosen pact in the list, -1 if no pact can take the item
     */
    public static int selectPact(@NotNull List<PactState> pacts, @NotNull String itemFaction, int capacity) {
        for (int i = 0; i < pacts.size(); i++) {
            PactState pact = pacts.get(i);
            if (itemFaction.equals(effectiveFaction(pact.faction(), pact.boundItems())) && pact.boundItems() < capacity) {
                return i;
            }
        }
        for (int i = 0; i < pacts.size(); i++) {
            PactState pact = pacts.get(i);
            if (effectiveFaction(pact.faction(), pact.boundItems()) == null && pact.boundItems() < capacity) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Decides what using a pact on an item does.
     * @param pactId ID of the pact, null if the pact was never used
     * @param pactFaction Stored faction of the pact
     * @param pactItems IDs of the items the pact lists
     * @param capacity Maximum number of items per pact
     * @param itemId ID of the item, null if it is no pact item
     * @param itemFaction Faction of the item
     * @param itemPactId ID of the pact the item is bound to, null if it is orphaned
     */
    @NotNull
    public static Interaction interact(@Nullable UUID pactId, @Nullable String pactFaction, @NotNull Collection<UUID> pactItems,
                                       int capacity, @Nullable UUID itemId, @Nullable String itemFaction, @Nullable UUID itemPactId) {
        if (itemId == null || itemFaction == null) {
            return Interaction.NOT_A_PACT_ITEM;
        }

        boolean listed = pactItems.contains(itemId);
        boolean boundHere = pactId != null && pactId.equals(itemPactId);
        if (listed) {
            return boundHere ? Interaction.UNBIND : Interaction.REMOVE_STALE;
        }

        String faction = effectiveFaction(pactFaction, pactItems.size());
        if (faction != null && !faction.equals(itemFaction)) {
            return Interaction.WRONG_FACTION;
        }
        if (pactItems.size() >= capacity) {
            return Interaction.PACT_FULL;
        }
        return Interaction.BIND;
    }

    /**
     * @param partFactions Factions of all parts of a spell (null for parts without faction)
     * @param ownFaction Faction of the caster
     * @return All factions of the parts that differ from the caster's faction, without duplicates
     */
    @NotNull
    public static Set<String> foreignFactions(@NotNull Collection<String> partFactions, @Nullable String ownFaction) {
        Set<String> result = new LinkedHashSet<>();
        for (String faction : partFactions) {
            if (faction != null && !Objects.equals(faction, ownFaction)) {
                result.add(faction);
            }
        }
        return result;
    }
}
