package de.joh.fnc.api.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The data components of the Blood Pact. They are immutable and only read and written by {@link BloodPactHelper}.
 * @author Joh0210
 */
public final class BloodPactData {
    private BloodPactData() {
    }

    /**
     * Data of a pact.
     * @param pactId ID of the pact, empty if it was never used
     * @param faction Registry ID of the faction of the pact, empty while it holds no item
     * @param items IDs of the items bound to the pact
     */
    public record Pact(@NotNull Optional<UUID> pactId, @NotNull Optional<String> faction, @NotNull List<UUID> items) {
        public static final Pact EMPTY = new Pact(Optional.empty(), Optional.empty(), List.of());

        public static final Codec<Pact> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.optionalFieldOf("pact_id").forGetter(Pact::pactId),
                Codec.STRING.optionalFieldOf("faction").forGetter(Pact::faction),
                UUIDUtil.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Pact::items)
        ).apply(instance, Pact::new));

        public static final StreamCodec<ByteBuf, Pact> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), Pact::pactId,
                ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), Pact::faction,
                UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()), Pact::items,
                Pact::new);

        public Pact {
            items = List.copyOf(items);
        }
    }

    /**
     * Data of a pact item.
     * @param itemId Unique ID of the pact item
     * @param faction Registry ID of the faction of the pact item
     * @param pactId ID of the pact the item is bound to, empty while it is orphaned
     */
    public record PactItem(@NotNull UUID itemId, @NotNull String faction, @NotNull Optional<UUID> pactId) {
        public static final Codec<PactItem> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("item_id").forGetter(PactItem::itemId),
                Codec.STRING.fieldOf("faction").forGetter(PactItem::faction),
                UUIDUtil.CODEC.optionalFieldOf("pact_id").forGetter(PactItem::pactId)
        ).apply(instance, PactItem::new));

        public static final StreamCodec<ByteBuf, PactItem> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, PactItem::itemId,
                ByteBufCodecs.STRING_UTF8, PactItem::faction,
                ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), PactItem::pactId,
                PactItem::new);
    }
}
