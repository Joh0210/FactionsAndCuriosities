package de.joh.fnc.common.init;

import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.common.capability.GamblerBlowCapability;
import de.joh.fnc.common.capability.SmitePlayerCapability;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Inits of all data attachments, which store the individual data of an entity. They are created with their default
 * values as soon as they are requested, so they can be used for every entity.
 * @author Joh0210
 */
public class AttachmentInit {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FactionsAndCuriosities.MOD_ID);

    /**
     * Data for managing Smites. Lost on death.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SmitePlayerCapability>> PLAYER_SMITE = ATTACHMENT_TYPES.register("player_smite",
            () -> AttachmentType.builder(SmitePlayerCapability::new)
                    .serialize(serializer(SmitePlayerCapability::new, SmitePlayerCapability::loadNBT, SmitePlayerCapability::saveNBT))
                    .build());

    /**
     * Data of the effects (e.g. Gambler's Blow, Final Dual, Postponement and Heartburn). Kept on death.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<GamblerBlowCapability>> GAMBLER_BLOW = ATTACHMENT_TYPES.register("gambler_blow",
            () -> AttachmentType.builder(GamblerBlowCapability::new)
                    .serialize(serializer(GamblerBlowCapability::new, GamblerBlowCapability::loadNBT, GamblerBlowCapability::saveNBT))
                    .copyOnDeath()
                    .build());

    private static <T> IAttachmentSerializer<CompoundTag, T> serializer(Supplier<T> constructor, BiConsumer<T, CompoundTag> load, BiConsumer<T, CompoundTag> save) {
        return new IAttachmentSerializer<>() {
            @Override
            public @NotNull T read(@NotNull IAttachmentHolder holder, @NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
                T attachment = constructor.get();
                load.accept(attachment, tag);
                return attachment;
            }

            @Override
            public CompoundTag write(@NotNull T attachment, @NotNull HolderLookup.Provider provider) {
                CompoundTag tag = new CompoundTag();
                save.accept(attachment, tag);
                return tag;
            }
        };
    }

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
