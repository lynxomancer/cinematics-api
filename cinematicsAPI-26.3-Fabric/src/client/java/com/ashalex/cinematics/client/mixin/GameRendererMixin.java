package com.ashalex.cinematics.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow
    public abstract Camera mainCamera();

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void cinematics$hideHand(CallbackInfo ci) {
        if (mainCamera().isDetached()) ci.cancel();
    }
}
