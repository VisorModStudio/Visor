package org.vmstudio.visor.api.compatibility.multiversion.gui;

import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;

/**
 * Cross-version Utils for GUI methods
 */
@Environment(EnvType.CLIENT)
public final class McGuiUtils {
    private McGuiUtils() {
    }


    // ------- WIDGETS -------
    //TODO Can be moved to McGuiWidgets

    public static void render(Renderable renderable, GuiGraphicsExtractor guiGraphics,
                              int mouseX, int mouseY, float partialTick) {
        //? if >=26.1 {
        renderable.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        //?} else {
        /*renderable.render(guiGraphics, mouseX, mouseY, partialTick);
         *///?}
    }


    public static void moveCursorToStart(EditBox editBox) {
        //? if >=1.20.2 {
        editBox.moveCursorToStart(false);
        //?} else {
        /*editBox.moveCursorToStart();
         *///?}
    }

    public static void tickEditBox(EditBox editBox) {
        //? if <1.20.2 {
        /*editBox.tick();
         *///?}
    }

    public static void setRenderTopAndBottom(AbstractSelectionList<?> list, boolean render) {
        //? if <1.20.2 {
        /*list.setRenderTopAndBottom(render);
         *///?}
    }


    // ------- CHAT -------

    public static void renderChat(ChatComponent chat,
                                  GuiGraphicsExtractor guiGraphics,
                                  int tickCount, int mouseX, int mouseY) {
        //? if >=26.1 {
        chat.extractRenderState(guiGraphics, Minecraft.getInstance().font, tickCount, mouseX, mouseY,
                ChatComponent.DisplayMode.BACKGROUND, false);
        //?} elif >=1.21.11 {
        /*chat.render(guiGraphics, Minecraft.getInstance().font, tickCount, mouseX, mouseY, false, false);
        *///?} elif >=1.20.5 {
        /*chat.render(guiGraphics, tickCount, mouseX, mouseY, false);
        *///?} else {
        /*chat.render(guiGraphics, tickCount, mouseX, mouseY);
        *///?}
    }

    public static void addChatMessage(ChatComponent chat, Component message) {
        //? if >=26.1 {
        chat.addClientSystemMessage(message);
        //?} else {
        /*chat.addMessage(message);
        *///?}
    }
}
