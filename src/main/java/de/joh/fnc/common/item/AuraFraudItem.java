package de.joh.fnc.common.item;

import com.mna.api.events.AuraEvent;
import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import de.joh.fnc.common.event.MagicEventHandler;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.init.ItemInit;
import de.joh.tnl.api.item.BaseDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;

/**
 * The wearer does not have to pay the mana costs of their auras
 * <br>Dragon Magic: The auras of the wearer gain +1 Magnitude.
 * @see MagicEventHandler
 * @author Joh0210
 */
public class AuraFraudItem extends BaseDragonMagicItem implements IFactionSpecific {
    /**
     * By how much Dragon Magic raises the magnitude of the auras of the wearer
     */
    private static final int DRAGON_MAGIC_MAGNITUDE_BONUS = 1;

    public AuraFraudItem() {
        super((new Properties()).setNoRepair().stacksTo(1));
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.PALADIN;
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.aura_fraud_ring.dragonmagic";
    }

    /**
     * @param wearer Source of the aura (wearer of the ring)
     * @return By how much the ring raises the magnitude of the auras of the wearer: only with Dragon Magic
     */
    public int getMagnitudeBonus(@NotNull LivingEntity wearer) {
        return this.hasDragonMagic(wearer) ? DRAGON_MAGIC_MAGNITUDE_BONUS : 0;
    }

    public static void eventAuraFraud(AuraEvent.Numerics event) {
        Player player = event.getSource();
//        if (player.level().isClientSide()) return;
        if (CuriosApi.getCuriosInventory(player).map(inventory -> inventory.findFirstCurio(ItemInit.AURA_FRAUD_RING.get()).isEmpty()).orElse(true)) return;
        event.setManaCost(0);
        event.setMagnitude(event.getMagnitude() + ((AuraFraudItem) ItemInit.AURA_FRAUD_RING.get()).getMagnitudeBonus(player));
    }


    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.aura_fraud_ring.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
