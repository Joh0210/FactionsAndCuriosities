package de.joh.fnc.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import de.joh.fnc.common.util.BloodPactVisuals;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders pact items with the blood glint (active) or tinted deep red (inactive), see {@link BloodPactVisuals}.
 * <br>Only injections that can be combined with other mods ({@code @Inject}, {@code @ModifyArg}) are used: the
 * rendered stack is remembered at the start of {@code render}, the vanilla glint of pact items is switched off, and
 * the vertex consumer of the model is wrapped.
 * @author Joh0210
 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Inject(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("HEAD"))
    private void fnc$bloodPactSetHolder(LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack,
                                        MultiBufferSource buffer, Level level, int light, int overlay, int seed, CallbackInfo ci) {
        BloodPactVisuals.setHolder(entity);
    }

    @Inject(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("RETURN"))
    private void fnc$bloodPactClearHolder(LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack,
                                          MultiBufferSource buffer, Level level, int light, int overlay, int seed, CallbackInfo ci) {
        BloodPactVisuals.setHolder(null);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void fnc$bloodPactBeginRender(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack,
                                          MultiBufferSource buffer, int light, int overlay, BakedModel model, CallbackInfo ci) {
        BloodPactVisuals.beginRender(stack, buffer);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void fnc$bloodPactEndRender(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack,
                                        MultiBufferSource buffer, int light, int overlay, BakedModel model, CallbackInfo ci) {
        BloodPactVisuals.endRender();
    }

    @ModifyArg(method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getFoilBufferDirect(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;ZZ)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 3)
    private boolean fnc$bloodPactFoilDirect(MultiBufferSource buffer, RenderType renderType, boolean noEntity, boolean glint) {
        return fnc$replaceGlint(renderType, true, noEntity, glint);
    }

    @ModifyArg(method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getFoilBuffer(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;ZZ)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 3)
    private boolean fnc$bloodPactFoil(MultiBufferSource buffer, RenderType renderType, boolean isItem, boolean glint) {
        return fnc$replaceGlint(renderType, false, isItem, glint);
    }

    /**
     * Pact items never get the vanilla glint; the call is remembered to choose the matching blood glint.
     */
    private boolean fnc$replaceGlint(RenderType renderType, boolean direct, boolean item, boolean glint) {
        BloodPactVisuals.RenderCall call = BloodPactVisuals.current();
        if (call == null || call.state == BloodPactVisuals.State.NONE) {
            return glint;
        }
        call.renderType = renderType;
        call.direct = direct;
        call.item = item;
        return false;
    }

    @ModifyArg(method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderModelLists(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemStack;IILcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"),
            index = 5)
    private VertexConsumer fnc$bloodPactConsumer(BakedModel model, ItemStack stack, int light, int overlay, PoseStack poseStack, VertexConsumer consumer) {
        BloodPactVisuals.RenderCall call = BloodPactVisuals.current();
        if (call == null) {
            return consumer;
        }
        return switch (call.state) {
            case ACTIVE -> VertexMultiConsumer.create(call.buffer.getBuffer(BloodPactVisuals.glintType(call)), consumer);
            case INACTIVE -> new BloodPactVisuals.TintingVertexConsumer(consumer);
            case NONE -> consumer;
        };
    }
}
