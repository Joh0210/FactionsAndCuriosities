package de.joh.fnc.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import com.mna.api.items.ITieredItem;
import com.mna.items.armor.IBrokenArmorReplaceable;
import com.mna.items.armor.ISetItem;
import de.joh.fnc.api.spelladjustment.SpellAdjustment;
import de.joh.fnc.api.util.AttributeInit;
import de.joh.fnc.common.event.MagicEventHandler;
import de.joh.fnc.common.init.FactionInit;
import de.joh.fnc.common.item.material.ArmorMaterials;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

/**
 * An Armor for the {@link FactionInit#WILD Wilde Courts Faction}
 * <br>Set Effekts (full armor must be worn):
 * <br> - +1 Wild Magic Luck
 * <br> - 50% chance that a random neutral or better {@link SpellAdjustment} will be executed when you cast a spell (todo: make adjustable via config)
 * @see MagicEventHandler
 * @author Joh0210
 */
public class MischiefArmorItem extends ArmorItem implements ISetItem, ITieredItem<MischiefArmorItem>, IFactionSpecific, IBrokenArmorReplaceable<MischiefArmorItem> {
    private static final AttributeModifier LUCK_BOOST = new AttributeModifier(RLoc.create("mischief_armor_set_bonus"), 2, AttributeModifier.Operation.ADD_VALUE);
    private int tier = -1;
    private static final ResourceLocation mischief_armor_set_bonus = RLoc.create("mischief_armor_set_bonus");

    public MischiefArmorItem(ArmorItem.Type type) {
        super(ArmorMaterials.MISCHIEF, type, new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).durability(type.getDurability(ArmorMaterials.MISCHIEF_DURABILITY)));
    }

    @Override
    public void applySetBonus(LivingEntity living, EquipmentSlot... setSlots) {
        AttributeInstance wild_magic_luck = living.getAttribute(AttributeInit.WILD_MAGIC_LUCK);
        if(wild_magic_luck != null && !wild_magic_luck.hasModifier(LUCK_BOOST.id())){
            wild_magic_luck.addTransientModifier(LUCK_BOOST);
        }
    }

    @Override
    public void removeSetBonus(LivingEntity living, EquipmentSlot... setSlots) {
        AttributeInstance wild_magic_luck = living.getAttribute(AttributeInit.WILD_MAGIC_LUCK);
        if(wild_magic_luck != null){
            wild_magic_luck.removeModifier(LUCK_BOOST);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext worldIn, @NotNull List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        ISetItem.super.addSetTooltip(tooltip);
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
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
    public ResourceLocation getSetIdentifier() {
        return mischief_armor_set_bonus;
    }

    @Override
    public IFaction getFaction() {
        return FactionInit.WILD;
    }

    @Override
    public <T extends LivingEntity> int damageItem(@NotNull ItemStack stack, int amount, T entity, @NotNull Consumer<Item> onBroken) {
        return IBrokenArmorReplaceable.super.damageItem(stack, amount, entity, onBroken);
    }
}
