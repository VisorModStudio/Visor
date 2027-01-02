package org.vmstudio.visor.mixin.client.gui.screen;



import org.vmstudio.visor.core.client.VisorState;
import net.minecraft.client.gui.components.EditBox;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
//?}
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
    @Shadow protected EditBox input;

    protected ChatScreenMixin(Component component) {
        super(component);
    }
    //? if >=26.2 {
    @Inject(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"),cancellable = true)
    //?} else {
    /*@Inject(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"),cancellable = true)
    *///?}
    //? if >=1.21.9 {
    private void visor$clearInputOnClose(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
    //?} else {
    /*private void visor$clearInputOnClose(int i, int j, int k, CallbackInfoReturnable<Boolean> cir) {
    *///?}
        if(VisorState.get().isNotActive()) return;
        input.setValue("");

        cir.setReturnValue(true);
    }

    //? if <1.20.5 {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void visor$renderHistory(net.minecraft.client.gui.GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick,
                                     org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if(VisorState.get().isNotActive()) return;
        guiGraphics.pose().pushPose();
        // behind the command suggestions
        guiGraphics.pose().translate(0, 0, -200);
        minecraft.gui.getChat().render(guiGraphics, minecraft.gui.getGuiTicks(), mouseX, mouseY);
        guiGraphics.pose().popPose();
    }
    *///?}
}
