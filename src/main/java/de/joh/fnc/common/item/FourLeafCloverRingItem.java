package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.items.artifice.curio.IPreEnchantedItem;
import de.joh.fnc.api.util.Quality;
import de.joh.fnc.common.event.MagicEventHandler;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.util.CommonConfig;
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
 * Protects the Target from VERY_BAD Wild Magic/Spell Adjustment Effects
 * <br>Dragon Magic: Also protects from BAD Effects, with a chance of {@link CommonConfig#FOUR_LEAF_CLOVER_RING_DRAGON_MAGIC_BAD_PROTECTION_CHANCE}%.
 * @see MagicEventHandler
 * @author Joh0210
 */
public class FourLeafCloverRingItem extends ChargeableDragonMagicItem implements IPreEnchantedItem<FourLeafCloverRingItem> {
    /**
     * Mana the ring consumes for every Effect it blocks
     */
    private static final float PROTECTION_MANA_COST = 20.0F;

    public FourLeafCloverRingItem() {
        super((new Item.Properties()).setNoRepair().rarity(Rarity.UNCOMMON), 1000.0F);
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.four_leaf_clover_ring.dragonmagic";
    }

    /**
     * Decides whether the ring blocks a Wild Magic/Spell Adjustment of the given quality, and consumes the mana for it.
     * <br>VERY_BAD Effects are always blocked. With Dragon Magic, BAD Effects are blocked with a chance of
     * {@link CommonConfig#FOUR_LEAF_CLOVER_RING_DRAGON_MAGIC_BAD_PROTECTION_CHANCE}%.
     * Mana is only consumed if the Effect is actually blocked.
     * @param wearer  Wearer of the ring/Source of the Wild Magic or Spell Adjustment
     * @param quality Quality of the Effect that is about to be performed
     * @return true if the ring is worn, has enough mana and blocks the Effect
     */
    public boolean tryProtect(@NotNull LivingEntity wearer, @NotNull Quality quality) {
        if (quality == Quality.BAD) {
            if (!this.hasDragonMagic(wearer) || wearer.getRandom().nextInt(100) >= CommonConfig.FOUR_LEAF_CLOVER_RING_DRAGON_MAGIC_BAD_PROTECTION_CHANCE.get()) {
                return false;
            }
        } else if (quality != Quality.VERY_BAD) {
            return false;
        }

        return this.isEquippedAndHasMana(wearer, PROTECTION_MANA_COST, true);
    }

    protected boolean tickEffect(ItemStack stack, Player player, Level world, int slot, float mana, boolean selected) {
        return false;
    }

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
        tooltip.add(Component.translatable("item.fnc.four_leaf_clover_ring.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
