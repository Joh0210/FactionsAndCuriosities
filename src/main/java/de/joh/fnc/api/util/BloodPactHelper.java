package de.joh.fnc.api.util;

import com.mna.Registries;
import com.mna.api.faction.IFaction;
import com.mna.api.spells.base.IModifiedSpellPart;
import com.mna.api.spells.base.ISpellDefinition;
import com.mna.api.spells.parts.Modifier;
import com.mna.capabilities.playerdata.progression.PlayerProgressionProvider;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.init.ItemInit;
import de.joh.fnc.common.item.BloodPactItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Everything about the Blood Pact that other code (and other mods) may need: the NBT of pacts and pact items, which
 * pacts a player wears, whether a pact item is active, and the binding of crafted items.
 * <br>A <b>pact</b> is a {@link BloodPactItem}. It stores its ID, its faction (absent while it holds no item) and the
 * IDs of the items bound to it.
 * <br>A <b>pact item</b> is any item (or spell) a Blood Mage crafted for another faction through a pact. It stores its
 * own unique ID, its faction and the ID of the pact it is bound to (absent while it is orphaned).
 * <br>A pact item is <b>active</b> for a player if the player is a Blood Mage and wears a pact with that ID which still
 * lists the item. Only active pact items can be used or equipped, by any player.
 * <br>The rules that need no Minecraft classes are in {@link BloodPactRules}.
 * @author Joh0210
 */
public class BloodPactHelper {
    /**
     * Compound key on both pacts and pact items
     */
    public static final String KEY = "fnc_blood_pact";
    private static final String PACT_ID = "pact_id";
    private static final String FACTION = "faction";
    private static final String ITEMS = "items";
    private static final String ITEM_ID = "item_id";

    // ------------------------------------------------------------------------------------------------------------
    // Factions
    // ------------------------------------------------------------------------------------------------------------

    /**
     * @return Registry ID of the faction as string, null for no faction
     */
    @Nullable
    public static String factionId(@Nullable IFaction faction) {
        if (faction == null) {
            return null;
        }
        ResourceLocation id = Registries.Factions.get().getKey(faction);
        return id == null ? null : id.toString();
    }

    /**
     * @return The faction with this registry ID, null if there is none
     */
    @Nullable
    public static IFaction faction(@Nullable String factionId) {
        ResourceLocation id = factionId == null ? null : ResourceLocation.tryParse(factionId);
        return id == null ? null : Registries.Factions.get().getValue(id);
    }

    /**
     * @return The allied faction of the player, null if there is none
     */
    @Nullable
    public static IFaction alliedFaction(@Nullable Player player) {
        if (player == null) {
            return null;
        }
        return player.getCapability(PlayerProgressionProvider.PROGRESSION).map(p -> p.getAlliedFaction()).orElse(null);
    }

    /**
     * @return Is the player allied with the Blood Mages? Only Blood Mages can use pacts and pact items.
     */
    public static boolean isBloodMage(@Nullable Player player) {
        return player != null && alliedFaction(player) == FactionInit.BLOOD_MAGE;
    }

    // ------------------------------------------------------------------------------------------------------------
    // NBT of pacts
    // ------------------------------------------------------------------------------------------------------------

    @Nullable
    private static CompoundTag data(@NotNull ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(KEY, Tag.TAG_COMPOUND) ? tag.getCompound(KEY) : null;
    }

    @NotNull
    private static CompoundTag orCreateData(@NotNull ItemStack stack) {
        return stack.getOrCreateTagElement(KEY);
    }

    /**
     * @return Is the stack a Blood Pact?
     */
    public static boolean isPact(@NotNull ItemStack stack) {
        return stack.getItem() instanceof BloodPactItem;
    }

    /**
     * @return ID of the pact, null if it was never used
     */
    @Nullable
    public static UUID getPactId(@NotNull ItemStack pact) {
        CompoundTag data = data(pact);
        return data != null && data.hasUUID(PACT_ID) ? data.getUUID(PACT_ID) : null;
    }

    /**
     * @return ID of the pact, created on first use
     */
    @NotNull
    public static UUID getOrCreatePactId(@NotNull ItemStack pact) {
        UUID id = getPactId(pact);
        if (id == null) {
            id = UUID.randomUUID();
            orCreateData(pact).putUUID(PACT_ID, id);
        }
        return id;
    }

    /**
     * @return Registry ID of the faction of the pact, null while it holds no item
     */
    @Nullable
    public static String getPactFaction(@NotNull ItemStack pact) {
        CompoundTag data = data(pact);
        String faction = data != null && data.contains(FACTION, Tag.TAG_STRING) ? data.getString(FACTION) : null;
        return BloodPactRules.effectiveFaction(faction, getPactItems(pact).size());
    }

