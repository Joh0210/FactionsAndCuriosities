package de.joh.fnc.common.init;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.util.BloodPactData;
import de.joh.fnc.api.util.BloodPactHelper;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * A listing of all data components, which store the individual data of an item stack.
 * @see BloodPactHelper
 * @author Joh0210
 */
public class DataComponentInit {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FactionsAndCuriosities.MOD_ID);

    /**
     * On Blood Pacts: the pact and the items bound to it.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BloodPactData.Pact>> BLOOD_PACT =
            DATA_COMPONENTS.registerComponentType("blood_pact", builder -> builder
                    .persistent(BloodPactData.Pact.CODEC)
                    .networkSynchronized(BloodPactData.Pact.STREAM_CODEC));

    /**
     * On items that were crafted through a Blood Pact: the pact they are bound to.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BloodPactData.PactItem>> BLOOD_PACT_ITEM =
            DATA_COMPONENTS.registerComponentType("blood_pact_item", builder -> builder
                    .persistent(BloodPactData.PactItem.CODEC)
                    .networkSynchronized(BloodPactData.PactItem.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
