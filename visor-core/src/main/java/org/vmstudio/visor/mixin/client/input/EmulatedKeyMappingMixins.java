package org.vmstudio.visor.mixin.client.input;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.vmstudio.visor.api.client.input.InputHelper;


public class EmulatedKeyMappingMixins {


    @Mixin(KeyboardHandler.class)
    public static class KeyboardHandlerMixin {

        @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"), method = "keyPress")
        private void visor$setOnlyEmulatedKeyMapping(InputConstants.Key key, boolean pressed, Operation<Void> original) {
            var emulated = InputHelper.getEmulatedKeyMapping();
            if (emulated == null) original.call(key, pressed);
            else emulated.setDown(pressed);
        }

        @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"), method = "keyPress")
        private void visor$clickOnlyEmulatedKeyMapping(InputConstants.Key key, Operation<Void> original) {
            var emulated = InputHelper.getEmulatedKeyMapping();
            if (emulated == null) original.call(key);
            else emulated.clickCount++;
        }
    }

    @Mixin(MouseHandler.class)
    public static class MouseHandlerMixin {

        //? if >=1.21.9 {
        @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"), method = "onButton")
        //?} else {
        /*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"), method = "onPress")
        *///?}
        private void visor$setOnlyEmulatedKeyMapping(InputConstants.Key key, boolean pressed, Operation<Void> original) {
            var emulated = InputHelper.getEmulatedKeyMapping();
            if (emulated == null) original.call(key, pressed);
            else emulated.setDown(pressed);
        }

        //? if >=1.21.9 {
        @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"), method = "onButton")
        //?} else {
        /*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"), method = "onPress")
        *///?}
        private void visor$clickOnlyEmulatedKeyMapping(InputConstants.Key key, Operation<Void> original) {
            var emulated = InputHelper.getEmulatedKeyMapping();
            if (emulated == null) original.call(key);
            else emulated.clickCount++;
        }
    }
}
