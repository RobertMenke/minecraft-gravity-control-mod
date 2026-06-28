package gravity_changer.mixin.client;

import gravity_changer.GravityRenderStateAccess;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Stores the per-entity gravity direction on its render state, so the submit phase
 * can rotate the model to match (see {@link gravity_changer.mixin.client.EntityRenderDispatcherMixin}).
 */
@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements GravityRenderStateAccess {
    @Unique
    private Direction gravity$direction = Direction.DOWN;

    @Override
    public void gravity$setDirection(Direction direction) {
        this.gravity$direction = direction;
    }

    @Override
    public Direction gravity$getDirection() {
        return this.gravity$direction;
    }
}
