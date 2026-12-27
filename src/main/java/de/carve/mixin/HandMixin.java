package de.carve.mixin;

import de.carve.Knife;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the first-person hand while the butterfly knife is shown.
 * TODO: 26.2 API prüfen - class and method name are not confirmed. With require = 0 a wrong method
 * name does nothing: the vanilla sword stays and the knife is not drawn.
 */
@Mixin(targets = "net.minecraft.client.renderer.ItemInHandRenderer")
abstract class HandMixin {
    @Inject(method = {"renderHandsWithItems", "submitHandsWithItems"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void snow$hideHand(CallbackInfo ci) {
        if (Knife.wanted()) {
            Knife.hidden();
            ci.cancel();
        }
    }
}
