package de.joh.fnc.common.init;

import com.mna.Registries;
import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.common.ritual.CrimsonOfferingRitual;
import de.joh.fnc.common.ritual.PactRitual;
import de.joh.fnc.common.ritual.TwistedFealtyRitual;
import de.joh.fnc.common.ritual.WildEnergyRitual;
import de.joh.fnc.common.util.RLoc;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Register all rituals.
 * @author Joh0210
 */
@EventBusSubscriber(modid= FactionsAndCuriosities.MOD_ID)
public class RitualInit {

    @SubscribeEvent
    public static void registerRitualEffects(RegisterEvent event) {
        event.register(Registries.RitualEffect.key(), (helper) -> {
            helper.register(RLoc.create("ritual-twisted-fealty"), new TwistedFealtyRitual(RLoc.create("rituals/twisted_fealty")));
            helper.register(RLoc.create("ritual-pact"), new PactRitual(RLoc.create("rituals/pact")));
            helper.register(RLoc.create("ritual-crimson_offering"), new CrimsonOfferingRitual(RLoc.create("rituals/crimson_offering")));
            helper.register(RLoc.create("ritual-wild_energy"), new WildEnergyRitual(RLoc.create("rituals/wild_energy")));
        });
    }
}
