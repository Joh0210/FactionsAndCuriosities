package de.joh.fnc.common.util;

import com.mna.api.capabilities.IPlayerProgression;
import com.mna.api.faction.IFaction;
import com.mna.capabilities.playerdata.progression.PlayerProgressionProvider;
import de.joh.fnc.api.util.BloodPactHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.stream.Stream;

/**
 * Decides whether an increase of faction ire (M&A: {@code IPlayerProgression.incrementFactionAggro}) is suppressed by a
 * Blood Pact, see {@link BloodPactHelper#suppressesIre}. Called by {@code PlayerProgressionMixin}.
 * <br>M&A raises ire from many places, most of them through the default method {@code IFactionSpecific.usedByPlayer},
 * which Mixin cannot inject into (no injectors in interface mixins). So the source is read from the call stack:
 * <br>- called by {@code SpellCaster} or a bound spell item ({@code com.mna.items.sorcery.bound}): casting a spell;
 * <br>- called through {@code IFactionSpecific.usedByPlayer} by anything else: using an item;
 * <br>- anything else (killing faction mobs, armor seals, raids): never suppressed.
 * <br>The progression capability has no reference to its player, so the player is looked up among the online players.
 * @author Joh0210
 */
public class BloodPactIre {
    private static final String PLAYER_PROGRESSION = "com.mna.capabilities.playerdata.progression.PlayerProgression";
    private static final String FACTION_SPECIFIC = "com.mna.api.items.IFactionSpecific";
    private static final String SPELL_CASTER = "com.mna.spells.SpellCaster";
    private static final String SPELL_RECIPE = "com.mna.spells.crafting.SpellRecipe";
    private static final String BOUND_ITEMS = "com.mna.items.sorcery.bound.";
    private static final String LAZY_OPTIONAL = "net.neoforged.neoforge.common.util.LazyOptional";

    /**
     * Number of stack frames that are inspected
     */
    private static final int MAX_FRAMES = 24;

    /**
     * Source of an ire increase
     */
    public enum Source {
        SPELL, ITEM, OTHER
    }

    /**
     * @param progression The progression whose ire would rise
     * @param faction Faction whose ire would rise
     * @return Should the increase be suppressed?
     */
    public static boolean shouldSuppress(@NotNull IPlayerProgression progression, @Nullable IFaction faction) {
        if (faction == null) {
            return false;
        }
        Source source = findSource();
        if (source == Source.OTHER) {
            return false;
        }
        ServerPlayer player = findPlayer(progression);
        return player != null && BloodPactHelper.suppressesIre(player, faction, source == Source.SPELL);
    }

    /**
     * @return The online player who owns the progression, null if there is none (e.g. on the client)
     */
    @Nullable
    private static ServerPlayer findPlayer(@NotNull IPlayerProgression progression) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getExistingData(PlayerProgressionProvider.PROGRESSION).orElse(null) == progression) {
                return player;
            }
        }
        return null;
    }

    /**
     * Reads the caller of {@code incrementFactionAggro} from the call stack.
     */
    @NotNull
    public static Source findSource() {
        return StackWalker.getInstance().walk(BloodPactIre::classify);
    }

    /**
     * @param frames Stack frames, the innermost first
     */
    @NotNull
    private static Source classify(@NotNull Stream<StackWalker.StackFrame> frames) {
        Iterator<String> classes = frames.limit(MAX_FRAMES).map(StackWalker.StackFrame::getClassName).iterator();

        // skip everything up to the progression (this class and the mixin handler merged into the progression)
        boolean reachedProgression = false;
        while (classes.hasNext() && !reachedProgression) {
            reachedProgression = PLAYER_PROGRESSION.equals(classes.next());
        }

        boolean viaFactionSpecific = false;
        while (classes.hasNext()) {
            String name = classes.next();
            if (name.equals(PLAYER_PROGRESSION) || name.startsWith(LAZY_OPTIONAL) || name.startsWith("java.") || name.equals(SPELL_RECIPE)) {
                continue;
            }
            if (name.equals(FACTION_SPECIFIC)) {
                viaFactionSpecific = true;
                continue;
            }
            if (name.equals(SPELL_CASTER) || name.startsWith(BOUND_ITEMS)) {
                return Source.SPELL;
            }
            // the first other caller decides
            return viaFactionSpecific ? Source.ITEM : Source.OTHER;
        }
        return viaFactionSpecific ? Source.ITEM : Source.OTHER;
    }
}
