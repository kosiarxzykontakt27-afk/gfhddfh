package pl.fsairstuck.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.fsairstuck.FsAirStuckClient;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends Input {

    @Inject(method = "tick", at = @At("TAIL"))
    private void fsairstuck$noInput(CallbackInfo ci) {
        if (FsAirStuckClient.isActive()) {
            this.playerInput = PlayerInput.DEFAULT;
            this.movementForward = 0.0f;
            this.movementSideways = 0.0f;
        }
    }
}
