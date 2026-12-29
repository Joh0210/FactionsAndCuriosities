package de.joh.fnc.api.util;

import de.joh.fnc.common.event.CommonEventHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

/**
 * A {@link MobEffect} that is notified when it ends, no matter if it expired or was removed.
 * @see CommonEventHandler
 * @author Joh0210
 */
public interface EffectEndListener {
    /**
     * Called on the server right before the effect is taken from the entity. The effects of the entity must not be
     * changed here, because the entity may be iterating over them: use {@link #runAfterEffects} for that.
     * @param entity Entity that had the effect
     * @param amplifier Amplifier of the effect
     */
    void onEffectEnd(@NotNull LivingEntity entity, int amplifier);

    /**
     * Runs the action as soon as the server is done with its current task, so it may change the effects of the entity.
     */
    static void runAfterEffects(@NotNull LivingEntity entity, @NotNull Runnable action) {
        MinecraftServer server = entity.getServer();
        if (server != null) {
            server.tell(new TickTask(server.getTickCount(), action));
        }
    }
}
