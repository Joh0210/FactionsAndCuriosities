package de.joh.fnc.common.item;

import de.joh.fnc.api.util.BloodMagicHelper;
import de.joh.tnl.api.item.IDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * An item that allows the player to sacrifice their own health for blood magic mana.
 * <br>Dragon Magic: The sacrifice yields twice as much blood per HP.
 * @author Joh0210
 */
public class SacrificialDaggerItem extends Item implements IDragonMagicItem {
    /**
     * How much blood one HP sacrificed yields without Dragon Magic. Also used by the {@link SacrificeBraceletItem}.
     */
    public static final float BLOOD_PER_HP = 4.0F;

    public SacrificialDaggerItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.sacrificial_dagger.dragonmagic";
    }

    /**
     * @param user Player who sacrifices their health with the dagger
     * @return How much blood the user regains per HP sacrificed: {@link #BLOOD_PER_HP}, twice as much with Dragon Magic
     */
    public float getEfficiency(@NotNull LivingEntity user) {
        return this.hasDragonMagic(user) ? BLOOD_PER_HP * 2 : BLOOD_PER_HP;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        // keeps the glint of enchantments
        return super.isFoil(stack) || (this.isEnabled() && this.hasDragonMagic());
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.sacrificial_dagger.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        this.tooltipAddition(tooltip);
        super.appendHoverText(stack, world, tooltip, flag);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand usedHand) {
        if (!level.isClientSide) {
            // the sacrifice cannot be changed by anything, so the exchange rate always stays the same
            BloodMagicHelper.sacrificeSelf(player, 2.0f, this.getEfficiency(player));
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.success(player.getItemInHand(usedHand));
    }
}
