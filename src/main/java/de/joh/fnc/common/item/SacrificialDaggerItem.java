package de.joh.fnc.common.item;

import de.joh.fnc.api.util.BloodMagicHelper;
import de.joh.fnc.common.util.RLoc;
import de.joh.tnl.api.item.IDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * An item that allows the player to sacrifice their own health for blood magic mana.
 * <br>Dragon Magic: The sacrifice yields twice as much blood per HP.
 * @author Joh0210
 */
public class SacrificialDaggerItem extends Item implements IDragonMagicItem {
    public SacrificialDaggerItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.sacrificial_dagger.dragonmagic";
    }

    /**
     * @param user Player who sacrifices their health with the dagger
     * @return How much blood the user regains per HP sacrificed: twice as much with Dragon Magic, otherwise 4
     */
    public float getEfficiency(@NotNull LivingEntity user) {
        return this.hasDragonMagic(user) ? 8.0F : 4.0F;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        // keeps the glint of enchantments
        return super.isFoil(stack) || (this.isEnabled() && this.hasDragonMagic());
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, Level world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.sacrificial_dagger.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        this.tooltipAddition(tooltip);
        super.appendHoverText(stack, world, tooltip, flag);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand usedHand) {
        if (!level.isClientSide) {
            float damageAmount = 2.0f;
            float efficiency = this.getEfficiency(player);

            DamageSource damageSource = new DamageSource(
                    level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(
                            ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("blood_sacrifice"))
                    ),
                    player
            );

            player.hurt(damageSource, damageAmount);
            BloodMagicHelper.regenerateMana(player, player, damageAmount * efficiency);
            
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.success(player.getItemInHand(usedHand));
    }
}
