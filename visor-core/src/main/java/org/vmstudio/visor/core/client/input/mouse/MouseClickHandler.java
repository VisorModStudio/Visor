package org.vmstudio.visor.core.client.input.mouse;

import com.mojang.blaze3d.platform.InputConstants;
import lombok.Setter;
import org.vmstudio.visor.api.client.ClientFeature;
import org.vmstudio.visor.api.client.gui.overlays.VROverlay;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.api.client.input.InputHelper;
import org.vmstudio.visor.api.client.input.MouseButtonType;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
import org.vmstudio.visor.api.server.VRServerSettings;
import org.vmstudio.visor.core.client.ClientContext;
import org.jetbrains.annotations.NotNull;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class MouseClickHandler {

    public final static MouseClickHandler LEFT_HANDLER = new MouseClickHandler(MouseButtonType.LEFT);

    public final static MouseClickHandler RIGHT_HANDLER = new MouseClickHandler(MouseButtonType.RIGHT);

    public final static MouseClickHandler MIDDLE_HANDLER = new MouseClickHandler(MouseButtonType.MIDDLE);

    private final MouseButtonType buttonType;

    private boolean mainHandPressed;
    private boolean offhandPressed;

    private boolean mainHandChanged;
    private boolean offhandChanged;

    private VROverlay previousFocus;
    private VROverlay pressedOverlay;
    private HandType pressedHand;
    private boolean wasPressedOverlay;
    private boolean ignoreSingleClick;

    private boolean gamePressed;

    // only used by left-click
    private final boolean isLeftClick;
    @Setter
    private boolean forcedMain, forcedOffhand;

    public MouseClickHandler(MouseButtonType buttonType) {
        this.buttonType = buttonType;
        this.isLeftClick = buttonType == MouseButtonType.LEFT;
    }

    public void updateState(@NotNull HandType handType,
                            boolean pressed,
                            boolean changed) {
        switch (handType) {
            case MAIN -> {
                mainHandPressed = pressed;
                mainHandChanged = changed;
            }
            case OFFHAND -> {
                offhandPressed = pressed;
                offhandChanged = changed;
            }
        }
    }

    public void preTick() {
        if (!ClientContext.visor.isFeatureEnabled(ClientFeature.INPUT_MOUSE)) {
            return;
        }

        VROverlay focusedOverlay = ClientContext.cursorHandler.getFocusedOverlay();

        // --- Cleanup Clicks ---
        if (focusedOverlay != null
                && previousFocus == null
                && McMinecraftClient.screen() == null
                && gamePressed
                && InputHelper.isMousePressed(buttonType)) {
            InputHelper.releaseMouse(buttonType);
        } else if (focusedOverlay == null
                && pressedOverlay != null
                && wasPressedOverlay) {
            releaseOverlay(pressedOverlay);
            wasPressedOverlay = false;
            pressedOverlay = null;
        } else if (focusedOverlay != null
                && pressedOverlay != null
                && focusedOverlay != pressedOverlay
                && wasPressedOverlay) {
            releaseOverlay(pressedOverlay);
            wasPressedOverlay = false;
            pressedOverlay = null;
        }
        previousFocus = focusedOverlay;

        // --- Cursor hand switching (left click only) ---
        if (isLeftClick) {
            processCursorUpdate();
        }
    }

    private void processCursorUpdate() {
        if (!ClientContext.cursorHandler.isAnyHandFocused()) {
            return;
        }

        HandType cursorHand = ClientContext.cursorHandler.getCursorHand();

        boolean offHandClicked = offhandPressed && offhandChanged;
        boolean mainClicked = mainHandPressed && mainHandChanged;
        if (offHandClicked && mainClicked) {
            return;
        }

        if (cursorHand != HandType.OFFHAND
                && offHandClicked
                && !mainHandPressed
                && !mainHandChanged) {

            if (!ClientContext.cursorHandler.isHandFocused(HandType.OFFHAND)) {
                return;
            }
            if (!ClientContext.cursorHandler.isTwoHandedCursor()) {
                ignoreSingleClick = true;
            }
            ClientContext.cursorHandler.setCursorHand(HandType.OFFHAND);
            ClientContext.cursorHandler.process();
            return;
        }

        if (cursorHand != HandType.MAIN
                && mainClicked
                && !offhandPressed
                && !offhandChanged) {

            if (!ClientContext.cursorHandler.isHandFocused(HandType.MAIN)) {
                return;
            }
            if (!ClientContext.cursorHandler.isTwoHandedCursor()) {
                ignoreSingleClick = true;
            }
            ClientContext.cursorHandler.setCursorHand(HandType.MAIN);
            ClientContext.cursorHandler.process();
        }
    }

    public void onPress(@NotNull HandType handType) {

        if (!ClientContext.visor.isFeatureEnabled(ClientFeature.INPUT_MOUSE)) {
            return;
        }

        if (ClientContext.cursorHandler.isCursorHandFocused()
                || McMinecraftClient.screen() != null
                || MC.player == null) {
            var activeHand = ClientContext.cursorHandler.getCursorHand();
            if (handType != activeHand && !takeOverCursor(handType)) {
                return;
            }
        }

        ClientContext.inputManager.triggerHapticPulseClick(handType);
        if (isLeftClick && ignoreSingleClick) {
            return;
        }
        process(handType);
    }


    private boolean takeOverCursor(@NotNull HandType handType) {
        var cursorHandler = ClientContext.cursorHandler;
        if (!isLeftClick
                || !cursorHandler.isTwoHandedCursor()
                || !cursorHandler.isHandFocused(handType)) {
            return false;
        }
        if (wasPressedOverlay) {
            if (pressedOverlay.isBeingDragged() || pressedOverlay.isBeingResized()) {
                return false;
            }
            releaseOverlay(pressedOverlay);
        }
        cursorHandler.setCursorHand(handType);
        cursorHandler.process();
        return true;
    }

    public void onRelease(@NotNull HandType handType) {
        if (isLeftClick && ignoreSingleClick) {
            ignoreSingleClick = false;
            if (!gamePressed && !wasPressedOverlay) {
                return;
            }
        }

        if (wasPressedOverlay && handType == pressedHand) {
            VROverlay target = pressedOverlay;
            if (target == null) {
                target = ClientContext.cursorHandler.getFocusedOverlay();
            }
            if (target != null) {
                releaseOverlay(target);
            }
            wasPressedOverlay = false;
            pressedOverlay = null;
        }

        if (gamePressed) {
            InputHelper.releaseMouse(buttonType);
            gamePressed = false;
        }
    }

    public void releaseLostHand() {
        if (wasPressedOverlay
                && !ClientContext.rawPoseHandler.getControllerData(pressedHand).isTracking()) {
            onRelease(pressedHand);
        }
    }

    public void onClear() {
        InputHelper.releaseMouse(buttonType);
        if (pressedOverlay != null && wasPressedOverlay) {
            releaseOverlay(pressedOverlay);
        }
        previousFocus = null;
        pressedOverlay = null;
        wasPressedOverlay = false;
        ignoreSingleClick = false;
        gamePressed = false;
    }

    private void process(@NotNull HandType handType) {
        VROverlay focusedOverlay = ClientContext.cursorHandler.getFocusedOverlay();

        if (focusedOverlay != null) {
            processOverlay(handType, focusedOverlay);
            return;
        }
        if (McMinecraftClient.screen() != null) {
            processScreen();
            return;
        }
        if (MC.player != null) {
            processGame(handType);
        }
    }

    private void processOverlay(HandType handType, VROverlay overlay) {
        int button = buttonType.getId();
        McGuiInput.trackDoubleClick(overlay, button, doubleClick -> overlay.mcMouseClicked(
                overlay.getMouseX(), overlay.getMouseY(),
                button, McGuiInput.currentModifiers(), doubleClick
        ));
        if (overlay instanceof VROverlayScreen overlayScreen) {
            overlayScreen.startDragMouse(button);
        }
        wasPressedOverlay = true;
        pressedOverlay = overlay;
        pressedHand = handType;
    }

    private void releaseOverlay(@NotNull VROverlay overlay) {
        overlay.mcMouseReleased(
                overlay.getMouseX(), overlay.getMouseY(),
                buttonType.getId(), McGuiInput.currentModifiers()
        );
        if (overlay instanceof VROverlayScreen overlayScreen) {
            overlayScreen.finishDragMouse(buttonType.getId());
        }
    }

    private void processScreen() {
        if (!isLeftClick) {
            return;
        }
        if (MC.level != null) {
            //clicked outside of overlay screen, close the screen
            InputHelper.pressKey(InputConstants.KEY_ESCAPE);
            InputHelper.releaseKey(InputConstants.KEY_ESCAPE);
        }
    }

    private void processGame(@NotNull HandType handType) {
        // switch active hand if only one hand is pressed
        if (mainHandPressed != offhandPressed) {
            boolean forced = (forcedMain && mainHandPressed)
                    || (forcedOffhand && offhandPressed);
            if (VRServerSettings.isTwoHandedVR()) {
                ClientContext.localPlayer.setActiveHand(handType);
            } else if (handType == HandType.OFFHAND && !forced) {
                //two-handed mode disabled, offhand clicks do nothing
                // (even while the offhand is active when its item is in use)
                return;
            }
        }
        InputHelper.pressMouse(buttonType);
        gamePressed = true;
    }
}