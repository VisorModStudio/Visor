package org.vmstudio.visor.api.compatibility.multiversion;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [Camera]
 */
@Facade
public final class McCamera {
    private McCamera(){
    }

    public static Vec3 position(Camera camera) {
        //? if >=1.21.11 {
        return camera.position();
        //?} else {
        /*return camera.getPosition();
         *///?}
    }

    public static Entity entity(Camera camera) {
        //? if >=1.21.11 {
        return camera.entity();
        //?} else {
        /*return camera.getEntity();
         *///?}
    }
}
