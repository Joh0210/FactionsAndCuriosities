package de.joh.fnc.mixins;

import com.mna.api.capabilities.IPlayerProgression;
import com.mna.blocks.tileentities.wizard_lab.InscriptionTableTile;
import com.mna.spells.crafting.SpellRecipe;
import de.joh.fnc.api.util.BloodPactHelper;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Lets a Blood Mage with a suitable pact start crafting a spell with parts of one other faction at the Inscription
 * Table. M&A checks the faction of a spell only here, and only on the client (to enable the craft button), so this is
 * a client mixin and reads the local player. The crafted spell is bound by
 * {@link de.joh.fnc.common.event.BloodPactEventHandler#onSpellCrafted}.
 * @author Joh0210
 */
@Mixin(value = InscriptionTableTile.class, remap = false)
public abstract class InscriptionTableTileMixin {
    @Redirect(method = "canBeginCrafting",
            at = @At(value = "INVOKE", target = "Lcom/mna/spells/crafting/SpellRecipe;canFactionCraft(Lcom/mna/api/capabilities/IPlayerProgression;)Z"))
    private boolean fnc$bloodPactCanFactionCraft(SpellRecipe recipe, IPlayerProgression progression) {
        return recipe.canFactionCraft(progression) || BloodPactHelper.canPactCraftSpell(Minecraft.getInstance().player, recipe);
    }
}
