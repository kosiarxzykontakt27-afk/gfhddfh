package pl.fsairstuck.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.fsairstuck.FsAirStuckClient;

@Mixin(Entity.class)
public abstract class EntityMixin {

    // gdy AirStuck jest aktywny, twoja postac w ogole sie nie porusza (zadna sila nie ruszy jej z miejsca)
    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void fsairstuck$freeze(MovementType type, Vec3d movement, CallbackInfo ci) {
        if (FsAirStuckClient.isActive() && (Object) this instanceof ClientPlayerEntity p) {
            p.setVelocity(Vec3d.ZERO);
            ci.cancel();
        }
    }
}
