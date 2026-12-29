package de.joh.fnc.mixins;

import com.mna.api.capabilities.IPlayerProgression;
import com.mna.api.faction.IFaction;
import com.mna.blocks.tileentities.ManaweavingAltarTile;
import com.mna.recipes.manaweaving.ManaweavingRecipe;
import de.joh.fnc.api.util.BloodPactHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Blood Pact support of the Manaweaving Altar (see {@link BloodPactHelper}):
 * <br>- a Blood Mage with a suitable pact passes the faction check of a recipe (also when re-crafting);
 * <br>- the output of every craft loses the pact data copied from its inputs ({@code copyNBT}), and becomes a pact
 * item if it was crafted through a pact. Consumed pact items free their slot in the crafter's pacts.
 * <br>M&A's tier checks are not changed.
 * @author Joh0210
 */
@Mixin(value = ManaweavingAltarTile.class, remap = false)
public abstract class ManaweavingAltarTileMixin {
    @Shadow
    private ManaweavingRecipe __cachedRecipe;

    @Shadow
    private IFaction lastCraftFaction;

    /**
     * {@code MatchesRecipe} rejects a recipe if its faction differs from the local {@code faction} (the allied faction
     * of the player). That local is only read by this comparison, so it is replaced by the recipe's faction if the
     * player can craft it through a pact.
     */
    @ModifyVariable(method = "MatchesRecipe", at = @At("LOAD"), ordinal = 0)
    private IFaction fnc$bloodPactFaction(IFaction faction, Player player) {
        IFaction requirement = __cachedRecipe == null ? null : __cachedRecipe.getFactionRequirement();
        if (requirement != null && requirement != faction && BloodPactHelper.canPactCraft(player, requirement)) {
            return requirement;
        }
        return faction;
    }

    /**
     * Same faction check for re-crafting the last recipe (lambda in {@code checkReCraftReagents}).
     */
    @Redirect(method = "lambda$checkReCraftReagents$2",
            at = @At(value = "INVOKE", target = "Lcom/mna/api/capabilities/IPlayerProgression;getAlliedFaction()Lcom/mna/api/faction/IFaction;"))
    private IFaction fnc$bloodPactReCraftFaction(IPlayerProgression progression, Player player, MutableBoolean progressionMet, IPlayerProgression lambdaProgression) {
        IFaction faction = progression.getAlliedFaction();
        if (lastCraftFaction != null && faction != lastCraftFaction && BloodPactHelper.canPactCraft(player, lastCraftFaction)) {
            return lastCraftFaction;
        }
        return faction;
    }

    /**
     * Binds the output of a finished craft. Injected after the components of the inputs were merged into the output
     * ({@code copyNBT}) and before the output is copied for re-crafting, while the inputs are still in the altar.
     */
    @Inject(method = "Tick", at = @At(value = "INVOKE", target = "Lcom/mna/blocks/tileentities/ManaweavingAltarTile;copyCraftInputToLastCraft()V"))
    private static void fnc$bloodPactBindOutput(Level level, BlockPos pos, BlockState state, ManaweavingAltarTile tile, CallbackInfo ci) {
        ManaweavingAltarTileAccessor altar = (ManaweavingAltarTileAccessor) tile;
        Player crafter = altar.fnc$getCrafter();
        List<ItemStack> inputs = new ArrayList<>();
        for (int i = 0; i < tile.getContainerSize(); i++) {
            inputs.add(tile.getItem(i));
        }
        BloodPactHelper.releaseConsumed(crafter, inputs);

        ManaweavingRecipe recipe = altar.fnc$getCachedRecipe();
        BloodPactHelper.finishCraft(crafter, altar.fnc$getCachedRecipeOutput(), recipe == null ? null : recipe.getFactionRequirement());
    }

    /**
     * Binds the output of a re-craft: it is a copy of the last output, so it needs a fresh pact item ID.
     */
    @ModifyVariable(method = "reCraft", at = @At("STORE"), ordinal = 0)
    private ItemStack fnc$bloodPactBindReCraftOutput(ItemStack output, Player player) {
        return BloodPactHelper.finishCraft(player, output, lastCraftFaction);
    }
}
