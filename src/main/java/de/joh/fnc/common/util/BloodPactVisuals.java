package de.joh.fnc.common.util;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.util.BloodPactHelper;
import de.joh.fnc.common.item.BloodPactItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Client-only rendering of pact items (see {@link BloodPactHelper}), used by {@code ItemRendererMixin} and
 * {@code RenderBuffersMixin}:
 * <br>- active pact items get an animated blood-red glint instead of the enchantment glint;
 * <br>- inactive pact items (orphaned, or their pact is not worn) get no glint and are tinted deep red.
 * <br>The state is computed for the local player. Items held by other entities are rendered as usual, because the
 * client does not know the faction of other players.
 * <br>Also adds the pact lines to the tooltip of pact items.
 * @author Joh0210
 */
@OnlyIn(Dist.CLIENT)
public class BloodPactVisuals {
    /**
     * Texture of the glint of active pact items
     */
    public static final ResourceLocation GLINT_TEXTURE = RLoc.create("textures/misc/blood_pact_glint.png");

    /**
     * Color factors of inactive pact items
     */
    public static final float TINT_RED = 0.45F;
    public static final float TINT_GREEN = 0.04F;
    public static final float TINT_BLUE = 0.04F;

    /**
     * How a stack is rendered
     */
    public enum State {
        NONE, ACTIVE, INACTIVE
    }

    /**
     * States computed in the current client tick. ItemStack has no equals/hashCode, so the map compares identities.
     */
    private static final Map<ItemStack, State> CACHE = new WeakHashMap<>();

    /**
     * The item renderer calls that are in progress (render thread only, nested calls are possible)
     */
    private static final Deque<RenderCall> CALLS = new ArrayDeque<>();

    /**
     * Entity whose held item is rendered next, null if it is not rendered for an entity
     */
    @Nullable
    private static LivingEntity holder = null;

    /**
     * One call of {@code ItemRenderer.render}
     */
    public static final class RenderCall {
        public final State state;
        public final net.minecraft.client.renderer.MultiBufferSource buffer;
        @Nullable
        public RenderType renderType = null;
        public boolean direct = true;
        public boolean item = true;

        private RenderCall(State state, net.minecraft.client.renderer.MultiBufferSource buffer) {
            this.state = state;
            this.buffer = buffer;
        }
    }

    /**
     * @return How the stack is rendered for the local player
     */
    @NotNull
    public static State stateOf(@NotNull ItemStack stack) {
        if (!BloodPactHelper.isPactItem(stack)) {
            return State.NONE;
        }
        return CACHE.computeIfAbsent(stack, s -> BloodPactHelper.isActive(Minecraft.getInstance().player, s) ? State.ACTIVE : State.INACTIVE);
    }

    public static void setHolder(@Nullable LivingEntity entity) {
        holder = entity;
    }

    public static void beginRender(@NotNull ItemStack stack, @NotNull net.minecraft.client.renderer.MultiBufferSource buffer) {
        Player local = Minecraft.getInstance().player;
        State state = holder != null && holder != local ? State.NONE : stateOf(stack);
        CALLS.push(new RenderCall(state, buffer));
    }

    public static void endRender() {
        CALLS.poll();
    }

    @Nullable
    public static RenderCall current() {
        return CALLS.peek();
    }

    /**
     * @return The glint render type that replaces the enchantment glint for the given vanilla foil buffer call
     */
    @NotNull
    public static RenderType glintType(@NotNull RenderCall call) {
        if (call.direct) {
            return call.item ? Types.BLOOD_GLINT_DIRECT : Types.BLOOD_ENTITY_GLINT_DIRECT;
        }
        if (Minecraft.useShaderTransparency() && call.renderType == Sheets.translucentItemSheet()) {
            return Types.BLOOD_GLINT_TRANSLUCENT;
        }
        return call.item ? Types.BLOOD_GLINT : Types.BLOOD_ENTITY_GLINT;
    }

    /**
     * @return All glint render types, they need fixed buffers like the vanilla glints
     */
    public static List<RenderType> glintTypes() {
        return List.of(Types.BLOOD_GLINT_TRANSLUCENT, Types.BLOOD_GLINT, Types.BLOOD_GLINT_DIRECT, Types.BLOOD_ENTITY_GLINT, Types.BLOOD_ENTITY_GLINT_DIRECT);
    }

