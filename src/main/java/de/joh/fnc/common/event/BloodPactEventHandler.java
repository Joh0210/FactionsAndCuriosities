package de.joh.fnc.common.event;

import com.mna.api.events.SpellCastEvent;
import com.mna.api.events.SpellCraftedEvent;
import com.mna.api.spells.targeting.SpellSource;
import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.util.BloodPactHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Enforces the rules of the Blood Pact (see {@link BloodPactHelper}):
 * <br>- pact items that are not active cannot be used (right/left click, attacking, mining, using) or equipped;
 * <br>- equipped pact items that become inactive are moved into the inventory (dropped if it is full);
 * <br>- crafted spells become pact items, and spells of foreign factions need a matching pact to be cast.
 * <br>Crafting unlock and the binding of manaweaving and Eldrin outputs are done by the mixins in {@code de.joh.fnc.mixins}.
 * @author Joh0210
 */
@EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID)
public class BloodPactEventHandler {
    /**
     * Ticks between two checks of the equipped pact items of a player
     */
    private static final int CHECK_INTERVAL = 20;

    /**
     * Players whose equipped pact items are checked in their next tick. The check is deferred, because the events that
     * request it are posted while Minecraft or Curios iterate over the equipment.
     */
    private static final Set<UUID> PENDING_CHECKS = ConcurrentHashMap.newKeySet();

    /**
     * Shows the player that the item is locked (server only, in the action bar).
     */
    private static void notifyLocked(@NotNull Player player) {
        if (!player.level().isClientSide()) {
            player.displayClientMessage(Component.translatable("fnc.blood_pact.locked").withStyle(ChatFormatting.DARK_RED), true);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Using items
    // ------------------------------------------------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (BloodPactHelper.isLocked(event.getEntity(), event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            notifyLocked(event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (BloodPactHelper.isLocked(event.getEntity(), event.getItemStack())) {
            // the block itself can still be used (e.g. opening a chest), only the item is not
            event.setUseItem(TriState.FALSE);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (BloodPactHelper.isLocked(event.getEntity(), event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            notifyLocked(event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (BloodPactHelper.isLocked(event.getEntity(), event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (BloodPactHelper.isLocked(event.getEntity(), event.getItemStack())) {
            event.setCanceled(true);
            notifyLocked(event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBreakBlock(BlockEvent.BreakEvent event) {
        if (BloodPactHelper.isLocked(event.getPlayer(), event.getPlayer().getMainHandItem())) {
            event.setCanceled(true);
            notifyLocked(event.getPlayer());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(AttackEntityEvent event) {
        if (BloodPactHelper.isLocked(event.getEntity(), event.getEntity().getMainHandItem())) {
            event.setCanceled(true);
            notifyLocked(event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onStartUsing(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player player && BloodPactHelper.isLocked(player, event.getItem())) {
            event.setCanceled(true);
            notifyLocked(player);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Equipping items
    // ------------------------------------------------------------------------------------------------------------

    @SubscribeEvent
    public static void onCurioEquip(CurioCanEquipEvent event) {
        if (event.getEntity() instanceof Player player && BloodPactHelper.isLocked(player, event.getStack())) {
            event.setEquipResult(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()
                && event.getSlot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR && BloodPactHelper.isLocked(player, event.getTo())) {
            PENDING_CHECKS.add(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onCurioChange(CurioChangeEvent event) {
        // a pact was taken off (or changed): the items bound to it may be inactive now
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()
                && (BloodPactHelper.isPact(event.getFrom()) || BloodPactHelper.isLocked(player, event.getTo()))) {
            PENDING_CHECKS.add(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        boolean pending = PENDING_CHECKS.remove(player.getUUID());
        if (pending || player.tickCount % CHECK_INTERVAL == 0) {
            enforceLocks(player);
        }
    }

    /**
     * Moves every equipped pact item that is not active (armor and curios) into the inventory of the player, or drops
     * it if the inventory is full.
     */
    public static void enforceLocks(@NotNull Player player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                continue;
            }
            ItemStack stack = player.getItemBySlot(slot);
            if (BloodPactHelper.isLocked(player, stack)) {
                player.setItemSlot(slot, ItemStack.EMPTY);
                giveOrDrop(player, stack);
                notifyLocked(player);
            }
        }

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            for (Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                IDynamicStackHandler stacks = entry.getValue().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (BloodPactHelper.isLocked(player, stack)) {
                        stacks.setStackInSlot(i, ItemStack.EMPTY);
                        giveOrDrop(player, stack);
                        notifyLocked(player);
                    }
                }
            }
        });
    }

    private static void giveOrDrop(@NotNull Player player, @NotNull ItemStack stack) {
        if (!player.getInventory().add(stack) && !stack.isEmpty()) {
            player.drop(stack, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Spells
    // ------------------------------------------------------------------------------------------------------------

    @SubscribeEvent
    public static void onSpellCrafted(SpellCraftedEvent event) {
        if (event.getCraftedStack() != null && !event.getCraftedStack().isEmpty()) {
            BloodPactHelper.finishSpellCraft(event.getCrafter(), event.getCraftedStack(), event.getSpellRecipe());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onSpellCast(SpellCastEvent event) {
        SpellSource source = event.getSource();
        if (source == null || !source.isPlayerCaster() || event.getStack() == null) {
            return;
        }
        Player player = source.getPlayer();
        if (!BloodPactHelper.canCast(player, event.getStack(), event.getSpell())) {
            event.setCanceled(true);
            if (!player.level().isClientSide()) {
                player.displayClientMessage(Component.translatable("fnc.blood_pact.spell_locked").withStyle(ChatFormatting.DARK_RED), true);
            }
        }
    }
}
