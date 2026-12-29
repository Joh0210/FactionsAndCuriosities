package de.joh.fnc.common.item.material;

import com.mna.items.ItemInit;
import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Material of the Faction Specific Armors. The durability is not part of the material, the items set it themselves with
 * the {@code ..._DURABILITY} multiplier of their material ({@link ArmorItem.Type#getDurability(int)}).
 * @author Joh0210
 */
public class ArmorMaterials {
    public static final int MISCHIEF_DURABILITY = 33;
    public static final int DIVINE_DURABILITY = 37;

    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, FactionsAndCuriosities.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MISCHIEF =
            register("armor_of_mischief", defense(2, 5, 6, 2), 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.1F, () -> Ingredient.of(ItemInit.RUNIC_SILK.get()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DIVINE =
            register("divine_armor", defense(3, 6, 8, 3), 22, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0F, 0.3F, () -> Ingredient.of(Items.NETHERITE_INGOT));

    private static Map<ArmorItem.Type, Integer> defense(int boots, int leggings, int chestplate, int helmet) {
        return Map.of(
                ArmorItem.Type.BOOTS, boots,
                ArmorItem.Type.LEGGINGS, leggings,
                ArmorItem.Type.CHESTPLATE, chestplate,
                ArmorItem.Type.HELMET, helmet);
    }

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name, Map<ArmorItem.Type, Integer> defense, int enchantmentValue,
                                                                         Holder<SoundEvent> equipSound, float toughness, float knockbackResistance,
                                                                         Supplier<Ingredient> repairIngredient) {
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(defense, enchantmentValue, equipSound, repairIngredient,
                List.of(new ArmorMaterial.Layer(RLoc.create(name))), toughness, knockbackResistance));
    }

    public static void register(IEventBus eventBus) {
        ARMOR_MATERIALS.register(eventBus);
    }
}
