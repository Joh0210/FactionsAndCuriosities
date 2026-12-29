package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import de.joh.fnc.common.event.CommonEventHandler;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.item.material.ToolMaterials;
import de.joh.tnl.api.item.IDragonMagicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

/**
 * A pickaxe, that drops a random ore, when it mines one
 * <br>Dragon Magic: Drops a second random ore.
 * @see CommonEventHandler
 * @author Joh0210
 */
public class WildPickaxeItem extends PickaxeItem implements IFactionSpecific, IDragonMagicItem {
    public WildPickaxeItem() {
        super(ToolMaterials.WILD, new Item.Properties().attributes(createAttributes(ToolMaterials.WILD, 1, -2.9F)));
    }

    @Override
    public String dragonMagicID() {
        return "item.fnc.wild_pickaxe.dragonmagic";
    }

    /**
     * @param user Player who mines an ore with the pickaxe
     * @return How many random ores drop when the user mines an ore: two with Dragon Magic, otherwise one
     * @see CommonEventHandler#onBreak
     */
    public int getOreDropCount(@NotNull LivingEntity user) {
        return this.hasDragonMagic(user) ? 2 : 1;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        // keeps the glint of enchantments
        return super.isFoil(stack) || (this.isEnabled() && this.hasDragonMagic());
    }

    /**
     * Item does not break
     */
    @Override
    public <T extends LivingEntity> int damageItem(@NotNull ItemStack stack, int amount, T entity, @NotNull Consumer<Item> onBroken) {
        return super.damageItem(stack, 0, entity, onBroken);
    }

    @Override
    public boolean isRepairable(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.WILD;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext world, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fnc.wild_pickaxe.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        this.tooltipAddition(tooltip);
        super.appendHoverText(stack, world, tooltip, flag);
    }
}
