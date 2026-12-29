package de.joh.fnc.mixins;

import com.mna.api.capabilities.IPlayerProgression;
import com.mna.api.faction.IFaction;
import com.mna.blocks.tileentities.EldrinAltarTile;
import com.mna.recipes.eldrin.EldrinAltarRecipe;
import de.joh.fnc.api.util.BloodPactHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

/**
 * Blood Pact support of the Eldrin Altar (see {@link BloodPactHelper}):
 * <br>- a Blood Mage with a suitable pact passes the faction check of a recipe (also when re-crafting);
 * <br>- the output becomes a pact item if it was crafted through a pact. Consumed pact items free their slot in the
 * crafter's pacts.
 * <br>M&A's tier checks are not changed. The result stack of the recipe is cached by M&A and must never be changed,
 * so only a copy of it is bound.
 * @author Joh0210
 */
@Mixin(value = EldrinAltarTile.class, remap = false)
public abstract class EldrinAltarTileMixin {
    @Shadow
    private EldrinAltarRecipe __cachedRecipe;

    @Shadow
    private IFaction lastCraftFaction;

    @Shadow
    @Final
    private ArrayList<EldrinAltarTile.CollectedItem> collectedItems;

    @Shadow
    private Player getCrafter() {
        throw new AssertionError();
    }

    /**
     * {@code cacheRecipe} checks the faction of the recipe in a lambda. The faction of the player is replaced by the
     * recipe's faction if the player can craft it through a pact.
     */
    @Redirect(method = "lambda$cacheRecipe$6",
            at = @At(value = "INVOKE", target = "Lcom/mna/api/capabilities/IPlayerProgression;getAlliedFaction()Lcom/mna/api/faction/IFaction;"))
    private IFaction fnc$bloodPactFaction(IPlayerProgression progression, Player crafter, IPlayerProgression lambdaProgression) {
        IFaction faction = progression.getAlliedFaction();
        IFaction requirement = __cachedRecipe == null ? null : __cachedRecipe.getFactionRequirement();
        if (requirement != null && faction != requirement && BloodPactHelper.canPactCraft(crafter, requirement)) {
            return requirement;
        }
        return faction;
    }

    /**
     * Same faction check for re-crafting the last recipe (lambda in {@code checkReCraftReagents}).
     */
    @Redirect(method = "lambda$checkReCraftReagents$11",
            at = @At(value = "INVOKE", target = "Lcom/mna/api/capabilities/IPlayerProgression;getAlliedFaction()Lcom/mna/api/faction/IFaction;"))
    private IFaction fnc$bloodPactReCraftFaction(IPlayerProgression progression, Player player, MutableBoolean progressionMet, IPlayerProgression lambdaProgression) {
        IFaction faction = progression.getAlliedFaction();
        if (lastCraftFaction != null && faction != lastCraftFaction && BloodPactHelper.canPactCraft(player, lastCraftFaction)) {
            return lastCraftFaction;
        }
        return faction;
    }

    /**
     * Binds the output of a finished craft. The stack passed to the item entity is the cached result of the recipe,
     * so a copy is bound instead.
     */
    @ModifyArg(method = "tickLogic_complete",
            at = @At(value = "INVOKE", target = "Lcom/mna/entities/utility/PresentItem;<init>(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"),
            index = 4)
    private ItemStack fnc$bloodPactBindOutput(ItemStack result) {
        Player crafter = getCrafter();
        List<ItemStack> inputs = new ArrayList<>();
        for (EldrinAltarTile.CollectedItem item : collectedItems) {
            inputs.add(item.stack);
        }
        BloodPactHelper.releaseConsumed(crafter, inputs);
        return BloodPactHelper.finishCraft(crafter, result.copy(), __cachedRecipe == null ? null : __cachedRecipe.getFactionRequirement());
    }

    /**
     * Binds the output of a re-craft: it is a copy of the last output, so it needs a fresh pact item ID.
     */
    @ModifyVariable(method = "reCraft", at = @At("STORE"), ordinal = 0)
    private ItemStack fnc$bloodPactBindReCraftOutput(ItemStack output, Player player) {
        return BloodPactHelper.finishCraft(player, output, lastCraftFaction);
    }
}
