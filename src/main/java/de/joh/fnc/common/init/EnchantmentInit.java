package de.joh.fnc.common.init;

import de.joh.fnc.common.util.RLoc;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * Keys of all mod enchantments. The enchantments themselves are defined in {@code data/fnc/enchantment}.
 * @author Joh0210
 */
public class EnchantmentInit {
    /**
     * The Smites of the sword count as magical damage that pierces armor.
     */
    public static final ResourceKey<Enchantment> HOLY_SMITE = ResourceKey.create(Registries.ENCHANTMENT, RLoc.create("holy_smite"));

    /**
     * @return The enchantment Holy Smite of the level. Enchantments are loaded from the data packs, so they differ per world.
     */
    public static @NotNull Holder<Enchantment> getHolySmite(@NotNull Level level) {
        return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(HOLY_SMITE);
    }
}
