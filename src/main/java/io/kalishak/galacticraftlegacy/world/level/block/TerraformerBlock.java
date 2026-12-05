package io.kalishak.galacticraftlegacy.world.level.block;

import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.machine.electric.AbstractMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class TerraformerBlock extends AbstractMachineBlock {
    public TerraformerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new TerraformerBlockEntity(worldPosition, blockState);
    }

    @Override
    protected void onMenuOpened(BlockEntity entity, Level level, BlockPos pos, BlockState state, RegistryFriendlyByteBuf data) {
        super.onMenuOpened(entity, level, pos, state, data);

        ResourceHandler<FluidResource> fluidResourceHandler = level.getCapability(Capabilities.Fluid.BLOCK, pos, state, entity, null);
        if (fluidResourceHandler != null) {
            entity.setData(GalacticraftAttachments.SYNC_SINGLE_FLUID, FluidUtil.getStack(fluidResourceHandler, 0));
        }
    }

    //    @Override
//    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
//        return level instanceof ServerLevel serverLevel
//                ? createTickerHelper(type, GalacticraftBlockEntityTypes.TERRAFORMER.get(), (_, pos, state, blockEntity) -> TerraformerBlockEntity.serverTick(serverLevel, pos, state, blockEntity))
//                : null;
//    }
}
