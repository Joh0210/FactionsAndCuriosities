package de.joh.fnc.mixins;

import com.mna.blocks.tileentities.ManaweavingAltarTile;
import com.mna.recipes.manaweaving.ManaweavingRecipe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Access to private members of the Manaweaving Altar, for the static {@code Tick} injection of
 * {@link ManaweavingAltarTileMixin} and for the GameTests.
 * @author Joh0210
 */
@Mixin(value = ManaweavingAltarTile.class, remap = false)
public interface ManaweavingAltarTileAccessor {
    @Accessor("__cachedRecipe")
    ManaweavingRecipe fnc$getCachedRecipe();

    @Accessor("__cachedRecipeOutput")
    ItemStack fnc$getCachedRecipeOutput();

    @Invoker("getCrafter")
    Player fnc$getCrafter();

    @Invoker("MatchesRecipe")
    boolean fnc$matchesRecipe(Player player);
}
