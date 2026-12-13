package de.joh.fnc.common.effect.smite;

import de.joh.fnc.api.smite.SmiteMobEffect;
import de.joh.fnc.api.util.FinalRestHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Applies Final Rest to the target shortly after the hit, so the damage of the hit and of other Smites counts.
 * @see FinalRestHelper
 * @author Joh0210
 */
public class FinalRestSmite extends SmiteMobEffect {
    public FinalRestSmite() {
        super(0xa8c8d8);
    }

    @Override
    public void performSmite(Player source, LivingEntity target, int range, int magnitude, int duration, int precision) {
        FinalRestHelper.schedule(target, source, magnitude);
    }
}
