package de.joh.fnc.mixins;

import com.mna.api.capabilities.IPlayerProgression;
import com.mna.api.faction.IFaction;
import com.mna.capabilities.playerdata.progression.PlayerProgression;
import de.joh.fnc.common.util.BloodPactIre;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A Blood Mage with a pact of a faction does not raise that faction's ire by casting its spells or using active pact
 * items of it, see {@link BloodPactIre}.
 * @author Joh0210
 */
@Mixin(value = PlayerProgression.class, remap = false)
public abstract class PlayerProgressionMixin {
    @Inject(method = "incrementFactionAggro", at = @At("HEAD"), cancellable = true)
    private void fnc$bloodPactSuppressIre(IFaction faction, float min, float max, CallbackInfo ci) {
        if (BloodPactIre.shouldSuppress((IPlayerProgression) (Object) this, faction)) {
            ci.cancel();
        }
    }
}
