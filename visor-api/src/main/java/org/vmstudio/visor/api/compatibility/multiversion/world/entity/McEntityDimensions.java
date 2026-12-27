package org.vmstudio.visor.api.compatibility.multiversion.world.entity;

import net.minecraft.world.entity.EntityDimensions;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;


/**
 * Cross-version facade over [EntityDimensions]
 */
@Facade
public final class McEntityDimensions {
    private McEntityDimensions(){
    }

    public static float width(EntityDimensions self){
        //? if >=1.20.5 {
        return self.width();
        //?} else {
        /*return self.width;
         *///?}
    }

    public static float height(EntityDimensions self){
        //? if >=1.20.5 {
        return self.height();
        //?} else {
        /*return self.height;
         *///?}
    }

    public static float eyeHeight(EntityDimensions self){
        //? if >=1.20.5 {
        return self.eyeHeight();
        //?} else {
        /*return self.height * 0.85F;
         *///?}
    }

    public static boolean fixed(EntityDimensions self){
        //? if >=1.20.5 {
        return self.fixed();
        //?} else {
        /*return self.fixed;
         *///?}
    }
}
