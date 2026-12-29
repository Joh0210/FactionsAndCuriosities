package de.joh.fnc.gametest;

import com.mna.api.capabilities.IPlayerProgression;
import com.mna.api.events.SpellCastEvent;
import com.mna.api.events.SpellCraftedEvent;
import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import com.mna.api.spells.collections.Components;
import com.mna.api.spells.collections.Shapes;
import com.mna.api.spells.targeting.SpellSource;
import com.mna.blocks.tileentities.EldrinAltarTile;
import com.mna.blocks.tileentities.ManaweavingAltarTile;
import com.mna.capabilities.playerdata.progression.PlayerProgressionProvider;
import com.mna.entities.utility.PresentItem;
import com.mna.factions.Factions;
import com.mna.recipes.eldrin.EldrinAltarRecipe;
import com.mna.recipes.manaweaving.ManaweavingPattern;
import com.mna.recipes.manaweaving.ManaweavingPatternHelper;
import com.mna.spells.crafting.SpellRecipe;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import de.joh.fnc.api.util.BloodPactHelper;
import de.joh.fnc.api.util.BloodPactRules;
import de.joh.fnc.common.event.BloodPactEventHandler;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.init.ItemInit;
import de.joh.fnc.common.item.BloodPactItem;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.fnc.FactionsAndCuriosities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * GameTests of the Blood Pact: crafting through a pact (manaweaving, Eldrin Altar, spells), the lock of inactive pact
 * items, binding and unbinding, the health cost, ire and casting. The recipes used here live in the gametest
 * resources ({@code fnc:gametest/*}).
 * <p>
 * The mock player is not ticked by the server, so the tests call the tick logic (curio tick, lock check, altar tick)
 * themselves.
 * @author Joh0210
 */
@GameTestHolder(FactionsAndCuriosities.MOD_ID)
@PrefixGameTestTemplate(false)
public class BloodPactGameTests {
    private static final String TEMPLATE = "empty";
    private static final BlockPos ALTAR = new BlockPos(2, 1, 2);
    private static final ResourceLocation CIRCLE = ResourceLocation.fromNamespaceAndPath("mna", "manaweave_patterns/circle");
    private static final ResourceLocation ELDRIN_FEY_AXE = ResourceLocation.fromNamespaceAndPath(FactionsAndCuriosities.MOD_ID, "gametest/fey_axe");

    // ------------------------------------------------------------------------------------------------------------
    // Manaweaving
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void manaweavingThroughPactCreatesBoundPactItem(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ItemStack pact = wearPact(player, 0);
            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            check(startWeaving(helper, altar, player, Items.DEAD_BUSH, Items.DIRT), "a Blood Mage with a pact can start a fey recipe");

            ItemStack output = finishWeaving(helper, altar);
            check(output.is(Items.IRON_SWORD), "the output is crafted, got " + output);
            check(BloodPactHelper.isPactItem(output), "the output is a pact item");
            check("mna:fey".equals(BloodPactHelper.getItemFaction(output)), "the pact item belongs to the fey");
            check(BloodPactHelper.getPactId(pact).equals(BloodPactHelper.getBoundPactId(output)), "the item is bound to the worn pact");
            check(BloodPactHelper.getPactItems(pact).contains(BloodPactHelper.getItemId(output)), "the pact lists the item");
            check("mna:fey".equals(BloodPactHelper.getPactFaction(pact)), "the pact took the faction of the item");
            check(BloodPactHelper.isActive(player, output), "the item is active while the pact is worn");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void manaweavingWithoutPactIsRefused(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            check(!startWeaving(helper, altar, player, Items.DEAD_BUSH, Items.DIRT), "a Blood Mage without a pact cannot craft fey recipes");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void manaweavingKeepsTierCheck(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            wearPact(player, 0);
            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            check(!startWeaving(helper, altar, player, Items.DEAD_BUSH, Items.GRAVEL), "the pact does not bypass the tier of the recipe");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void manaweavingRefusesPactOfOtherFaction(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ItemStack pact = wearPact(player, 0);
            ItemStack demonItem = pactItem(Items.GOLDEN_SWORD, Factions.DEMONS);
            check(BloodPactHelper.bindToWornPact(player, demonItem), "a demon item can be bound to the empty pact");
            check("mna:demons".equals(BloodPactHelper.getPactFaction(pact)), "the pact belongs to the demons now");

            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            check(!startWeaving(helper, altar, player, Items.DEAD_BUSH, Items.DIRT), "a demon pact cannot craft fey recipes");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void manaweavingRefusesFullPact(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ItemStack pact = wearPact(player, 0);
            for (int i = 0; i < BloodPactHelper.capacity(); i++) {
                check(BloodPactHelper.bindToWornPact(player, pactItem(Items.IRON_SWORD, Factions.FEY)), "item " + i + " fits into the pact");
            }
            check(BloodPactHelper.getPactItems(pact).size() == BloodPactHelper.capacity(), "the pact is full");
            check(!BloodPactHelper.bindToWornPact(player, pactItem(Items.IRON_SWORD, Factions.FEY)), "a full pact takes no further item");

            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            check(!startWeaving(helper, altar, player, Items.DEAD_BUSH, Items.DIRT), "a full pact cannot craft");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void manaweavingOfOwnFactionStaysNormal(GameTestHelper helper) {
        ServerPlayer player = player(helper, Factions.FEY, 1);
        try {
            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            check(startWeaving(helper, altar, player, Items.DEAD_BUSH, Items.DIRT), "a fey player crafts a fey recipe");
            ItemStack output = finishWeaving(helper, altar);
            check(output.is(Items.IRON_SWORD), "the output is crafted, got " + output);
            check(!BloodPactHelper.isPactItem(output), "items crafted without a pact are normal items");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void manaweavingUpgradeRebindsPactItem(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ItemStack pact = wearPact(player, 0);
            ItemStack input = pactItem(Items.IRON_SWORD, Factions.FEY);
            check(BloodPactHelper.bindToWornPact(player, input), "the input is bound");
            UUID inputId = BloodPactHelper.getItemId(input);

            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            altar.setItem(0, input);
            altar.setItem(1, new ItemStack(Items.CLAY_BALL));
            altar.pushPattern(circle(helper), player);
            check(altar.isCrafting(), "the copy_nbt recipe starts");

            ItemStack output = finishWeaving(helper, altar);
            check(output.is(Items.DIAMOND_SWORD), "the upgrade is crafted, got " + output);
            UUID outputId = BloodPactHelper.getItemId(output);
            check(outputId != null && !outputId.equals(inputId), "the upgrade gets a fresh item ID");
            List<UUID> items = BloodPactHelper.getPactItems(pact);
            check(items.contains(outputId), "the pact lists the upgrade");
            check(!items.contains(inputId), "the consumed input freed its slot");
            check(items.size() == 1, "the pact holds exactly one item, got " + items.size());
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Eldrin Altar
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void eldrinAltarOutputBecomesPactItem(GameTestHelper helper) throws ReflectiveOperationException {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ItemStack pact = wearPact(player, 0);
            ItemStack consumed = pactItem(Items.IRON_SWORD, Factions.FEY);
            check(BloodPactHelper.bindToWornPact(player, consumed), "the consumed input is bound");

            helper.setBlock(ALTAR, block("mna:eldrin_altar"));
            BlockEntity blockEntity = helper.getBlockEntity(ALTAR);
            if (!(blockEntity instanceof EldrinAltarTile altar)) {
                throw new GameTestAssertException("no Eldrin Altar at " + ALTAR);
            }
            RecipeHolder<?> recipe = helper.getLevel().getRecipeManager().byKey(ELDRIN_FEY_AXE)
                    .orElseThrow(() -> new GameTestAssertException("missing recipe " + ELDRIN_FEY_AXE));

            // the state of the altar right before the craft completes
            altar.setPlayerReference(player);
            setField(altar, "__cachedRecipe", recipe.value());
            setField(altar, "stageTicks", 130);
            @SuppressWarnings("unchecked")
            List<EldrinAltarTile.CollectedItem> collected = (List<EldrinAltarTile.CollectedItem>) getField(altar, "collectedItems");
            collected.add(new EldrinAltarTile.CollectedItem(altar.getBlockPos(), consumed));
            Method complete = EldrinAltarTile.class.getDeclaredMethod("tickLogic_complete");
            complete.setAccessible(true);
            complete.invoke(altar);

            List<PresentItem> presents = helper.getLevel().getEntitiesOfClass(PresentItem.class, new AABB(altar.getBlockPos()).inflate(3));
            check(presents.size() == 1, "the altar presents one item, got " + presents.size());
            ItemStack output = presents.get(0).getItem();
            presents.forEach(Entity::discard);

            check(output.is(Items.IRON_AXE), "the output is crafted, got " + output);
            check(BloodPactHelper.isPactItem(output), "the output is a pact item");
            check(BloodPactHelper.getPactItems(pact).contains(BloodPactHelper.getItemId(output)), "the pact lists the output");
            check(!BloodPactHelper.getPactItems(pact).contains(BloodPactHelper.getItemId(consumed)), "the consumed input freed its slot");
            check(!BloodPactHelper.isPactItem(((EldrinAltarRecipe) recipe.value()).getResultItem()), "the cached recipe result stays untouched");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Lock
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void inactivePactItemIsLocked(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            wearPact(player, 0);
            ItemStack sword = pactItem(Items.IRON_SWORD, Factions.FEY);
            check(BloodPactHelper.bindToWornPact(player, sword), "the sword is bound");
            player.setItemInHand(InteractionHand.MAIN_HAND, sword);
            Entity target = helper.spawnWithNoFreeWill(EntityType.PIG, ALTAR);

            check(!BloodPactHelper.isLocked(player, sword), "the sword is active while the pact is worn");
            check(CommonHooks.onItemRightClick(player, InteractionHand.MAIN_HAND) == null, "an active item can be used");
            check(CommonHooks.onPlayerAttackTarget(player, target), "an active item can attack");

            takeOffPact(player, 0);
            check(BloodPactHelper.isLocked(player, sword), "the sword is locked without its pact");
            InteractionResult use = CommonHooks.onItemRightClick(player, InteractionHand.MAIN_HAND);
            check(use != null, "a locked item cannot be used");
            check(!CommonHooks.onPlayerAttackTarget(player, target), "a locked item cannot attack");
            check(CommonHooks.onLeftClickBlock(player, helper.absolutePos(ALTAR), Direction.UP, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK).isCanceled(), "a locked item cannot mine");

            ServerPlayer other = player(helper, Factions.FEY, 1);
            try {
                other.setItemInHand(InteractionHand.MAIN_HAND, sword.copy());
                check(CommonHooks.onItemRightClick(other, InteractionHand.MAIN_HAND) != null, "pact items are locked for other players who do not wear the pact");
            } finally {
                remove(other);
            }
            target.discard();
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void lockedEquipmentIsMovedToInventory(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ItemStack helmet = pactItem(Items.IRON_HELMET, Factions.FEY);
            ItemStack expected = helmet.copy();
            player.setItemSlot(EquipmentSlot.HEAD, helmet);
            BloodPactEventHandler.enforceLocks(player);
            check(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty(), "the locked helmet is taken off");
            check(player.getInventory().contains(expected), "the locked helmet is in the inventory");

            CurioCanEquipEvent equip = new CurioCanEquipEvent(expected, new SlotContext("ring", player, 0, false, true), TriState.DEFAULT);
            NeoForge.EVENT_BUS.post(equip);
            check(equip.getEquipResult() == TriState.FALSE, "a locked item cannot be equipped as a curio");

            CurioCanEquipEvent normal = new CurioCanEquipEvent(new ItemStack(Items.IRON_HELMET), new SlotContext("ring", player, 0, false, true), TriState.DEFAULT);
            NeoForge.EVENT_BUS.post(normal);
            check(normal.getEquipResult() != TriState.FALSE, "normal items are not affected");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Binding
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void bindAndUnbind(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            ItemStack first = wearPact(player, 0);
            ItemStack second = wearPact(player, 1);
            ItemStack item = pactItem(Items.IRON_SWORD, Factions.FEY);
            UUID itemId = BloodPactHelper.getItemId(item);
            check(BloodPactHelper.bindToWornPact(player, item), "the item is bound");

            check(BloodPactHelper.interact(first, item) == BloodPactRules.Interaction.UNBIND, "the bound pact unbinds the item");
            check(BloodPactHelper.isPactItem(item) && BloodPactHelper.getBoundPactId(item) == null, "the item is an orphaned pact item");
            check(BloodPactHelper.getPactFaction(first) == null, "the empty pact lost its faction");
            check(BloodPactHelper.isLocked(player, item), "an orphaned item is locked");

            check(BloodPactHelper.interact(first, item) == BloodPactRules.Interaction.BIND, "the item is bound again");
            check(BloodPactHelper.interact(second, item) == BloodPactRules.Interaction.BIND, "the item can be rebound to another pact");
            check(BloodPactHelper.getPactItems(first).contains(itemId), "the old pact keeps a stale entry");
            check(BloodPactHelper.isActive(player, item), "the item is active through the new pact");
            check(BloodPactHelper.interact(first, item) == BloodPactRules.Interaction.REMOVE_STALE, "the stale entry can be removed");
            check(BloodPactHelper.getPactItems(first).isEmpty(), "the old pact is empty again");

            check(BloodPactHelper.interact(first, new ItemStack(Items.IRON_SWORD)) == BloodPactRules.Interaction.NOT_A_PACT_ITEM, "normal items never become pact items");
            check(BloodPactHelper.interact(second, pactItem(Items.GOLDEN_SWORD, Factions.DEMONS)) == BloodPactRules.Interaction.WRONG_FACTION, "a fey pact refuses demon items");

            ItemStack nonBloodMageMessage = second.copy();
            ServerPlayer other = player(helper, Factions.FEY, 1);
            try {
                BloodPactItem.interact(other, nonBloodMageMessage, item);
                check(BloodPactHelper.getPactItems(nonBloodMageMessage).contains(itemId), "only Blood Mages can use pacts");
            } finally {
                remove(other);
            }
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Pacts worn by other factions
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void tradedPactWorksForOtherFactions(GameTestHelper helper) {
        ServerPlayer bloodMage = player(helper, FactionInit.BLOOD_MAGE, 1);
        ServerPlayer fey = player(helper, Factions.FEY, 1);
        try {
            // a Blood Mage seals demon gear and a demon spell into a pact ...
            ItemStack sealed = wearPact(bloodMage, 0);
            ItemStack sword = pactItem(Items.GOLDEN_SWORD, Factions.DEMONS);
            check(BloodPactHelper.bindToWornPact(bloodMage, sword), "the demon sword is bound");
            SpellRecipe demonSpell = new SpellRecipe();
            demonSpell.setShape(Shapes.TOUCH.get());
            demonSpell.addComponent(Components.BACKDRAFT.get());
            ItemStack spellStack = new ItemStack(item("mna:spell"));
            NeoForge.EVENT_BUS.post(new SpellCraftedEvent(demonSpell, bloodMage, spellStack, Collections.emptyList()));
            check(BloodPactHelper.isPactItem(spellStack), "the demon spell is a pact item");

            // ... and trades the pact and its items to a fey player
            ItemStack traded = sealed.copy();
            takeOffPact(bloodMage, 0);
            ItemStack pact = wearPact(fey, 0, traded);
            check(BloodPactHelper.isActive(fey, sword), "a traded pact activates its items for any wearer");
            check(!BloodPactHelper.isActive(bloodMage, sword), "the items follow the pact, not the Blood Mage");
            fey.setItemInHand(InteractionHand.MAIN_HAND, sword);
            check(CommonHooks.onItemRightClick(fey, InteractionHand.MAIN_HAND) == null, "the fey player can use the demon sword");
            check(!cast(fey, spellStack, demonSpell), "the fey player can cast the demon spell of the pact");

            // crafting through a pact and binding stay with the Blood Mages
            check(!BloodPactHelper.canPactCraft(fey, Factions.DEMONS), "only Blood Mages craft through a pact");
            ManaweavingAltarTile altar = placeManaweavingAltar(helper);
            check(!startWeaving(helper, altar, fey, Items.DEAD_BUSH, Items.SAND), "a fey player cannot craft demon recipes through a pact");
            List<UUID> before = BloodPactHelper.getPactItems(pact);
            BloodPactItem.interact(fey, pact, sword);
            check(BloodPactHelper.getPactItems(pact).equals(before), "only Blood Mages can bind or unbind items");
            check(!BloodPactHelper.suppressesIre(fey, Factions.DEMONS, true), "the pact keeps no ire from a fey player");

            // wearing the pact angers the Blood Mages
            IPlayerProgression progression = progression(fey);
            double ire = progression.getRaidChance(FactionInit.BLOOD_MAGE);
            fey.tickCount = CommonConfig.BLOOD_PACT_IRE_INTERVAL.get();
            tickPact(fey, pact, 0);
            check(progression.getRaidChance(FactionInit.BLOOD_MAGE) > ire, "a worn pact raises the ire of the Blood Mages against other factions");
            fey.tickCount++;
            double afterTick = progression.getRaidChance(FactionInit.BLOOD_MAGE);
            tickPact(fey, pact, 0);
            check(progression.getRaidChance(FactionInit.BLOOD_MAGE) == afterTick, "the ire only rises every few seconds");

            IPlayerProgression bloodMageProgression = progression(bloodMage);
            ItemStack own = wearPact(bloodMage, 0);
            double ownIre = bloodMageProgression.getRaidChance(FactionInit.BLOOD_MAGE);
            bloodMage.tickCount = CommonConfig.BLOOD_PACT_IRE_INTERVAL.get();
            tickPact(bloodMage, own, 0);
            check(bloodMageProgression.getRaidChance(FactionInit.BLOOD_MAGE) == ownIre, "Blood Mages wear their pacts without ire");
        } finally {
            remove(fey);
            remove(bloodMage);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Health
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void pactsLowerMaxHealth(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            double perPact = CommonConfig.BLOOD_PACT_HEALTH_FACTOR_PER_PACT.get();
            double perItem = CommonConfig.BLOOD_PACT_HEALTH_FACTOR_PER_ITEM.get();
            double base = player.getAttributeBaseValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);

            ItemStack first = wearPact(player, 0);
            check(BloodPactHelper.bindToWornPact(player, pactItem(Items.IRON_SWORD, Factions.FEY)), "first item bound");
            check(BloodPactHelper.bindToWornPact(player, pactItem(Items.IRON_AXE, Factions.FEY)), "second item bound");
            tickPact(player, first, 0);
            checkHealth(player, base * perPact * perItem * perItem);

            ItemStack second = wearPact(player, 1);
            tickPact(player, second, 1);
            checkHealth(player, base * perPact * perItem * perItem * perPact);

            ((BloodPactItem) second.getItem()).onUnequip(new SlotContext("ring", player, 1, false, true), ItemStack.EMPTY, second);
            takeOffPact(player, 1);
            checkHealth(player, base * perPact * perItem * perItem);
            check(player.getHealth() <= player.getMaxHealth(), "the health is clamped to the new maximum");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Ire
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void activePactItemCausesNoIre(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            IPlayerProgression progression = progression(player);
            Item feyHelmet = item("mna:fey_armor_head");
            check(feyHelmet instanceof IFactionSpecific, "the fey helmet is faction specific");

            wearPact(player, 0);
            ItemStack helmet = pactItem(feyHelmet, Factions.FEY);
            check(BloodPactHelper.bindToWornPact(player, helmet), "the helmet is bound");
            player.setItemSlot(EquipmentSlot.HEAD, helmet);

            double before = progression.getRaidChance(Factions.FEY);
            ((IFactionSpecific) feyHelmet).usedByPlayer(player);
            check(progression.getRaidChance(Factions.FEY) == before, "an active pact item of the faction causes no ire");

            progression.incrementFactionAggro(Factions.FEY, 0.1F, 0.1F);
            double afterOther = progression.getRaidChance(Factions.FEY);
            check(afterOther > before, "other sources of ire are not suppressed");

            takeOffPact(player, 0);
            ((IFactionSpecific) feyHelmet).usedByPlayer(player);
            check(progression.getRaidChance(Factions.FEY) > afterOther, "without the pact, the faction gets angry");
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Spells
    // ------------------------------------------------------------------------------------------------------------

    @GameTest(template = TEMPLATE)
    public static void spellsThroughPact(GameTestHelper helper) {
        ServerPlayer player = player(helper, FactionInit.BLOOD_MAGE, 1);
        try {
            SpellRecipe feySpell = new SpellRecipe();
            feySpell.setShape(Shapes.TOUCH.get());
            feySpell.addComponent(Components.CONFUSE.get());
            SpellRecipe mixedSpell = new SpellRecipe();
            mixedSpell.setShape(Shapes.TOUCH.get());
            mixedSpell.addComponent(Components.CONFUSE.get());
            mixedSpell.addComponent(Components.BACKDRAFT.get());

            check(!BloodPactHelper.canPactCraftSpell(player, feySpell), "no spell of another faction without a pact");
            ItemStack pact = wearPact(player, 0);
            check(BloodPactHelper.canPactCraftSpell(player, feySpell), "a pact allows a fey spell");
            check(!BloodPactHelper.canPactCraftSpell(player, mixedSpell), "spells may contain only one foreign faction");

            ItemStack spellStack = new ItemStack(item("mna:spell"));
            NeoForge.EVENT_BUS.post(new SpellCraftedEvent(feySpell, player, spellStack, Collections.emptyList()));
            check(BloodPactHelper.isPactItem(spellStack), "the crafted spell is a pact item");
            check(BloodPactHelper.getPactItems(pact).contains(BloodPactHelper.getItemId(spellStack)), "the pact lists the spell");

            check(!cast(player, spellStack, feySpell), "an active fey spell can be cast");
            check(cast(player, new ItemStack(item("mna:spell")), mixedSpell), "a demon part without a demon pact cannot be cast");

            takeOffPact(player, 0);
            check(cast(player, spellStack, feySpell), "a spell without its pact cannot be cast");

            ServerPlayer fey = player(helper, Factions.FEY, 1);
            try {
                check(!cast(fey, new ItemStack(item("mna:spell")), feySpell), "other players cast as M&A allows");
            } finally {
                remove(fey);
            }
        } finally {
            remove(player);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------------------------------------------

    private static ServerPlayer player(@NotNull GameTestHelper helper, @Nullable IFaction faction, int tier) {
        ServerPlayer player = mockPlayer(helper);
        IPlayerProgression progression = progression(player);
        progression.setAlliedFaction(faction, player);
        progression.setTier(tier, player, false);
        return player;
    }

    private static IPlayerProgression progression(@NotNull Player player) {
        return player.getExistingData(PlayerProgressionProvider.PROGRESSION).orElseThrow(() -> new GameTestAssertException("the player has no progression"));
    }

    /**
     * Creates a player in the test level and in the player list of the server. {@link GameTestHelper#makeMockServerPlayerInLevel()}
     * cannot be used: it logs the player in, which needs a connection that passed the configuration phase.
     * The connection of this player ends in an embedded channel, so packets sent to them go nowhere.
     */
    private static ServerPlayer mockPlayer(@NotNull GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "fnc-test-player");
        ServerPlayer player = new ServerPlayer(server, level, profile, ClientInformation.createDefault());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        NetworkRegistry.configureMockConnection(connection);
        new ServerGamePacketListenerImpl(server, connection, player, CommonListenerCookie.createInitial(profile, false));
        Vec3 pos = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(0, 1, 0)));
        player.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        level.addNewPlayer(player);
        try {
            players(server).add(player);
            playersByUUID(server).put(player.getUUID(), player);
        } catch (ReflectiveOperationException e) {
            throw new GameTestAssertException("cannot add the test player to the player list: " + e);
        }
        return player;
    }

    private static void remove(@NotNull ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            try {
                players(server).remove(player);
                playersByUUID(server).remove(player.getUUID());
            } catch (ReflectiveOperationException e) {
                throw new GameTestAssertException("cannot remove the test player from the player list: " + e);
            }
        }
        player.serverLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
    }

    @SuppressWarnings("unchecked")
    private static List<ServerPlayer> players(@NotNull MinecraftServer server) throws ReflectiveOperationException {
        return (List<ServerPlayer>) field(server.getPlayerList(), PlayerList.class, "players").get(server.getPlayerList());
    }

    @SuppressWarnings("unchecked")
    private static Map<UUID, ServerPlayer> playersByUUID(@NotNull MinecraftServer server) throws ReflectiveOperationException {
        return (Map<UUID, ServerPlayer>) field(server.getPlayerList(), PlayerList.class, "playersByUUID").get(server.getPlayerList());
    }

    private static ICurioStacksHandler rings(@NotNull Player player) {
        return CuriosApi.getCuriosInventory(player).flatMap(handler -> handler.getStacksHandler("ring"))
                .orElseThrow(() -> new GameTestAssertException("the player has no ring slots"));
    }

    /**
     * Puts a new Blood Pact into a ring slot.
     * @return The pact stack in the slot
     */
    private static ItemStack wearPact(@NotNull Player player, int slot) {
        return wearPact(player, slot, new ItemStack(ItemInit.BLOOD_PACT.get()));
    }

    /**
     * Puts the given Blood Pact into a ring slot.
     * @return The pact stack in the slot
     */
    private static ItemStack wearPact(@NotNull Player player, int slot, @NotNull ItemStack stack) {
        ICurioStacksHandler rings = rings(player);
        check(slot < rings.getSlots(), "the player has ring slot " + slot);
        rings.getStacks().setStackInSlot(slot, stack);
        ItemStack pact = rings.getStacks().getStackInSlot(slot);
        BloodPactHelper.getOrCreatePactId(pact);
        return pact;
    }

    private static void takeOffPact(@NotNull Player player, int slot) {
        rings(player).getStacks().setStackInSlot(slot, ItemStack.EMPTY);
    }

    private static void tickPact(@NotNull Player player, @NotNull ItemStack pact, int slot) {
        ((BloodPactItem) pact.getItem()).curioTick(new SlotContext("ring", player, slot, false, true), pact);
    }

    private static void checkHealth(@NotNull Player player, double expected) {
        check(Math.abs(player.getMaxHealth() - expected) < 1.0E-3, "max health should be " + expected + ", got " + player.getMaxHealth());
    }

    private static ItemStack pactItem(@NotNull Item item, @NotNull IFaction faction) {
        ItemStack stack = new ItemStack(item);
        BloodPactHelper.makePactItem(stack, BloodPactHelper.factionId(faction));
        return stack;
    }

    /**
     * @return Was the cast cancelled?
     */
    private static boolean cast(@NotNull Player player, @NotNull ItemStack stack, @NotNull SpellRecipe spell) {
        SpellCastEvent event = new SpellCastEvent(spell, new SpellSource(player, InteractionHand.MAIN_HAND), stack, null);
        NeoForge.EVENT_BUS.post(event);
        return event.isCanceled();
    }

    private static ManaweavingAltarTile placeManaweavingAltar(@NotNull GameTestHelper helper) {
        helper.setBlock(ALTAR, block("mna:manaweaving_altar"));
        BlockEntity blockEntity = helper.getBlockEntity(ALTAR);
        if (!(blockEntity instanceof ManaweavingAltarTile altar)) {
            throw new GameTestAssertException("no Manaweaving Altar at " + ALTAR);
        }
        return altar;
    }

    private static ManaweavingPattern circle(@NotNull GameTestHelper helper) {
        ManaweavingPattern pattern = ManaweavingPatternHelper.GetManaweavingRecipe(helper.getLevel(), CIRCLE);
        if (pattern == null) {
            throw new GameTestAssertException("missing pattern " + CIRCLE);
        }
        return pattern;
    }

    /**
     * Puts the items on the altar and weaves the circle pattern.
     * @return Did the altar start crafting?
     */
    private static boolean startWeaving(@NotNull GameTestHelper helper, @NotNull ManaweavingAltarTile altar, @NotNull Player player, Item... items) {
        for (int i = 0; i < items.length; i++) {
            altar.setItem(i, new ItemStack(items[i]));
        }
        altar.pushPattern(circle(helper), player);
        return altar.isCrafting();
    }

    /**
     * Ticks the altar until the craft is done.
     * @return The output on the altar
     */
    private static ItemStack finishWeaving(@NotNull GameTestHelper helper, @NotNull ManaweavingAltarTile altar) {
        BlockPos pos = helper.absolutePos(ALTAR);
        for (int i = 0; i <= altar.getMaxCraftTicks() && altar.isCrafting(); i++) {
            ManaweavingAltarTile.Tick(helper.getLevel(), pos, altar.getBlockState(), altar);
        }
        check(!altar.isCrafting(), "the craft is done");
        return altar.getItem(0);
    }

    private static Block block(@NotNull String id) {
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
        if (block == Blocks.AIR) {
            throw new GameTestAssertException("missing block " + id);
        }
        return block;
    }

    private static Item item(@NotNull String id) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (item == Items.AIR) {
            throw new GameTestAssertException("missing item " + id);
        }
        return item;
    }

    private static Field field(@NotNull Object target, @NotNull String name) throws NoSuchFieldException {
        return field(target, target.getClass(), name);
    }

    /**
     * Fields are read by their Mojang name, which only works in the development runs.
     */
    private static Field field(@NotNull Object target, @NotNull Class<?> owner, @NotNull String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Object getField(@NotNull Object target, @NotNull String name) throws ReflectiveOperationException {
        return field(target, name).get(target);
    }

    private static void setField(@NotNull Object target, @NotNull String name, Object value) throws ReflectiveOperationException {
        field(target, name).set(target, value);
    }

    private static void check(boolean condition, @NotNull String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }
}
