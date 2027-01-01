package org.vmstudio.visor.mixin.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.api.client.input.InputHelper;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.network.chat.Component;
//? if >=1.21.9 && <26.3 {
/*import com.mojang.blaze3d.platform.Window;
*///?}
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


public class KeyboardMixins {


    @Mixin(InputConstants.class)
    public static class InputConstantsMixin {

        /**
         * For keyboard to work
         */
        @Inject(at = @At("RETURN"), method = "isKeyDown", cancellable = true)
        //? if >=26.3 {
        private static void visor$keyDown(int i, CallbackInfoReturnable<Boolean> cir) {
        //?} elif >=1.21.9 {
        /*private static void visor$keyDown(Window window, int i, CallbackInfoReturnable<Boolean> cir) {
        *///?} else {
        /*private static void visor$keyDown(long l, int i, CallbackInfoReturnable<Boolean> cir) {
        *///?}
            if (!cir.getReturnValueZ() && VisorState.get().isActive() && InputHelper.isVirtualKeyDown(i)) {
                cir.setReturnValue(true);
            }
        }
    }

    @Mixin(KeyboardHandler.class)
    public static class KeyboardHandlerMixin {

        @Final
        @Shadow
        private Minecraft minecraft;

        /**
         * Send keyboard events to overlay
         * if keyboard is attached to an overlay
         */
        @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getWindow()Lcom/mojang/blaze3d/platform/Window;", ordinal = 0, shift = At.Shift.AFTER), method = "keyPress", cancellable = true)
        //? if >=1.21.9 {
        public void visor$onKeyPressed(long windowHandle, int actionType, KeyEvent event, CallbackInfo ci) {
            int keyCode = event.key();
            int keyScan = event.keycode();
            int keyModifiers = event.modifiers();
        //?} else {
        /*public void visor$onKeyPressed(long windowHandle, int keyCode, int keyScan, int actionType, int keyModifiers, CallbackInfo ci) {
        *///?}
            VROverlayScreen overlay = visor$attachedOverlay();
            if(overlay != null){
                if (actionType == 0) {
                    overlay.mcKeyReleased(keyCode, keyScan, keyModifiers);
                } else {
                    //pressed - 1, heldDown - 2
                    overlay.mcKeyPressed(keyCode, keyScan, keyModifiers);
                }
                ci.cancel();
            }
        }

        @Inject(at = @At("HEAD"), method = "charTyped", cancellable = true)
        //? if >=1.21.9 {
        public void visor$onCharTyped(long windowHandle, net.minecraft.client.input.CharacterEvent event, CallbackInfo ci) {
            int codepoint = event.codepoint();
            int modifiers = McGuiInput.modifiers(event);
        //?} else {
        /*public void visor$onCharTyped(long windowHandle, int codepoint, int modifiers, CallbackInfo ci) {
        *///?}
            VROverlayScreen overlay = visor$attachedOverlay();
            if(overlay != null){
                for (char character : Character.toChars(codepoint)) {
                    overlay.mcCharTyped(character, modifiers);
                }
                ci.cancel();
            }
        }

        @Unique
        private @Nullable VROverlayScreen visor$attachedOverlay() {
            if (VisorState.get().isNotActive() || InputHelper.getEmulatedKeyMapping() != null) {
                return null;
            }
            var keyboardAccessor = ClientContext.overlayManager.getKeyboardAccessor();
            return keyboardAccessor.isVisible()
                    && keyboardAccessor.getAttachedTo() instanceof VROverlayScreen overlay
                    ? overlay
                    : null;
        }
    }


    /* ************************** *\
  //--------OPENING KEYBOARD--------\\
    \* *************************** */

    //? if >=1.21.4 {
    @Mixin({EditBox.class, MultiLineEditBox.class})
    //?} else {
    /*@Mixin(EditBox.class)
    *///?}
    public abstract static class EditBoxMixin extends AbstractWidget {

        public EditBoxMixin(int i, int j,
                            int k, int l,
                            Component component
        ) {
            super(i, j, k, l, component);
        }

        //? if >=1.21.9 {
        @Inject(at = @At(value = "HEAD"), method = "onClick")
        public void visor$openKeyboard(MouseButtonEvent event, boolean doubleClick, CallbackInfo ci) {
        //?} else {
        /*@Inject(at = @At(value = "HEAD"), method = "onClick")
        public void visor$openKeyboard(double d, double e, CallbackInfo ci) {
        *///?}
            if (VisorState.get().isNotActive()) {
                return;
            }

            var keyboardAccessor = ClientContext.overlayManager
                    .getKeyboardAccessor();
            var cursorHandler = ClientContext.cursorHandler;
            if (cursorHandler.isCursorHandFocused()) {
                VROverlayScreen overlayBase = null;
                if (cursorHandler.getFocusedOverlay() instanceof VROverlayScreen overlayScreen) {
                    overlayBase = overlayScreen;
                }
                Screen screenFocused = overlayBase == null
                        ? McMinecraftClient.screen()
                        : overlayBase;
                keyboardAccessor.showKeyboard(
                        screenFocused
                );
            }
        }
    }


    @Mixin(AbstractSignEditScreen.class)
    public abstract static class AbstractSignEditScreenMixin extends Screen {

        protected AbstractSignEditScreenMixin(Component component) {
            super(component);
        }

        @Inject(at = @At("HEAD"), method = "init")
        public void visor$onInit(CallbackInfo ci) {
            if (VisorState.get().isNotActive()) {
                return;
            }
            var keyboardAccessor = ClientContext.overlayManager
                    .getKeyboardAccessor();
            keyboardAccessor.showKeyboard(this);
        }

        @Inject(at = @At("HEAD"), method = "removed")
        public void visor$onRemoved(CallbackInfo ci) {
            if (VisorState.get().isNotActive()) {
                return;
            }
            var keyboardAccessor = ClientContext.overlayManager
                    .getKeyboardAccessor();
            if(keyboardAccessor.isStaticAttachment()) {
                keyboardAccessor.showKeyboard(null);
            }else {
                keyboardAccessor.setVisible(false);
            }
        }
    }

    @Mixin(BookEditScreen.class)
    public abstract static class BookEditScreenMixin extends Screen {

        protected BookEditScreenMixin(Component component) {
            super(component);
        }

        @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/BookEditScreen;updateButtonVisibility()V", shift = At.Shift.BEFORE), method = "init")
        public void visor$onInit(CallbackInfo ci) {
            if (VisorState.get().isNotActive()) {
                return;
            }
            var keyboardAccessor = ClientContext.overlayManager
                    .getKeyboardAccessor();
            keyboardAccessor.showKeyboard(this);

        }
    }

}
