package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.items.artifice.curio.IPreEnchantedItem;
import de.joh.fnc.api.util.Quality;
import de.joh.fnc.common.event.DamageEventHandler;
import de.joh.fnc.common.init.FactionInit;
import de.joh.tnl.api.item.ChargeableDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * If the wearer of the bracelet hits someone with an unarmed punch, it will cause a Wild Magic Effect on the Target.
 * The Target can not gain any good or very_good effects of it
 * <br>Dragon Magic: The Target can only suffer BAD or VERY_BAD effects, neutral effects are excluded as well.
 * @see DamageEventHandler
 * @author Joh0210
 */
public class BlackCatBraceletItem extends ChargeableDragonMagicItem implements IPreEnchantedItem<BlackCatBraceletItem> {
    public BlackCatBraceletItem() {
        super((new Item.Properties()).setNoRepair().rarity(Rarity.UNCOMMON), 1000.0F);
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.black_cat_bracelet.dragonmagic";
    }

    /**
     * @param wearer Wearer of the bracelet
     * @return The best Quality (for the Target) a Wild Magic triggered by the bracelet may have: NEUTRAL, BAD with Dragon Magic.
     */
    public @NotNull Quality getMaxQuality(@NotNull LivingEntity wearer) {
        return this.hasDragonMagic(wearer) ? Quality.BAD : Quality.NEUTRAL;
    }

    @Override
    protected boolean tickEffect(ItemStack stack, Player player, Level world, int slot, float mana, boolean selected) {
        return false;
    }

    @Override
    protected boolean tickCurio() {
        return false;
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.WILD;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.black_cat_bracelet.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
