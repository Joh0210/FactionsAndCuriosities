package de.joh.fnc.api.util;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.common.event.MagicEventHandler;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class AttributeInit {
    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, FactionsAndCuriosities.MOD_ID);

    /**
     * Attribute for all Living Entities.
     * <br>When determining the Wild Magic entry for an entity, the dice are rolled as many times as the amount of this attribute + 1.
     * <br>If the value of this Attribute is positive, the better Wild Magic will be chosen. Otherwise, the worse.
     * @see MagicEventHandler
     */
    public static final DeferredHolder<Attribute, Attribute> WILD_MAGIC_LUCK = ATTRIBUTES.register("wild_magic_luck", () -> new RangedAttribute("attribute.description.fnc.wild_magic_luck", 0.0D, -1024.0D, 1024.0D).setSyncable(true));

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }
}
