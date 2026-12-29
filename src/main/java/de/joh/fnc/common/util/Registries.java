package de.joh.fnc.common.util;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.spelladjustment.SpellAdjustment;
import de.joh.fnc.api.wildmagic.WildMagic;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

/**
 * Initialization of the registers of this mod
 * @author Joh0210
 */
@EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID)
public class Registries {
    /**
     * Register for all Wild Magic Effects
     */
    public static final Registry<WildMagic> WILD_MAGIC = create("wildmagic");

    /**
     * Register for all Random Spell Adjustments
     */
    public static final Registry<SpellAdjustment> SPELL_ADJUSTMENTS = create("spelladjustment");

    private static <T> Registry<T> create(String name) {
        return new RegistryBuilder<>(ResourceKey.<T>createRegistryKey(RLoc.create(name))).create();
    }

    @SubscribeEvent
    public static void RegisterRegistries(NewRegistryEvent event) {
        event.register(SPELL_ADJUSTMENTS);
        event.register(WILD_MAGIC);
    }
}
