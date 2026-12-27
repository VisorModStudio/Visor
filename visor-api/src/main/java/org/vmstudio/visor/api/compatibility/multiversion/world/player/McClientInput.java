package org.vmstudio.visor.api.compatibility.multiversion.world.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [ClientInput / Input]
 */
@Facade
public class McClientInput {
    private McClientInput() {
        throw new UnsupportedOperationException("This is an utility class and cannot be instantiated");
    }

    @Nullable
    public static ClientInput getClientInput() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? null : player.input;
    }

    // ------- READ -------
    public static float getLeftMoveVector(ClientInput self) {
        //? if >=1.21.5 {
        return self.getMoveVector().x;
        //?} else {
        /*return self.leftImpulse;
         *///?}
    }

    public static float getForwardMoveVector(ClientInput self) {
        //? if >=1.21.5 {
        return self.getMoveVector().y;
        //?} else {
        /*return self.forwardImpulse;
         *///?}
    }

    public static boolean isForwardPressed(ClientInput self) {
        //? if >=1.21.2 {
        return self.keyPresses.forward();
        //?} else {
        /*return self.up;
         *///?}
    }

    public static boolean isBackwardPressed(ClientInput self) {
        //? if >=1.21.2 {
        return self.keyPresses.backward();
        //?} else {
        /*return self.down;
         *///?}
    }

    public static boolean isLeftPressed(ClientInput self) {
        //? if >=1.21.2 {
        return self.keyPresses.left();
        //?} else {
        /*return self.left;
         *///?}
    }

    public static boolean isRightPressed(ClientInput self) {
        //? if >=1.21.2 {
        return self.keyPresses.right();
        //?} else {
        /*return self.right;
         *///?}
    }

    public static boolean isJumpPressed(ClientInput self) {
        //? if >=1.21.2 {
        return self.keyPresses.jump();
        //?} else {
        /*return self.jumping;
         *///?}
    }

    public static boolean isShiftPressed(ClientInput self) {
        //? if >=1.21.2 {
        return self.keyPresses.shift();
        //?} else {
        /*return self.shiftKeyDown;
         *///?}
    }

    // ------- WRITE -------
    public static void setForward(ClientInput self, boolean forward) {
        //? if >=1.21.2 {
        var keys = self.keyPresses;
        self.keyPresses = new net.minecraft.world.entity.player.Input(
                forward, keys.backward(), keys.left(), keys.right(), keys.jump(), keys.shift(), keys.sprint());
        //?} else {
        /*self.up = forward;
         *///?}
    }

    public static void setBackward(ClientInput self, boolean backward) {
        //? if >=1.21.2 {
        var keys = self.keyPresses;
        self.keyPresses = new net.minecraft.world.entity.player.Input(
                keys.forward(), backward, keys.left(), keys.right(), keys.jump(), keys.shift(), keys.sprint());
        //?} else {
        /*self.down = backward;
         *///?}
    }

    public static void setLeft(ClientInput self, boolean left) {
        //? if >=1.21.2 {
        var keys = self.keyPresses;
        self.keyPresses = new net.minecraft.world.entity.player.Input(
                keys.forward(), keys.backward(), left, keys.right(), keys.jump(), keys.shift(), keys.sprint());
        //?} else {
        /*self.left = left;
         *///?}
    }

    public static void setRight(ClientInput self, boolean right) {
        //? if >=1.21.2 {
        var keys = self.keyPresses;
        self.keyPresses = new net.minecraft.world.entity.player.Input(
                keys.forward(), keys.backward(), keys.left(), right, keys.jump(), keys.shift(), keys.sprint());
        //?} else {
        /*self.right = right;
         *///?}
    }

    public static void setJump(ClientInput self, boolean jump) {
        //? if >=1.21.2 {
        var keys = self.keyPresses;
        self.keyPresses = new net.minecraft.world.entity.player.Input(
                keys.forward(), keys.backward(), keys.left(), keys.right(), jump, keys.shift(), keys.sprint());
        //?} else {
        /*self.jumping = jump;
         *///?}
    }

    public static void setShift(ClientInput self, boolean shift) {
        //? if >=1.21.2 {
        var keys = self.keyPresses;
        self.keyPresses = new net.minecraft.world.entity.player.Input(
                keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), shift, keys.sprint());
        //?} else {
        /*self.shiftKeyDown = shift;
         *///?}
    }

    public static void makeJump(ClientInput self) {
        //? if >=1.21.2 {
        self.makeJump();
        //?} else {
        /*self.jumping = true;
         *///?}
    }

    public static void setMoveVector(ClientInput self, float left, float forward) {
        setMoveVector(self, new Vec2(left, forward));
    }
    public static void setMoveVector(ClientInput self, Vec2 moveVector) {
        //? if >=1.21.5 {
        self.moveVector = moveVector;
        //?} else {
        /*self.leftImpulse = moveVector.x;
        self.forwardImpulse = moveVector.y;
        *///?}
    }
}
