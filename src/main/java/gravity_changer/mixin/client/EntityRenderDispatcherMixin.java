package gravity_changer.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import gravity_changer.GravityRenderStateAccess;
import gravity_changer.api.GravityChangerAPI;
import gravity_changer.util.RotationUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Rotates other entities' rendered models to match their gravity direction.
 *
 * <p>1.21.5+ renders entities in two phases:
 * <ol>
 *     <li>{@code extractEntity(entity)} → an {@link EntityRenderState} (entity available here)</li>
 *     <li>{@code submit(state, ..., PoseStack, ...)} → submits the model (PoseStack available here)</li>
 * </ol>
 * We stamp the gravity direction onto the render state during extraction, then rotate the
 * {@code PoseStack} around the entity's position during submit. Only entities whose gravity
 * differs from {@link Direction#DOWN} are affected (i.e. players under Random Gravity).
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "extractEntity", at = @At("RETURN"))
    private void gravity$captureGravity(
        Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir
    ) {
        EntityRenderState state = cir.getReturnValue();
        if (state instanceof GravityRenderStateAccess access) {
            access.gravity$setDirection(GravityChangerAPI.getGravityDirection(entity));
        }
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private void gravity$rotatePre(
        EntityRenderState state, CameraRenderState camera,
        double x, double y, double z,
        PoseStack pose, SubmitNodeCollector collector, CallbackInfo ci
    ) {
        Direction dir = gravity$dirOf(state);
        if (dir != Direction.DOWN) {
            pose.pushPose();
            // Rotate the model around the entity's own position.
            pose.translate(x, y, z);
            pose.mulPose(RotationUtil.getCameraRotationQuaternion(dir));
            pose.translate(-x, -y, -z);
        }
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void gravity$rotatePost(
        EntityRenderState state, CameraRenderState camera,
        double x, double y, double z,
        PoseStack pose, SubmitNodeCollector collector, CallbackInfo ci
    ) {
        if (gravity$dirOf(state) != Direction.DOWN) {
            pose.popPose();
        }
    }

    private static Direction gravity$dirOf(EntityRenderState state) {
        if (state instanceof GravityRenderStateAccess access) {
            return access.gravity$getDirection();
        }
        return Direction.DOWN;
    }
}
