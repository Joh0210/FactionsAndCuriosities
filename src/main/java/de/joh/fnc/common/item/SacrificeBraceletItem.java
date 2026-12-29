package de.joh.fnc.common.item;

import com.mna.api.capabilities.resource.ICastingResource;
import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import com.mna.capabilities.playerdata.magic.PlayerMagicProvider;
import de.joh.fnc.api.util.BloodMagicHelper;
import de.joh.fnc.common.faction.castingresource.BloodCastingResource;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.tnl.api.item.BaseDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * As long as the wearer has more than half of their health, the bracelet regularly sacrifices
 * {@link #SACRIFICE_AMOUNT} HP of the wearer for blood, at the same rate as the {@link SacrificialDaggerItem}.
 * The health is drained directly and never below the threshold. It is no damage, so nothing (armor, effects, damage
 * adjustments, other event handlers) can change the exchange rate, and it causes no knockback, hurt animation or
 * invulnerability frames. The Sacrificial Dagger deals locked damage instead ({@link de.joh.fnc.api.util.BloodMagicHelper#sacrificeSelf}).
 * <br>Only works for Blood Mages outside of creative mode, and only while their blood is not full.
 * <br>Interval and health threshold: {@link CommonConfig#SACRIFICE_BRACELET_INTERVAL}, {@link CommonConfig#SACRIFICE_BRACELET_HEALTH_THRESHOLD}
 * <br>Dragon Magic: The sacrifice yields twice as much blood per HP.
 * @author Joh0210
 */
public class SacrificeBraceletItem extends BaseDragonMagicItem implements IFactionSpecific, ICurioItem {
    /**
     * HP the bracelet sacrifices each time
     */
    public static final float SACRIFICE_AMOUNT = 1.0F;

    public SacrificeBraceletItem() {
        super(new Item.Properties().stacksTo(1).setNoRepair().rarity(Rarity.UNCOMMON));
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.sacrifice_bracelet.dragonmagic";
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.BLOOD_MAGE;
    }

    /**
     * @param wearer Wearer of the bracelet
     * @return Base amount of blood per HP sacrificed, before the {@link BloodMagicHelper#getBloodModifier} of the wearer:
     * {@link CommonConfig#BLOOD_PER_SACRIFICED_HP} like the {@link SacrificialDaggerItem}, twice as much with Dragon Magic
     */
    public float getEfficiency(@NotNull LivingEntity wearer) {
        float bloodPerHP = CommonConfig.BLOOD_PER_SACRIFICED_HP.get().floatValue();
        return this.hasDragonMagic(wearer) ? bloodPerHP * 2 : bloodPerHP;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player) || player.level().isClientSide
                || player.tickCount % CommonConfig.SACRIFICE_BRACELET_INTERVAL.get() != 0) {
            return;
        }

        float threshold = player.getMaxHealth() * CommonConfig.SACRIFICE_BRACELET_HEALTH_THRESHOLD.get() * 0.01f;
        if (player.isCreative() || player.isSpectator() || player.getHealth() <= threshold) {
            return;
        }

        // only Blood Mages regain blood, and a full blood bar would waste the sacrifice
        ICastingResource resource = player.getExistingData(PlayerMagicProvider.MAGIC)
                .map(magic -> magic.isMagicUnlocked() ? magic.getCastingResource() : null)
                .orElse(null);
        if (!(resource instanceof BloodCastingResource) || resource.getAmount() >= resource.getMaxAmount()) {
            return;
        }

        // The health is drained directly instead of dealing damage: damage would cause knockback, the hurt animation
        // and sound, and invulnerability frames that limit the interval and absorb part of the next real hit.
        // The drain never takes the wearer below the threshold, so it cannot kill.
        float amount = Math.min(SACRIFICE_AMOUNT, player.getHealth() - threshold);
        player.setHealth(player.getHealth() - amount);
        BloodMagicHelper.regenerateMana(player, player, amount * this.getEfficiency(player));
        this.usedByPlayer(player);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.sacrifice_bracelet.description", CommonConfig.SACRIFICE_BRACELET_HEALTH_THRESHOLD.get()).withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
