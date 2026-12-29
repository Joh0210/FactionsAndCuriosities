package de.joh.fnc.common.effect.beneficial;

import de.joh.fnc.common.capability.GamblerBlowCapabilityProvider;
import de.joh.fnc.common.init.EffectInit;
import de.joh.fnc.common.spell.component.HeartburnComponent;
import de.joh.fnc.common.util.CommonConfig;
import de.joh.fnc.common.util.RLoc;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Kindled Heart: applied by {@link HeartburnComponent}. Once per second, the entity is healed by a share of its maximum health,
 * until the heal pool stored in the capability (1.0 = 100% of the maximum health) is used up when the effect ends.
 * <br>The pool is spread over the remaining duration: if the duration is extended, the same amount is healed more slowly.
 * <br>When the effect ends, Heartburn cannot be applied to the entity again for {@link CommonConfig#HEARTBURN_COOLDOWN} seconds.
 * If it is removed early from an entity other than the caster, the caster gets the advancement {@link #ADVANCEMENT}.
 * @author Joh0210
 */
public class KindledHeartMobEffect extends MobEffect {
    public static final ResourceLocation ADVANCEMENT = RLoc.create("extinguished_early");
    private static final String ADVANCEMENT_CRITERION = "extinguished_early";
    private static final int HEAL_INTERVAL = 20;

    public KindledHeartMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xC8321E);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        // the last heal happens on the last tick of the effect (duration 1)
        return duration % HEAL_INTERVAL == 1;
    }

    @Override
    public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) {
            return;
        }

        MobEffectInstance instance = entity.getEffect(this);
        if (instance == null) {
            return;
        }

        int remainingHeals = Math.max(1, (instance.getDuration() + HEAL_INTERVAL - 1) / HEAL_INTERVAL);
        entity.getCapability(GamblerBlowCapabilityProvider.GAMBLER_BLOW).ifPresent(cap -> {
            float pool = cap.getHeartburnHealPool();
            if (pool <= 0) {
                return;
            }

            float share = pool / remainingHeals;
            cap.setHeartburnHealPool(pool - share);
            entity.heal(entity.getMaxHealth() * share);
        });
    }

    /**
     * The effect was removed before it ended, e.g. by Purge, Dispelling Smite or milk.
     */
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEffect() != EffectInit.KINDLED_HEART.get() || event.getEffectInstance() == null) {
            return;
        }

        LivingEntity entity = event.getEntity();
        entity.getCapability(GamblerBlowCapabilityProvider.GAMBLER_BLOW).ifPresent(cap -> {
            UUID caster = cap.getHeartburnCaster();
            if (caster != null && entity.level() instanceof ServerLevel level) {
                ServerPlayer player = level.getServer().getPlayerList().getPlayer(caster);
                Advancement advancement = level.getServer().getAdvancements().getAdvancement(ADVANCEMENT);
                if (player != null && advancement != null) {
                    player.getAdvancements().award(advancement, ADVANCEMENT_CRITERION);
                }
            }
        });
        end(entity);
    }

    public static void onEffectExpired(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() == EffectInit.KINDLED_HEART.get()) {
            end(event.getEntity());
        }
    }

    private static void end(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }

        entity.getCapability(GamblerBlowCapabilityProvider.GAMBLER_BLOW).ifPresent(cap -> {
            cap.setHeartburnHealPool(0);
            cap.setHeartburnCaster(null);
            cap.setHeartburnCooldownEnd(entity.level().getGameTime() + CommonConfig.HEARTBURN_COOLDOWN.get() * 20L);
        });
    }
}
