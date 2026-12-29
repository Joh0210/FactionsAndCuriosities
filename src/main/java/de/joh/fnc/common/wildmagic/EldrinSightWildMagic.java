package de.joh.fnc.common.wildmagic;

import com.mna.api.spells.targeting.SpellTarget;
import com.mna.effects.EffectInit;
import de.joh.fnc.api.wildmagic.WildMagicPotionEffect;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Gives the Target EldrinSight
 * @author Joh0210
 */
public class EldrinSightWildMagic extends WildMagicPotionEffect {
    /**
     * @param registryName  ID under which the upgrade can be recognized
     * @param frequency     How often does the entry appear in the random-selection-list?
     */
    public EldrinSightWildMagic(@NotNull ResourceLocation registryName, int frequency) {
        super(registryName, frequency, true, 12000, 1);
    }

    @Override
    public boolean canBePerformed(@NotNull LivingEntity source, @Nullable SpellTarget target) {
        if(targetsCaster){
            if(!(source instanceof Player)){
                return false;
            }
        }
        return super.canBePerformed(source, target);
    }

    @Override
    public @NotNull Holder<MobEffect> getMobEffect() {
        return EffectInit.ELDRIN_SIGHT;
    }
}
