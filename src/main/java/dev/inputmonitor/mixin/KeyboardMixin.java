package dev.inputmonitor.mixin;

import dev.inputmonitor.InputMonitor;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
abstract class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    private void inputmonitor$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        InputMonitor.onInput(action, binding -> binding.matchesKey(input));
    }
}
