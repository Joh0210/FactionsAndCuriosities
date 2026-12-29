package de.joh.fnc.api.event;

import de.joh.fnc.api.smite.SmiteHelper;
import de.joh.fnc.common.spell.shape.PaladinSmiteShape;
import de.joh.fnc.common.util.CommonConfig;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;

/**
 * This event is fired when a Smite will is Added to a Player.
 * <br>If the event is canceled, the Smite will not come into effect.
 * <br><br>This event is fired on the {@link NeoForge#EVENT_BUS}.
 * @see SmiteHelper
 * @see PaladinSmiteShape
 * @author Joh0210
 */
public class AddSmiteEvent extends PlayerEvent implements ICancellableEvent {
    /**
     * Duration of the Smite in ticks
     */
    private int duration;

    public AddSmiteEvent(@NotNull Player source) {
        super(source);
        this.duration = CommonConfig.SMITE_DURATION.get() * 20;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void addDuration(int duration) {
        this.duration += duration;
    }
}
