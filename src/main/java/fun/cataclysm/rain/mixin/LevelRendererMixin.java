package fun.cataclysm.rain.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import fun.cataclysm.rain.Rain;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void rainmod$afterWorld(GraphicsResourceAllocator allocator, DeltaTracker delta, boolean outline,
                                    CameraRenderState camera, Matrix4fc modelView, GpuBufferSlice fog,
                                    Vector4f fogColor, boolean sky, CallbackInfo ci) {
        try {
            Rain.INSTANCE.onFrame(camera.pos, modelView, camera.projectionMatrix);
        } catch (Throwable t) {
            System.err.println("[Rain] frame failed: " + t);
        }
    }
}