    /**
     * @return IDs of the items bound to the pact
     */
    @NotNull
    public static List<UUID> getPactItems(@NotNull ItemStack pact) {
        CompoundTag data = data(pact);
        if (data == null || !data.contains(ITEMS, Tag.TAG_LIST)) {
            return new ArrayList<>();
        }
        List<UUID> items = new ArrayList<>();
        for (Tag entry : data.getList(ITEMS, Tag.TAG_INT_ARRAY)) {
            items.add(NbtUtils.loadUUID(entry));
        }
        return items;
    }

    /**
     * Stores the items of the pact. The faction is cleared when the pact holds no item anymore.
     */
    private static void setPactItems(@NotNull ItemStack pact, @NotNull List<UUID> items, @Nullable String faction) {
        CompoundTag data = orCreateData(pact);
        ListTag list = new ListTag();
        for (UUID item : items) {
            list.add(NbtUtils.createUUID(item));
        }
        data.put(ITEMS, list);
        if (items.isEmpty() || faction == null) {
            data.remove(FACTION);
        } else {
            data.putString(FACTION, faction);
        }
    }

    /**
     * @return Maximum number of items per pact
     */
    public static int capacity() {
        return de.joh.fnc.common.util.CommonConfig.BLOOD_PACT_CAPACITY.get();
    }

    // ------------------------------------------------------------------------------------------------------------
    // NBT of pact items
    // ------------------------------------------------------------------------------------------------------------

    /**
     * @return Is the stack a pact item (bound or orphaned)?
     */
    public static boolean isPactItem(@NotNull ItemStack stack) {
        CompoundTag data = data(stack);
        return data != null && data.hasUUID(ITEM_ID) && !isPact(stack);
    }

    /**
     * @return Unique ID of the pact item, null if the stack is no pact item
     */
    @Nullable
    public static UUID getItemId(@NotNull ItemStack stack) {
        CompoundTag data = data(stack);
        return data != null && data.hasUUID(ITEM_ID) ? data.getUUID(ITEM_ID) : null;
    }

    /**
     * @return Registry ID of the faction of the pact item
     */
    @Nullable
    public static String getItemFaction(@NotNull ItemStack stack) {
        CompoundTag data = data(stack);
        return data != null && data.contains(FACTION, Tag.TAG_STRING) ? data.getString(FACTION) : null;
    }

    /**
     * @return ID of the pact the item is bound to, null if it is orphaned or no pact item
     */
    @Nullable
    public static UUID getBoundPactId(@NotNull ItemStack stack) {
        CompoundTag data = data(stack);
        return data != null && data.hasUUID(PACT_ID) ? data.getUUID(PACT_ID) : null;
    }

    /**
     * Removes all pact data from the stack, e.g. data copied from crafting inputs.
     */
    public static void removePactData(@NotNull ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(KEY)) {
            tag.remove(KEY);
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
    }

