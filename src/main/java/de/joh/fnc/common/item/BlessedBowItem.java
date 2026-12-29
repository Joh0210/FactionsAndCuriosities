package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import com.mna.api.items.ITieredItem;
import de.joh.fnc.api.smite.SmiteHelper;
import de.joh.fnc.api.spell.component.SmiteComponent;
import de.joh.fnc.common.event.DamageEventHandler;
import de.joh.fnc.common.init.FactionInit;
import de.joh.tnl.api.item.IDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

/**
 * Bow that allows {@link FactionInit#PALADIN Paladins} to use {@link SmiteComponent Smites} with Ranged Attacks
 * <br>Dragon Magic: The Smites of the arrows act as if the Holy Smite enchantment was applied (the damage counts as magical and pierces armor).
 * @see DamageEventHandler
 * @see SmiteHelper
 * @author Joh0210
 */
public class BlessedBowItem extends BowItem implements IFactionSpecific, ITieredItem<BlessedBowItem>, IDragonMagicItem {
    private int tier = -1;

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.blessed_bow.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        this.tooltipAddition(tooltip);
        super.appendHoverText(stack, world, tooltip, flag);
    }

    public BlessedBowItem() {
        super(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(100));
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.blessed_bow.dragonmagic";
    }

    /**
     * @param shooter Player who shot the Smite arrow
     * @return Whether the Smite of the arrow acts like a Holy Smite (magical damage that pierces armor): only with Dragon Magic
     * @see DamageEventHandler
     */
    public boolean isHolySmite(@NotNull LivingEntity shooter) {
        return this.hasDragonMagic(shooter);
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        // keeps the glint of enchantments
        return super.isFoil(stack) || (this.isEnabled() && this.hasDragonMagic());
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.PALADIN;
    }

    /**
     * Item does not break
     */
    @Override
    public <T extends LivingEntity> int damageItem(@NotNull ItemStack stack, int amount, T entity, @NotNull Consumer<Item> onBroken) {
        return super.damageItem(stack, 0, entity, onBroken);
    }

    @Override
    public void setCachedTier(int tier) {
        this.tier = tier;
    }

    @Override
    public int getCachedTier() {
        return this.tier;
    }

    @Override
    public void releaseUsing(@NotNull ItemStack pStack, @NotNull Level pLevel, @NotNull LivingEntity pEntityLiving, int pTimeLeft) {
        if (pEntityLiving instanceof Player player) {
            // M&A
            this.usedByPlayer(player);
        }
        super.releaseUsing(pStack, pLevel, pEntityLiving, pTimeLeft);
    }

    /**
     * Marks the arrows of the bow, so they can apply the Smites of the shooter.
     * @see DamageEventHandler
     */
    @Override
    public @NotNull AbstractArrow customArrow(@NotNull AbstractArrow arrow, @NotNull ItemStack projectileStack, @NotNull ItemStack weaponStack) {
        arrow.getPersistentData().putBoolean("fnc_smite_arrow", true);
        return super.customArrow(arrow, projectileStack, weaponStack);
    }
}
