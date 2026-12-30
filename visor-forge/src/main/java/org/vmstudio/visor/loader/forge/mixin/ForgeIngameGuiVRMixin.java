package org.vmstudio.visor.loader.forge.mixin;

import org.spongepowered.asm.mixin.Unique;
import org.vmstudio.visor.api.client.ClientFeature;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
//? if >=1.20.5 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.NamedGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McDebugScreen;
import org.vmstudio.visor.extensions.client.GuiExtension;

//? if >=1.20.5 {
// 1.20.5 dropped the ForgeGui overlay system, vanilla GuiMixin covers the whole HUD
@Mixin(Gui.class)
public abstract class ForgeIngameGuiVRMixin {
}
//?} else {
/*@Mixin(ForgeGui.class)
public abstract class ForgeIngameGuiVRMixin implements GuiExtension {

    @Shadow(remap = false)
    protected abstract void renderHUDText(int width, int height, GuiGraphics guiGraphics);

    @Shadow(remap = false)
    protected abstract void renderFPSGraph(GuiGraphics guiGraphics);

    //? if >=1.20.2 {
    @Shadow(remap = false)
    protected abstract void renderNetworkGraph(GuiGraphics guiGraphics);
    //?}

    @Inject(method = "pre", at = @At("HEAD"), remap = false, cancellable = true)
    private void noHudElements(NamedGuiOverlay overlay, GuiGraphics guiGraphics,
                               CallbackInfoReturnable<Boolean> info) {

        if (VisorState.get().isNotActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();

        if (overlay == VanillaGuiOverlay.SLEEP_FADE.type()) {
            info.setReturnValue(true);
            return;
        }

        if (overlay == VanillaGuiOverlay.CHAT_PANEL.type()) {
            if (!(McMinecraftClient.screen() instanceof ChatScreen)) {
                info.setReturnValue(true);
            }
            return;
        }

        if (visor$isDebugScreen(overlay) && McDebugScreen.isOpen()) {
            info.setReturnValue(true);
            return;
        }

        if (visor$isForgeHud(overlay)
                && (McMinecraftClient.screen() != null
                || ClientContext.visor.isFeatureEnabled(ClientFeature.GUI_DISABLE_HUD))) {
            info.setReturnValue(true);
        }

    }

    //? if <1.20.2 {
    /^// draws F3's lines without DebugScreenOverlay
    @Inject(method = "renderHUDText", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Z", shift = At.Shift.AFTER), remap = false)
    private void visor$linesToDebugPanel(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci,
                                         @com.llamalad7.mixinextras.sugar.Local(ordinal = 0) java.util.ArrayList<String> left,
                                         @com.llamalad7.mixinextras.sugar.Local(ordinal = 1) java.util.ArrayList<String> right) {
        if (org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageF3.takeLines(left, true)
                && org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageF3.takeLines(right, false)) {
            left.clear();
            right.clear();
        }
    }
    ^///?}

    @Override
    public void visor$renderDebugScreen(GuiGraphics guiGraphics) {
        renderHUDText(guiGraphics.guiWidth(), guiGraphics.guiHeight(), guiGraphics);
        renderFPSGraph(guiGraphics);
        //? if >=1.20.2 {
        renderNetworkGraph(guiGraphics);
        //?}
    }

    @Unique
    private static boolean visor$isDebugScreen(NamedGuiOverlay overlay) {
        //? if >=1.20.2 {
        if (overlay == VanillaGuiOverlay.NETWORK_GRAPH.type()) {
            return true;
        }
        //?}
        return overlay == VanillaGuiOverlay.DEBUG_TEXT.type()
                || overlay == VanillaGuiOverlay.FPS_GRAPH.type();
    }

    @Unique
    private static boolean visor$isForgeHud(NamedGuiOverlay overlay) {
        return overlay == VanillaGuiOverlay.PLAYER_HEALTH.type()
                || overlay == VanillaGuiOverlay.ARMOR_LEVEL.type()
                || overlay == VanillaGuiOverlay.FOOD_LEVEL.type()
                || overlay == VanillaGuiOverlay.AIR_LEVEL.type()
                || overlay == VanillaGuiOverlay.MOUNT_HEALTH.type()
                || overlay == VanillaGuiOverlay.JUMP_BAR.type()
                || overlay == VanillaGuiOverlay.EXPERIENCE_BAR.type()
                || overlay == VanillaGuiOverlay.BOSS_EVENT_PROGRESS.type();
    }

}
*///?}
