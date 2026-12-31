package org.vmstudio.visor.compatibility.betterf3.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.compatibility.MixinGate;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageF3;

import java.util.ArrayList;
import java.util.List;

//? if >=1.20.4 {
@Pseudo
@MixinGate(classes = "me.cominixo.betterf3.utils.DebugRenderer")
@Mixin(targets = "me.cominixo.betterf3.utils.DebugRenderer", remap = false)
//?} else {
/*// after BetterF3's own mixin, which has the methods
@MixinGate(classes = "me.cominixo.betterf3.utils.Utils")
@Mixin(value = DebugScreenOverlay.class, priority = 1500)
*///?}
public class BetterF3LinesMixin {

    //? if >=1.20.4 {
    @Inject(method = "drawLeftText", at = @At("HEAD"), remap = false)
    private static void visor$leftLinesToDebugPanel(CallbackInfo ci,
                                                    @Local(argsOnly = true, ordinal = 0) LocalRef<List<Component>> lines,
                                                    @Local(argsOnly = true, ordinal = 1) LocalRef<List<String>> additional) {
        visor$toDebugPanel(lines, additional, true);
    }

    @Inject(method = "drawRightText", at = @At("HEAD"), remap = false)
    private static void visor$rightLinesToDebugPanel(CallbackInfo ci,
                                                     @Local(argsOnly = true, ordinal = 0) LocalRef<List<Component>> lines,
                                                     @Local(argsOnly = true, ordinal = 1) LocalRef<List<String>> additional) {
        visor$toDebugPanel(lines, additional, false);
    }

    @Unique
    private static void visor$toDebugPanel(LocalRef<List<Component>> lines,
                                           LocalRef<List<String>> additional,
                                           boolean left) {
        List<Component> all = new ArrayList<>(lines.get());
        if (additional.get() != null) {
            additional.get().forEach(line -> all.add(Component.nullToEmpty(line)));
        }
        if (DebugPageF3.takeComponents(all, left)) {
            lines.set(new ArrayList<>());
            additional.set(null);
        }
    }
    //?} else {
    /*@ModifyReturnValue(method = "betterF3$newLeftText", at = @At("RETURN"), remap = false)
    private List<Component> visor$leftLinesToDebugPanel(List<Component> lines) {
        return DebugPageF3.takeComponents(lines, true) ? List.of() : lines;
    }

    @ModifyReturnValue(method = "betterF3$newRightText", at = @At("RETURN"), remap = false)
    private List<Component> visor$rightLinesToDebugPanel(List<Component> lines) {
        return DebugPageF3.takeComponents(lines, false) ? List.of() : lines;
    }
    *///?}
}
