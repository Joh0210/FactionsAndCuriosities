package de.joh.fnc.mixins;

import com.mojang.blaze3d.vertex.BufferBuilder;
import de.joh.fnc.common.util.BloodPactVisuals;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.SortedMap;

/**
 * Gives the blood glint render types of {@link BloodPactVisuals} their own buffers, like the vanilla glints: a glint
 * is drawn into the same vertices as the item, which only works if both render types have a fixed buffer.
 * @author Joh0210
 */
@Mixin(RenderBuffers.class)
public abstract class RenderBuffersMixin {
    @Shadow
    @Final
    private SortedMap<RenderType, BufferBuilder> fixedBuffers;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void fnc$bloodPactGlintBuffers(CallbackInfo ci) {
        for (RenderType type : BloodPactVisuals.glintTypes()) {
            fixedBuffers.putIfAbsent(type, new BufferBuilder(type.bufferSize()));
        }
    }
}
