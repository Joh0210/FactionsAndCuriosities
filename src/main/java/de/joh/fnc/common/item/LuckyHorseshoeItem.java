package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import de.joh.fnc.api.wildmagic.WildMagicHelper;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.tnl.api.item.BaseDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * Necklace with a horseshoe that turns the Wild Magic Luck of the wearer into Looting and Fortune. The wearer gains
 * {@link CommonConfig#LUCKY_HORSESHOE_BASE_BONUS} levels plus one level per
 * {@link CommonConfig#LUCKY_HORSESHOE_LUCK_PER_LEVEL} levels of Wild Magic Luck (rounded up), the luck adds at most
 * {@link CommonConfig#LUCKY_HORSESHOE_MAX_LUCK_BONUS} levels. Negative luck only leaves the base bonus.
 * <br>Curios adds the levels itself (Looting via the LootingLevelEvent, Fortune to every Fortune bonus of a loot table).
 * <br>Dragon Magic: The bonus is multiplied by {@link CommonConfig#LUCKY_HORSESHOE_DRAGON_MAGIC_FACTOR}%
 * (rounded up once, after the multiplication).
 * @author Joh0210
 */
public class LuckyHorseshoeItem extends BaseDragonMagicItem implements IFactionSpecific, ICurioItem {
    public LuckyHorseshoeItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.lucky_horseshoe.dragonmagic";
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.WILD;
    }

    /**
     * @param wearer Wearer of the horseshoe
     * @return How many levels of Looting and Fortune the horseshoe grants the wearer
     */
    public int getBonusLevel(@NotNull LivingEntity wearer) {
        return bonusLevel(WildMagicHelper.getWildMagicLuck(wearer),
                CommonConfig.LUCKY_HORSESHOE_BASE_BONUS.get(),
                CommonConfig.LUCKY_HORSESHOE_LUCK_PER_LEVEL.get(),
                CommonConfig.LUCKY_HORSESHOE_MAX_LUCK_BONUS.get(),
                this.hasDragonMagic(wearer) ? CommonConfig.LUCKY_HORSESHOE_DRAGON_MAGIC_FACTOR.get() : 100);
    }

    /**
     * ceil((base + min(luck / luckPerLevel, maxLuckBonus)) * factor / 100), computed with integers, so the rounding
     * is exact (e.g. 2.5 * 1.2 must give 3, not 4).
     * @param luck Wild Magic Luck of the wearer; negative luck counts as 0, because a negative Fortune level breaks
     *             the vanilla loot functions
     * @param factor Factor in % (100 without Dragon Magic)
     * @return How many levels of Looting and Fortune the horseshoe grants
     */
    static int bonusLevel(int luck, int base, int luckPerLevel, int maxLuckBonus, int factor) {
        // the value before the factor, as a fraction with the denominator luckPerLevel
        long numerator = (long) base * luckPerLevel + Math.min(Math.max(0, luck), (long) maxLuckBonus * luckPerLevel);
        long dividend = numerator * factor;
        long divisor = (long) luckPerLevel * 100;
        return (int) ((dividend + divisor - 1) / divisor);
    }

    @Override
    public int getLootingLevel(SlotContext slotContext, DamageSource source, LivingEntity target, int baseLooting, ItemStack stack) {
        return getBonusLevel(slotContext.entity());
    }

    @Override
    public int getFortuneLevel(SlotContext slotContext, @Nullable LootContext lootContext, ItemStack stack) {
        return getBonusLevel(slotContext.entity());
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, Level world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.lucky_horseshoe.description",
                CommonConfig.LUCKY_HORSESHOE_BASE_BONUS.get(),
                CommonConfig.LUCKY_HORSESHOE_LUCK_PER_LEVEL.get(),
                CommonConfig.LUCKY_HORSESHOE_MAX_LUCK_BONUS.get()).withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
