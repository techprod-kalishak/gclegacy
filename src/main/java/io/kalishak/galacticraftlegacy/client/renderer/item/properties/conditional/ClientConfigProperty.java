package io.kalishak.galacticraftlegacy.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import io.kalishak.galacticraftlegacy.config.ClientConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record ClientConfigProperty() implements ConditionalItemModelProperty {
    public static final MapCodec<ClientConfigProperty> MAP_CODEC = MapCodec.unit(new ClientConfigProperty());
    public static final ClientConfigProperty ICONS_ROTATION = new ClientConfigProperty();

    @Override
    public @NonNull MapCodec<ClientConfigProperty> type() {
        return MAP_CODEC;
    }

    @Override
    public boolean get(@NonNull ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, @NonNull ItemDisplayContext displayContext) {
        return ClientConfig.ICONS_ROTATION.getAsBoolean();
    }
}
