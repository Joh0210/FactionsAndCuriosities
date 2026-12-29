package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import de.joh.fnc.api.util.ModTags;
import de.joh.fnc.common.init.FactionInit;
import de.joh.tnl.api.item.BaseDragonMagicItem;
import de.joh.tnl.api.item.IDamageAdjustmentItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Blood Mage belts that trade the damage the wearer deals for the damage the wearer takes.
 * <br>Belt of the Minotaur (increases): all incoming and outgoing damage is doubled.
 * <br>Belt of the Centaur (decreases): all incoming and outgoing damage is halved.
 * <br>Dragon Magic: the outgoing damage of the Minotaur is tripled instead, the incoming damage of the Centaur is divided by three.
 * @author Joh0210
 */
public class DamageAdjustmentBeltItem extends BaseDragonMagicItem implements IDamageAdjustmentItem, IFactionSpecific {
    private final boolean increases;

    public DamageAdjustmentBeltItem(boolean increases) {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
        this.increases = increases;
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.BLOOD_MAGE;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(translationKey() + ".description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, world, tooltip, flag);
    }

    @Override
    public boolean canAdjustDefending(LivingIncomingDamageEvent event, Player defender, ItemStack damageAdjustmentItem) {
        return !event.getSource().is(ModTags.DamageTypes.BYPASSES_DAMAGE_ADJUSTMENT);
    }

    @Override
    public float adjustDefending(LivingIncomingDamageEvent event, Player defender, ItemStack damageAdjustmentItem, float amount) {
        return increases ? amount * 2 : amount / (hasDragonMagic(defender) ? 3 : 2);
    }

    @Override
    public boolean canAdjustAttacking(LivingIncomingDamageEvent event, Player attacker, ItemStack damageAdjustmentItem) {
        return !event.getSource().is(ModTags.DamageTypes.BYPASSES_DAMAGE_ADJUSTMENT);
    }

    @Override
    public float adjustAttacking(LivingIncomingDamageEvent event, Player attacker, ItemStack damageAdjustmentItem, float amount) {
        return increases ? amount * (hasDragonMagic(attacker) ? 3 : 2) : amount / 2;
    }

    @Override
    public String dragonMagicID() {
        return translationKey() + ".dragonmagic";
    }

    /**
     * @return the translation key of the belt: {@code item.fnc.glass_cannon_belt} or {@code item.fnc.sturdy_belt}
     */
    private String translationKey() {
        return increases ? "item.fnc.glass_cannon_belt" : "item.fnc.sturdy_belt";
    }
}
