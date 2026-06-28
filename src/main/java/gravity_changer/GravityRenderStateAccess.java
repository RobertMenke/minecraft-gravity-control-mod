package gravity_changer;

import net.minecraft.core.Direction;

/**
 * Duck interface implemented (via mixin) by {@code EntityRenderState} so we can carry an
 * entity's gravity direction from {@code extractEntity} (where the entity is available)
 * to {@code submit} (where the {@code PoseStack} is available).
 *
 * <p>Needed because Minecraft 1.21.5+ split entity rendering into a state-extraction
 * phase and a submit phase; the submit phase no longer sees the {@code Entity}.
 */
public interface GravityRenderStateAccess {
    void gravity$setDirection(Direction direction);

    Direction gravity$getDirection();
}
