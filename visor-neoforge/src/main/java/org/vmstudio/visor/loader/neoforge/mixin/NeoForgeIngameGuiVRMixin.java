package org.vmstudio.visor.loader.neoforge.mixin;

import org.vmstudio.visor.core.client.VisorState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=1.20.5 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.neoforged.neoforge.client.gui.overlay.ExtendedGui;
import net.neoforged.neoforge.client.gui.overlay.NamedGuiOverlay;
import net.neoforged.neoforge.client.gui.overlay.VanillaGuiOverlay;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >=1.20.5 {
// 1.20.5 dropped the ExtendedGui overlay system, vanilla GuiMixin covers the whole HUD
@Mixin(Gui.class)
public abstract class NeoForgeIngameGuiVRMixin {
}
//?} else {
/*@Mixin(ExtendedGui.class)
public abstract class NeoForgeIngameGuiVRMixin {



    @Inject(method = "pre", at = @At("HEAD"), remap = false, cancellable = true)
    private void noHudElements(NamedGuiOverlay overlay, GuiGraphics guiGraphics,
                               CallbackInfoReturnable<Boolean> info) {

        if (VisorState.get().isNotActive()) {
            return;
        }

        if (overlay == VanillaGuiOverlay.SLEEP_FADE.type()
                || overlay == VanillaGuiOverlay.CHAT_PANEL.type()) {
            info.setReturnValue(true);
        }

    }

}
*///?}
