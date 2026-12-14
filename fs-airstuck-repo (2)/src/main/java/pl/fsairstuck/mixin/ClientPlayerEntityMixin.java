package pl.fsairstuck.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.fsairstuck.AirStuckConfig;
import pl.fsairstuck.FsAirStuckClient;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {

    @Unique
    private boolean fsairstuck$wasOnGround;

    // brak obrazen od upadku: podczas spadania i AirStuck wysylamy serwerowi "stoje na ziemi"
    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void fsairstuck$head(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        fsairstuck$wasOnGround = self.isOnGround();
        if (AirStuckConfig.INSTANCE.noFall && (FsAirStuckClient.isActive() || self.fallDistance > 0.5)) {
            self.setOnGround(true);
        }
    }

    @Inject(method = "sendMovementPackets", at = @At("TAIL"))
    private void fsairstuck$tail(CallbackInfo ci) {
        ((ClientPlayerEntity) (Object) this).setOnGround(fsairstuck$wasOnGround);
    }
}
