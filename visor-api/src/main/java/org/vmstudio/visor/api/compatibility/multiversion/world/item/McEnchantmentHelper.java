package org.vmstudio.visor.api.compatibility.multiversion.world.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over the [EnchantmentHelper]
 */
@Facade
public final class McEnchantmentHelper {
    private McEnchantmentHelper(){
    }

    public static float riptideStrength(ItemStack stack, LivingEntity user) {
        //? if >=1.21 {
        return EnchantmentHelper.getTridentSpinAttackStrength(stack, user);
        //?} else {
        /*return EnchantmentHelper.getRiptide(stack);
         *///?}
    }
}
