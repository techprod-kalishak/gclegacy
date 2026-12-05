package io.kalishak.galacticraftlegacy.data.datamap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;

public record Terraformable(BlockState terraformedState) {
    public static final Codec<Terraformable> TERRAFORMABLE_CODEC = BlockState.CODEC.xmap(Terraformable::new, Terraformable::terraformedState);
    public static final Codec<Terraformable> CODEC = Codec.withAlternative(RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("terraformed_state").forGetter(Terraformable::terraformedState)
    ).apply(i, Terraformable::new)), TERRAFORMABLE_CODEC);
}
