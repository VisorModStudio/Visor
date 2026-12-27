package org.vmstudio.visor.api.compatibility.multiversion.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Adapter;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

/**
 * Cross-version adapter for [GuiEventListener]
 */
@Adapter
@Environment(EnvType.CLIENT)
public interface McGuiEventListener extends GuiEventListener {

    // ------- CROSS-VERSION HOOKS -------

    default boolean mcMouseClicked(double mouseX, double mouseY, int button, int modifiers, boolean doubleClick) {
        return false;
    }

    default boolean mcMouseReleased(double mouseX, double mouseY, int button, int modifiers) {
        return false;
    }

    default boolean mcMouseDragged(double mouseX, double mouseY, int button, int modifiers,
                                   double dragX, double dragY) {
        return false;
    }

    default boolean mcMouseScrolled(double mouseX, double mouseY, double verticalAmount) {
        return false;
    }

    default boolean mcKeyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    default boolean mcKeyReleased(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    default boolean mcCharTyped(char chr, int modifiers) {
        return false;
    }


    // ------- MC-VERSION SPECIFIC IMPLEMENTATION -------

    //? if >=1.20.2 {
    @Override
    default boolean mouseScrolled(double mouseX, double mouseY,
                                  double horizontalAmount, double verticalAmount) {
        return mcMouseScrolled(mouseX, mouseY, verticalAmount);
    }
    //?} else {
    /*@Override
    default boolean mouseScrolled(double mouseX, double mouseY, double verticalAmount) {
        return mcMouseScrolled(mouseX, mouseY, verticalAmount);
    }
    *///?}

    //? if >=1.21.9 {
    @Override
    default boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return mcMouseClicked(event.x(), event.y(), event.button(), event.modifiers(), doubleClick);
    }

    @Override
    default boolean mouseReleased(MouseButtonEvent event) {
        return mcMouseReleased(event.x(), event.y(), event.button(), event.modifiers());
    }

    @Override
    default boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return mcMouseDragged(event.x(), event.y(), event.button(), event.modifiers(), dragX, dragY);
    }

    @Override
    default boolean keyPressed(KeyEvent event) {
        return mcKeyPressed(event.key(), event.keycode(), event.modifiers());
    }

    @Override
    default boolean keyReleased(KeyEvent event) {
        return mcKeyReleased(event.key(), event.keycode(), event.modifiers());
    }

    @Override
    default boolean charTyped(CharacterEvent event) {
        return mcCharTyped((char) event.codepoint(), McGuiInput.modifiers(event));
    }
    //?} else {
    /*@Override
    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        return McGuiInput.trackDoubleClick(this, button, doubleClick ->
                mcMouseClicked(mouseX, mouseY, button, McGuiInput.currentModifiers(), doubleClick));
    }

    @Override
    default boolean mouseReleased(double mouseX, double mouseY, int button) {
        return mcMouseReleased(mouseX, mouseY, button, McGuiInput.currentModifiers());
    }

    @Override
    default boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return mcMouseDragged(mouseX, mouseY, button, McGuiInput.currentModifiers(), dragX, dragY);
    }

    @Override
    default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return mcKeyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return mcKeyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean charTyped(char chr, int modifiers) {
        return mcCharTyped(chr, modifiers);
    }
    *///?}
}
