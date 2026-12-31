package dev.inputmonitor.mixin;

import dev.inputmonitor.InputMonitor;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
abstract class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void inputmonitor$onButton(long window, MouseInput input, int action, CallbackInfo ci) {
        InputMonitor.onInput(action, binding -> binding.matchesMouse(new Click(0, 0, input)));
    }
}
