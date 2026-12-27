package org.vmstudio.visor.api.compatibility.multiversion.world.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.21.2 {
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
//?} else {
/*import net.minecraft.world.entity.vehicle.Boat;
 *///?}

/**
 * Cross-version facade over [Entity]
 */
@Facade
public final class McEntity {
    private McEntity() {
    }

    public static void snapTo(Entity entity, Vec3 position) {
        //? if >=1.21.5 {
        entity.snapTo(position);
        //?} else {
        /*entity.moveTo(position);
        *///?}
    }

    public static void absSnapTo(Entity entity, double x, double y, double z, float yRot, float xRot) {
        //? if >=1.21.5 {
        entity.absSnapTo(x, y, z, yRot, xRot);
        //?} else {
        /*entity.absMoveTo(x, y, z, yRot, xRot);
        *///?}
    }

    public static double fallDistance(Entity entity) {
        return entity.fallDistance;
    }


    public static boolean isLocallyControlled(Entity entity) {
        //? if >=1.21.5 {
        return entity.isLocalInstanceAuthoritative();
        //?} else {
        /*return entity.isControlledByLocalInstance();
        *///?}
    }

    public static boolean isBoat(Entity entity) {
        //? if >=1.21.2 {
        return entity instanceof AbstractBoat;
        //?} else {
        /*return entity instanceof Boat;
         *///?}
    }
}
