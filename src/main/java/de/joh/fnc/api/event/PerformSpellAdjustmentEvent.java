package de.joh.fnc.api.event;

import com.mna.api.events.SpellCastEvent;
import com.mna.api.spells.SpellPartTags;
import de.joh.fnc.api.spelladjustment.SpellAdjustment;
import de.joh.fnc.api.util.Quality;
import de.joh.fnc.api.spelladjustment.SpellAdjustmentHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;

/**
 * This event is fired when a Spell Adjustment will occur.
 * <br>If the event is canceled, the Spell Adjustment will not come into effect.
 * <br><br>This event is fired on the {@link NeoForge#EVENT_BUS}.
 * @see SpellAdjustmentHelper
 * @author Joh0210
 */
public class PerformSpellAdjustmentEvent extends PlayerEvent implements ICancellableEvent {
    public final SpellAdjustment spellAdjustment;

    public final SpellCastEvent spellCastEvent;

    public final SpellPartTags componentTag;

    public PerformSpellAdjustmentEvent(@NotNull SpellAdjustment spellAdjustment, @NotNull SpellCastEvent spellCastEvent, @NotNull Player caster, @NotNull SpellPartTags componentTag) {
        super(caster);
        this.spellAdjustment = spellAdjustment;
        this.spellCastEvent = spellCastEvent;
        this.componentTag = componentTag;
    }

    public Player getSource() {
        return super.getEntity();
    }

    public Quality getQuality(){
        return spellAdjustment.getQuality(componentTag);
    }
}
