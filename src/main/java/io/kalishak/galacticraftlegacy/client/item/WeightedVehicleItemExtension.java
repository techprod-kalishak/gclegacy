package io.kalishak.galacticraftlegacy.client.item;

import io.kalishak.galacticraftlegacy.EnumExtensions;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public enum WeightedVehicleItemExtension implements IClientItemExtensions {
    INSTANCE;

    @Override
    public HumanoidModel.@Nullable ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
        return EnumExtensions.ARM_POSE_WEIGHTING.getValue();
    }
}
