package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import de.joh.fnc.api.util.BloodPactHelper;
import de.joh.fnc.api.util.BloodPactRules;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.tnl.api.item.BaseDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/**
 * While a Blood Mage wears the Blood Pact, they can craft items and spells of other factions, as long as M&A's tier
 * checks allow it. Everything crafted this way is bound to the pact and only works while the pact is worn
 * (see {@link BloodPactHelper}). One pact holds up to {@link CommonConfig#BLOOD_PACT_CAPACITY} items of one faction.
 * <br>The price: every worn pact multiplies the maximum health of the wearer by
 * {@link CommonConfig#BLOOD_PACT_HEALTH_FACTOR_PER_PACT}, and every item bound to it by
 * {@link CommonConfig#BLOOD_PACT_HEALTH_FACTOR_PER_ITEM}. Several pacts can be worn at the same time.
 * <br>Holding right click with the pact in the main hand and a pact item in the off hand binds or unbinds the item.
 * Only Blood Mages can craft through a pact and bind or unbind items.
 * <br>Like every other faction item, the pact can be traded: the bound items work for every player who wears it. For
 * players of other factions, a worn pact raises the ire of the Blood Mages every
 * {@link CommonConfig#BLOOD_PACT_IRE_INTERVAL} ticks, and it does not keep the faction of the pact from raising its ire.
 * <br>Dragon Magic: the per-pact factor is not applied, only the per-item factor.
 * @author Joh0210
 */
public class BloodPactItem extends BaseDragonMagicItem implements IFactionSpecific, ICurioItem {
    private static final String HEALTH_MODIFIER_NAME = "Blood Pact";

    public BloodPactItem() {
        super(new Item.Properties().stacksTo(1).setNoRepair().rarity(Rarity.RARE));
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.blood_pact.dragonmagic";
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.BLOOD_MAGE;
    }

    /**
     * @param pact The pact
     * @param dragonMagic Does the pact have Dragon Magic?
     * @return Factor on the maximum health of the wearer caused by this pact
     */
    public static double getHealthFactor(@NotNull ItemStack pact, boolean dragonMagic) {
        return BloodPactRules.healthFactor(BloodPactHelper.getPactItems(pact).size(),
                CommonConfig.BLOOD_PACT_HEALTH_FACTOR_PER_PACT.get(), CommonConfig.BLOOD_PACT_HEALTH_FACTOR_PER_ITEM.get(), dragonMagic);
    }

    /**
     * Every slot gets its own modifier, so the factors of several worn pacts multiply.
     */
    private static UUID healthModifierId(@NotNull SlotContext slotContext) {
        return UUID.nameUUIDFromBytes(("fnc:blood_pact/" + slotContext.identifier() + "/" + slotContext.index()).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * The modifier is maintained here instead of in {@link #getAttributeModifiers}, because it depends on the NBT of
     * the pact and on Dragon Magic, which can both change while the pact is worn.
     */
    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity wearer = slotContext.entity();
        if (wearer.level().isClientSide()) {
            return;
        }

        // like every other faction item, a worn pact raises the ire of the Blood Mages against players of other
        // factions (usedByPlayer skips Blood Mages, allied factions and players without a faction)
        int ireInterval = CommonConfig.BLOOD_PACT_IRE_INTERVAL.get();
        if (ireInterval > 0 && wearer instanceof Player player && wearer.tickCount % ireInterval == 0) {
            this.usedByPlayer(player);
        }

        AttributeInstance maxHealth = wearer.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }

        UUID id = healthModifierId(slotContext);
        double amount = getHealthFactor(stack, this.hasDragonMagic(wearer)) - 1.0;
        AttributeModifier existing = maxHealth.getModifier(id);
        if (existing == null || Math.abs(existing.getAmount() - amount) > 1.0E-6) {
            if (existing != null) {
                maxHealth.removeModifier(id);
            }
            maxHealth.addTransientModifier(new AttributeModifier(id, HEALTH_MODIFIER_NAME, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        if (wearer.getHealth() > wearer.getMaxHealth()) {
            wearer.setHealth(wearer.getMaxHealth());
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        AttributeInstance maxHealth = slotContext.entity().getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(healthModifierId(slotContext));
        }
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && BloodPactHelper.isPactItem(player.getOffhandItem())) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return CommonConfig.BLOOD_PACT_BIND_DURATION.get();
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof Player player) {
            player.displayClientMessage(interact(player, stack, player.getOffhandItem()), true);
        }
        return stack;
    }

    /**
     * Binds or unbinds the item in the off hand.
     * @return Message for the player
     */
    public static Component interact(@NotNull Player player, @NotNull ItemStack pact, @NotNull ItemStack item) {
        if (!BloodPactHelper.isBloodMage(player)) {
            return Component.translatable("fnc.blood_pact.not_blood_mage").withStyle(ChatFormatting.DARK_RED);
        }

        BloodPactRules.Interaction result = BloodPactHelper.interact(pact, item);
        Component itemName = item.getHoverName();
        return switch (result) {
            case UNBIND -> Component.translatable("fnc.blood_pact.unbound", itemName).withStyle(ChatFormatting.GRAY);
            case BIND -> Component.translatable("fnc.blood_pact.bound", itemName).withStyle(ChatFormatting.DARK_RED);
            case REMOVE_STALE -> Component.translatable("fnc.blood_pact.stale_removed", itemName).withStyle(ChatFormatting.GRAY);
            case NOT_A_PACT_ITEM -> Component.translatable("fnc.blood_pact.not_a_pact_item").withStyle(ChatFormatting.RED);
            case PACT_FULL -> Component.translatable("fnc.blood_pact.full").withStyle(ChatFormatting.RED);
            case WRONG_FACTION -> Component.translatable("fnc.blood_pact.wrong_faction").withStyle(ChatFormatting.RED);
        };
    }

    /**
     * @return Display name of a faction: the translation key {@code faction.<namespace>.<path>}, or the path if there is none
     */
    public static Component factionName(@Nullable String factionId) {
        ResourceLocation id = factionId == null ? null : ResourceLocation.tryParse(factionId);
        if (id == null) {
            return Component.translatable("faction.fnc.none");
        }
        return Component.translatableWithFallback("faction." + id.getNamespace() + "." + id.getPath(), id.getPath());
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, Level world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.blood_pact.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.fnc.blood_pact.usage").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.fnc.blood_pact.faction", factionName(BloodPactHelper.getPactFaction(stack))).withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("item.fnc.blood_pact.items", BloodPactHelper.getPactItems(stack).size(), BloodPactHelper.capacity()).withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("item.fnc.blood_pact.health", Math.round(getHealthFactor(stack, false) * 100)).withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