    /**
     * Turns the stack into an orphaned pact item of the faction, with a fresh unique ID.
     */
    public static void makePactItem(@NotNull ItemStack stack, @NotNull String factionId) {
        removePactData(stack);
        CompoundTag data = orCreateData(stack);
        data.putUUID(ITEM_ID, UUID.randomUUID());
        data.putString(FACTION, factionId);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Worn pacts and active items
    // ------------------------------------------------------------------------------------------------------------

    /**
     * @return All Blood Pacts the entity wears, in slot order
     */
    @NotNull
    public static List<SlotResult> getWornPacts(@Nullable LivingEntity entity) {
        if (entity == null || !ItemInit.BLOOD_PACT.isPresent()) {
            return Collections.emptyList();
        }
        return CuriosApi.getCuriosInventory(entity).map(handler -> handler.findCurios(ItemInit.BLOOD_PACT.get())).orElse(Collections.emptyList());
    }

    /**
     * A pact item is active for every player who wears its pact, whatever their faction: like every other faction
     * item, it can be traded. Only crafting through a pact and binding are reserved to Blood Mages.
     * @return Is the pact item active for the player? Non-pact items are never active.
     */
    public static boolean isActive(@Nullable Player player, @NotNull ItemStack stack) {
        UUID itemId = getItemId(stack);
        UUID pactId = getBoundPactId(stack);
        if (player == null || itemId == null || pactId == null || isPact(stack)) {
            return false;
        }
        for (SlotResult pact : getWornPacts(player)) {
            if (pactId.equals(getPactId(pact.stack())) && getPactItems(pact.stack()).contains(itemId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return Is the stack a pact item that the player cannot use right now?
     */
    public static boolean isLocked(@Nullable Player player, @NotNull ItemStack stack) {
        return isPactItem(stack) && !isActive(player, stack);
    }

    /**
     * @return Does the player wear a pact whose faction is the given one?
     */
    public static boolean wearsPactOf(@Nullable Player player, @Nullable String factionId) {
        if (factionId == null) {
            return false;
        }
        for (SlotResult pact : getWornPacts(player)) {
            if (factionId.equals(getPactFaction(pact.stack()))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Does the player hold or wear (hands, armor, curios) an active pact item of the faction?
     */
    public static boolean hasActivePactItemOf(@NotNull Player player, @NotNull String factionId) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (factionId.equals(getItemFaction(stack)) && isActive(player, stack)) {
                return true;
            }
        }
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> !handler.findCurios(stack -> factionId.equals(getItemFaction(stack)) && isActive(player, stack)).isEmpty())
                .orElse(false);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Crafting
    // ------------------------------------------------------------------------------------------------------------

    /**
     * Can the player craft a recipe (or spell) of the faction through a worn pact? This is only checked where M&A
     * would refuse the craft because of the faction: M&A's tier checks are never bypassed.
     * @param requirement Faction the recipe requires
     */
    public static boolean canPactCraft(@Nullable Player player, @Nullable IFaction requirement) {
        if (requirement == null || requirement == FactionInit.BLOOD_MAGE || !isBloodMage(player)) {
            return false;
        }
        String factionId = factionId(requirement);
        int capacity = capacity();
        for (SlotResult pact : getWornPacts(player)) {
            if (BloodPactRules.canAccept(getPactFaction(pact.stack()), getPactItems(pact.stack()).size(), capacity, factionId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prepares the output of a manaweaving or Eldrin craft: pact data copied from the inputs (or from an earlier
     * output) is removed. If a Blood Mage crafted the recipe of another faction through a pact, the output becomes a
     * pact item with a fresh ID and is bound to a worn pact. If no worn pact can take it anymore (it was taken off
     * while crafting), the output is an orphaned pact item.
     * @param crafter Player who crafted the recipe, may be null
     * @param output The output stack, modified in place
     * @param requirement Faction the recipe requires
     * @return the output
     */
    @NotNull
    public static ItemStack finishCraft(@Nullable Player crafter, @NotNull ItemStack output, @Nullable IFaction requirement) {
        if (output.isEmpty()) {
            return output;
        }
        removePactData(output);
        if (crafter != null && requirement != null && requirement != FactionInit.BLOOD_MAGE && isBloodMage(crafter)) {
            String factionId = factionId(requirement);
            if (factionId != null) {
                makePactItem(output, factionId);
                bindToWornPact(crafter, output);
            }
        }
        return output;
    }

    /**
     * Pact items that are consumed by a craft free their slot in the crafter's worn pacts, so upgrading pact gear
     * does not use up the pact.
     * @param crafter Player who crafted the recipe, may be null
     * @param inputs Consumed input stacks
     */
    public static void releaseConsumed(@Nullable Player crafter, @NotNull Collection<ItemStack> inputs) {
        if (crafter == null) {
            return;
        }
        for (ItemStack input : inputs) {
            UUID itemId = getItemId(input);
            UUID pactId = getBoundPactId(input);
            if (itemId == null || pactId == null || isPact(input)) {
                continue;
            }
            for (SlotResult pact : getWornPacts(crafter)) {
                if (pactId.equals(getPactId(pact.stack()))) {
                    List<UUID> items = getPactItems(pact.stack());
                    if (items.remove(itemId)) {
                        setPactItems(pact.stack(), items, getPactFaction(pact.stack()));
                    }
                }
            }
        }
    }

    /**
     * Binds a pact item to the best worn pact: one that already holds its faction is preferred over an empty one.
     * @return Was the item bound?
     */
    public static boolean bindToWornPact(@NotNull Player player, @NotNull ItemStack item) {
        String factionId = getItemFaction(item);
        if (factionId == null || getItemId(item) == null) {
            return false;
        }
        List<SlotResult> pacts = getWornPacts(player);
        List<BloodPactRules.PactState> states = new ArrayList<>();
        for (SlotResult pact : pacts) {
            states.add(new BloodPactRules.PactState(getPactFaction(pact.stack()), getPactItems(pact.stack()).size()));
        }
        int index = BloodPactRules.selectPact(states, factionId, capacity());
        if (index < 0) {
            return false;
        }
        bind(pacts.get(index).stack(), item);
        return true;
    }

    /**
     * Binds the pact item to the pact, without checking capacity or faction.
     */
    private static void bind(@NotNull ItemStack pact, @NotNull ItemStack item) {
        UUID itemId = getItemId(item);
        String factionId = getItemFaction(item);
        if (itemId == null || factionId == null) {
            return;
        }
        List<UUID> items = getPactItems(pact);
        if (!items.contains(itemId)) {
            items.add(itemId);
        }
        setPactItems(pact, items, factionId);
        orCreateData(item).putUUID(PACT_ID, getOrCreatePactId(pact));
    }

    /**
     * Uses the pact on the item: unbinds it, binds it, or removes a stale entry (see {@link BloodPactRules#interact}).
     * Only the results {@link BloodPactRules.Interaction#UNBIND}, {@link BloodPactRules.Interaction#BIND} and
     * {@link BloodPactRules.Interaction#REMOVE_STALE} change the stacks.
     */
    @NotNull
    public static BloodPactRules.Interaction interact(@NotNull ItemStack pact, @NotNull ItemStack item) {
        if (isPact(item)) {
            return BloodPactRules.Interaction.NOT_A_PACT_ITEM;
        }
        UUID itemId = getItemId(item);
        List<UUID> items = getPactItems(pact);
        BloodPactRules.Interaction result = BloodPactRules.interact(getPactId(pact), getPactFaction(pact), items,
                capacity(), itemId, getItemFaction(item), getBoundPactId(item));

        switch (result) {
            case UNBIND -> {
                items.remove(itemId);
                setPactItems(pact, items, getPactFaction(pact));
                CompoundTag data = data(item);
                if (data != null) {
                    data.remove(PACT_ID);
                }
            }
            case REMOVE_STALE -> {
                items.remove(itemId);
                setPactItems(pact, items, getPactFaction(pact));
            }
            case BIND -> bind(pact, item);
            default -> {
            }
        }
        return result;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Spells
    // ------------------------------------------------------------------------------------------------------------

    /**
     * @return Registry IDs of the factions of all parts of the spell that differ from the player's faction
     */
    @NotNull
    public static Set<String> foreignSpellFactions(@NotNull ISpellDefinition spell, @Nullable Player player) {
        List<String> parts = new ArrayList<>();
        IModifiedSpellPart<?> shape = spell.getShape();
        if (shape != null && shape.getPart() != null) {
            parts.add(factionId(shape.getPart().getFactionRequirement()));
        }
        for (Object component : spell.getComponents()) {
            if (component instanceof IModifiedSpellPart<?> part && part.getPart() != null) {
                parts.add(factionId(part.getPart().getFactionRequirement()));
            }
        }
        for (Object modifier : spell.getModifiers()) {
            if (modifier instanceof Modifier part) {
                parts.add(factionId(part.getFactionRequirement()));
            }
        }
        return BloodPactRules.foreignFactions(parts, factionId(alliedFaction(player)));
    }

    /**
     * Can the player craft the spell through a pact? All foreign parts must belong to one faction, and a worn pact
     * must be able to take a spell of it.
     */
    public static boolean canPactCraftSpell(@Nullable Player player, @NotNull ISpellDefinition spell) {
        Set<String> foreign = foreignSpellFactions(spell, player);
        return foreign.size() == 1 && canPactCraft(player, faction(foreign.iterator().next()));
    }

    /**
     * Tags a crafted spell: if a Blood Mage crafted it with parts of exactly one other faction, it becomes a pact
     * item of that faction. Pact data of the inputs is removed in any case.
     */
    public static void finishSpellCraft(@Nullable Player crafter, @NotNull ItemStack spellStack, @NotNull ISpellDefinition spell) {
        removePactData(spellStack);
        if (crafter == null || !isBloodMage(crafter)) {
            return;
        }
        Set<String> foreign = foreignSpellFactions(spell, crafter);
        if (foreign.size() == 1) {
            makePactItem(spellStack, foreign.iterator().next());
            bindToWornPact(crafter, spellStack);
        }
    }

    /**
     * Can the player cast the spell from this stack? A spell stack that is a pact item must be active (its pact worn
     * by the caster, whatever their faction). A Blood Mage
     * also needs a worn pact for every foreign faction of the spell, wherever the spell is stored. Other players
     * cast foreign spells as M&A allows.
     */
    public static boolean canCast(@Nullable Player player, @NotNull ItemStack stack, @NotNull ISpellDefinition spell) {
        if (isLocked(player, stack)) {
            return false;
        }
        if (!isBloodMage(player)) {
            return true;
        }
        for (String faction : foreignSpellFactions(spell, player)) {
            if (!wearsPactOf(player, faction)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Ire
    // ------------------------------------------------------------------------------------------------------------

    /**
     * Does a pact keep the faction from raising its ire (faction aggression) against the player? This is the case
     * for a Blood Mage who wears a pact of the faction, when they cast a spell of it or use an active pact item of it
     * (held or equipped).
     * @param faction Faction whose ire would rise
     * @param spell Is the ire caused by casting a spell (otherwise by using an item)?
     */
    public static boolean suppressesIre(@Nullable Player player, @Nullable IFaction faction, boolean spell) {
        String factionId = factionId(faction);
        if (factionId == null || !isBloodMage(player) || !wearsPactOf(player, factionId)) {
            return false;
        }
        return spell || hasActivePactItemOf(player, factionId);
    }
}
