package org.vmstudio.visor.api.compatibility.multiversion.world.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.20.5 {
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
//?}
//? if >=1.21.11 {
import net.minecraft.world.item.SwingAnimationType;
//?}

/**
 * Cross-version facade over [LivingEntity]
 */
@Facade
public final class McLivingEntity {
    private McLivingEntity(){
    }


    public static void setStepHeight(LivingEntity entity, float stepHeight){
        //? if >=1.20.5 {
        AttributeInstance instance = entity.getAttribute(Attributes.STEP_HEIGHT);
        if (instance != null) {
            instance.setBaseValue(stepHeight);
        }
        //?} else {
        /*entity.setMaxUpStep(stepHeight);
         *///?}
    }

    public static InteractionHand swingingArm(LivingEntity entity) {
        //? if >=26.3 {
        LivingEntity.SwingDescription swing = entity.getCurrentSwing();
        return swing == null ? InteractionHand.MAIN_HAND : swing.hand();
        //?} else {
        /*return entity.swingingArm;
         *///?}
    }

    public static float attackAnim(LivingEntity entity, float partialTicks) {
        //? if >=26.3 {
        return entity.getSwingAnimation(partialTicks);
        //?} else {
        /*return entity.getAttackAnim(partialTicks);
         *///?}
    }

    public static boolean isStabSwing(LivingEntity entity) {
        //? if >=26.3 {
        LivingEntity.SwingDescription swing = entity.getCurrentSwing();
        return swing != null && swing.animation().type() == SwingAnimationType.STAB;
        //?} elif >=1.21.11 {
        /*InteractionHand hand = entity.swingingArm;
        return hand != null && entity.getItemInHand(hand).getSwingAnimation().type() == SwingAnimationType.STAB;
        *///?} else {
        /*return false;
         *///?}
    }
}
