package dev.fpsoverdrive.mixin;

import dev.fpsoverdrive.FpsOverdrive;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Rendering only: the entities still exist, tick and can be picked up. */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void fpsoverdrive$cullSmall(Entity entity, Frustum frustum, double camX, double camY,
                                        double camZ, CallbackInfoReturnable<Boolean> cir) {
        if (FpsOverdrive.cullSmall
                && (entity instanceof ItemEntity || entity instanceof ExperienceOrb)
                && !entity.isCurrentlyGlowing()
                && entity.distanceToSqr(camX, camY, camZ) > 24 * 24) {
            cir.setReturnValue(false);
        }
    }
}
