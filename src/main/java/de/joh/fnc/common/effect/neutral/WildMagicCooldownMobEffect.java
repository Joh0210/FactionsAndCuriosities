package de.joh.fnc.common.effect.neutral;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * With this effect, an Entity cannot be the cause of Wild Magic
 * @author Joh0210
 */
public class WildMagicCooldownMobEffect extends MobEffect {
    public WildMagicCooldownMobEffect() {
        //todo: adjust color
        super(MobEffectCategory.NEUTRAL, 0);
    }

    @Override
    public void fillEffectCures(@NotNull Set<EffectCure> cures, @NotNull MobEffectInstance effectInstance) {
    }
}