    /**
     * Copies of the vanilla glint render types with the blood glint texture. Extends RenderType only to access the
     * protected render state shards; it is never instantiated.
     */
    private static final class Types extends RenderType {
        private static final RenderStateShard.TextureStateShard TEXTURE = new RenderStateShard.TextureStateShard(GLINT_TEXTURE, true, false);

        static final RenderType BLOOD_GLINT_TRANSLUCENT = glint("blood_pact_glint_translucent", RENDERTYPE_GLINT_TRANSLUCENT_SHADER, GLINT_TEXTURING, true);
        static final RenderType BLOOD_GLINT = glint("blood_pact_glint", RENDERTYPE_GLINT_SHADER, GLINT_TEXTURING, false);
        static final RenderType BLOOD_GLINT_DIRECT = glint("blood_pact_glint_direct", RENDERTYPE_GLINT_DIRECT_SHADER, GLINT_TEXTURING, false);
        static final RenderType BLOOD_ENTITY_GLINT = glint("blood_pact_entity_glint", RENDERTYPE_ENTITY_GLINT_SHADER, ENTITY_GLINT_TEXTURING, true);
        static final RenderType BLOOD_ENTITY_GLINT_DIRECT = glint("blood_pact_entity_glint_direct", RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER, ENTITY_GLINT_TEXTURING, false);

        private Types(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
        }

        private static RenderType glint(String name, ShaderStateShard shader, TexturingStateShard texturing, boolean itemEntityTarget) {
            CompositeState.CompositeStateBuilder builder = CompositeState.builder()
                    .setShaderState(shader)
                    .setTextureState(TEXTURE)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setDepthTestState(EQUAL_DEPTH_TEST)
                    .setTransparencyState(GLINT_TRANSPARENCY)
                    .setTexturingState(texturing);
            if (itemEntityTarget) {
                builder.setOutputState(ITEM_ENTITY_TARGET);
            }
            return create(FactionsAndCuriosities.MOD_ID + ":" + name, DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256, false, false, builder.createCompositeState(false));
        }
    }

    /**
     * Multiplies the color of every vertex, used for inactive pact items.
     */
    public static final class TintingVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;

        public TintingVertexConsumer(@NotNull VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float texU, float texV, int overlayUV, int lightmapUV, float normalX, float normalY, float normalZ) {
            delegate.vertex(x, y, z, red * TINT_RED, green * TINT_GREEN, blue * TINT_BLUE, alpha, texU, texV, overlayUV, lightmapUV, normalX, normalY, normalZ);
        }

        @Override
        public @NotNull VertexConsumer vertex(double x, double y, double z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public @NotNull VertexConsumer color(int red, int green, int blue, int alpha) {
            delegate.color((int) (red * TINT_RED), (int) (green * TINT_GREEN), (int) (blue * TINT_BLUE), alpha);
            return this;
        }

        @Override
        public @NotNull VertexConsumer uv(float u, float v) {
            delegate.uv(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer overlayCoords(int u, int v) {
            delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer uv2(int u, int v) {
            delegate.uv2(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            delegate.defaultColor((int) (red * TINT_RED), (int) (green * TINT_GREEN), (int) (blue * TINT_BLUE), alpha);
        }

        @Override
        public void unsetDefaultColor() {
            delegate.unsetDefaultColor();
        }
    }

    /**
     * Client events: cache reset and tooltips of pact items
     */
    @Mod.EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                CACHE.clear();
            }
        }

        @SubscribeEvent
        public static void onTooltip(ItemTooltipEvent event) {
            ItemStack stack = event.getItemStack();
            if (!BloodPactHelper.isPactItem(stack)) {
                return;
            }
            Component faction = BloodPactItem.factionName(BloodPactHelper.getItemFaction(stack));
            String state;
            if (BloodPactHelper.isActive(event.getEntity(), stack)) {
                state = "fnc.blood_pact.tooltip.active";
            } else if (BloodPactHelper.getBoundPactId(stack) == null) {
                state = "fnc.blood_pact.tooltip.orphaned";
            } else {
                state = "fnc.blood_pact.tooltip.inactive";
            }
            List<Component> tooltip = event.getToolTip();
            int index = Math.min(1, tooltip.size());
            tooltip.add(index, Component.translatable(state).withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_RED));
            tooltip.add(index, Component.translatable("fnc.blood_pact.tooltip.pact_item", faction).withStyle(ChatFormatting.DARK_RED));
        }
    }
}
