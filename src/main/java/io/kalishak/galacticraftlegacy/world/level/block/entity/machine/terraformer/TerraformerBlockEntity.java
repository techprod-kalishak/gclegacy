package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer;

import io.kalishak.galacticraftlegacy.world.inventory.machine.TerraformerMenu;
import io.kalishak.galacticraftlegacy.world.level.block.EarthTurnableBlock;
import io.kalishak.galacticraftlegacy.world.level.block.entity.GalacticraftBlockEntityTypes;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.AbstractFluidMachineBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.BubbleProvider;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.ToggledMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class TerraformerBlockEntity extends AbstractFluidMachineBlockEntity implements ToggledMachine, BubbleProvider {
    public static final Properties PROPERTIES = Properties.of()
            .energyExtractionRate(30)
            .inventorySize(14)
            .batterySlotIndex(1)
            .tankCapacity(2000);
    public static final double MAX_BUBBLE_SIZE = 15.0D;
    public static final int SLOT_FLUID_CONTAINER = 0;
    public static final int SLOT_BATTERY = 1;
    public static final int SLOT_BONEMEAL_START = 2;
    public static final int SLOT_BONEMEAL_END = 5;
    public static final int SLOT_SAPLING_START = 6;
    public static final int SLOT_SAPLING_END = 9;
    public static final int SLOT_SEEDS_START = 10;
    public static final int SLOT_SEEDS_END = 13;
    private boolean isActive;
    private boolean wasActive;
    private final List<BlockPos> terraformableBlocks = new ArrayList<>();
    private final List<BlockPos> placedGrassBlocksPositions = new ArrayList<>();
    private final List<BlockPos> grownTreesPositions = new ArrayList<>();
    private boolean areTreesDisabled;
    private boolean isGrassDisabled;
    private boolean isBubbleVisible = true;
    private float bubbleSize = 6;
    private int[] useCount = new int[2];

    public TerraformerBlockEntity(BlockPos pos, BlockState blockState) {
        super(GalacticraftBlockEntityTypes.TERRAFORMER.get(), pos, blockState);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        registerEnergyCapability(GalacticraftBlockEntityTypes.TERRAFORMER.get(), event);
        registerFluidCapability(GalacticraftBlockEntityTypes.TERRAFORMER.get(), event);
        registerItemCapability(GalacticraftBlockEntityTypes.TERRAFORMER.get(), event);
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState ignored, TerraformerBlockEntity entity) {
        extractBattery(entity);

        FluidResource waterInTank = entity.tanks.getResource(0);

        if (!waterInTank.isEmpty()) {
            entity.isActive = entity.bubbleSize == MAX_BUBBLE_SIZE && entity.hasEnergyToOperate() && !entity.getBonemeal().isEmpty();
        }

        if (entity.isActive != entity.wasActive) { // && entity.ticks % 60 == 0
            entity.terraformableBlocks.clear();
            entity.placedGrassBlocksPositions.clear();

            if (entity.isActive) {
                int bubbleSize = (int) Math.ceil(entity.bubbleSize);
                double bubbleSizeSq = entity.bubbleSize;
                bubbleSizeSq *= bubbleSizeSq;
                boolean doGrass = !entity.isGrassDisabled && !entity.getSeed().isEmpty();
                boolean doTrees = !entity.areTreesDisabled && !entity.getSapling().isEmpty();

                for (int x = pos.getX() - bubbleSize; x < pos.getX() + bubbleSize; x++) {
                    for (int y = pos.getY() - bubbleSize; y < pos.getY() + bubbleSize; y++) {
                        for (int z = pos.getZ() - bubbleSize; z < pos.getZ() + bubbleSize; z++) {
                            BlockPos otherPos = new BlockPos(x, y, z);
                            BlockState otherBlock = level.getBlockState(pos);

                            if (!(otherBlock.isAir() && entity.getDistanceFromServer(x, y, z) < bubbleSizeSq)) {
                                if (doGrass && EarthTurnableBlock.getTerraformedBlock(level, otherPos, otherBlock, level.getRandom()) != null) {
                                    entity.terraformableBlocks.add(new BlockPos(x, y, z));
                                } else if (doTrees) {
                                    BlockState otherBlockAbove = level.getBlockState(otherPos.above());

                                    if (otherBlockAbove.is(Blocks.GRASS_BLOCK) && otherBlockAbove.isAir()) {
                                        entity.placedGrassBlocksPositions.add(new BlockPos(x, y, z));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!entity.terraformableBlocks.isEmpty()) {  // && entity.ticks % 15 == 0
            ArrayList<BlockPos> blockToChange = new ArrayList<>(entity.terraformableBlocks);

            int randomIndex = level.getRandom().nextInt(entity.terraformableBlocks.size());
            BlockPos vec = blockToChange.get(randomIndex);
            BlockState terraformedState = EarthTurnableBlock.getTerraformedBlock(level, vec, level.getBlockState(vec), level.getRandom());

            if (terraformedState != null) {
                if (terraformedState.is(Blocks.GRASS_BLOCK)) {
                    entity.useCount[0]++;
                    try (Transaction tx = Transaction.open(null)) {
                        if (entity.tanks.extract(FluidResource.of(Fluids.WATER), 1, tx) > 0) {
                            level.setBlockAndUpdate(vec, terraformedState);
                            tx.commit();
                        }
                    }

                    entity.checkUsage(1);
                } else if (terraformedState.is(Blocks.WATER) && level.getFluidState(vec).getValue(FlowingFluid.LEVEL) < 7) {
                    level.setBlockAndUpdate(vec, terraformedState);
                    entity.checkUsage(2);
                } else {
                    level.setBlockAndUpdate(vec, terraformedState);
                }
            }

            entity.terraformableBlocks.remove(randomIndex);
        }

        if (!entity.areTreesDisabled && !entity.placedGrassBlocksPositions.isEmpty()) { // && entity.ticks % 50 == 0
            int randomIndex = level.getRandom().nextInt(entity.placedGrassBlocksPositions.size());
            BlockPos vecGrass = entity.placedGrassBlocksPositions.get(randomIndex);

            if (level.getBlockState(vecGrass).is(Blocks.GRASS_BLOCK)) {
                BlockPos vecSapling = vecGrass.above();
                ItemStack sapling = entity.getSapling();
                boolean skipSaplingPlacement = false;

                for (BlockPos testVec : entity.placedGrassBlocksPositions) {
                    if (testVec.distSqr(vecSapling) < 9) {
                        skipSaplingPlacement = true;
                        break;
                    }
                }

                boolean canRun = false;

                try (Transaction tx = Transaction.open(null)) {
                    if (entity.tanks.extract(FluidResource.of(Fluids.WATER), 50, tx) > 0) {
                        canRun = true;
                        tx.commit();
                    }
                }

                if (canRun) {
                    if (!skipSaplingPlacement && sapling.getItem() instanceof BlockItem) {
                        Block block = ((BlockItem) sapling.getItem()).getBlock();

                        level.setBlockAndUpdate(vecSapling, block.defaultBlockState());

                        if (block instanceof SaplingBlock saplingBlock) {
                            if (level.getLightEmission(vecSapling) >= 9)
                            {
                                saplingBlock.advanceTree(level, vecSapling, level.getBlockState(vecSapling), level.getRandom());
                                entity.grownTreesPositions.add(new BlockPos(vecSapling.getX(), vecSapling.getY(), vecSapling.getZ()));
                            }
                        }
//                        else if (block instanceof BushBlock vegetationBlock) {
//                            if (level.getLightEmission(vecSapling) >= 5) {
//                                for (int j = 0; j < 12; j++) {
//                                    if (level.getBlockState(vecSapling).is(block)) {
//                                        vegetationBlock.updateTick(level, vecSapling, level.getBlockState(vecSapling), level.getRandom());
//                                    } else {
//                                        entity.grownTreesPositions.add(new BlockPos(vecSapling.getX(), vecSapling.getY(), vecSapling.getZ()));
//                                        break;
//                                    }
//                                }
//                            }
//                        }

                        entity.useCount[1]++;
                        entity.checkUsage(0);
                    }
                }
            }

            entity.placedGrassBlocksPositions.remove(randomIndex);
        }

        if (entity.hasEnergyToOperate() && (!entity.isGrassDisabled || !entity.areTreesDisabled)) {
            entity.bubbleSize = (float) Math.clamp(entity.bubbleSize + 0.1F, 0, MAX_BUBBLE_SIZE);
        } else {
            entity.bubbleSize = (float) Math.clamp(entity.bubbleSize - 0.1F, 0, MAX_BUBBLE_SIZE);
        }

        entity.wasActive = entity.isActive;
    }

    public double getDistanceFromServer(double x, double y, double z) {
        double xd = this.worldPosition.getX() + 0.5D - x;
        double yd = this.worldPosition.getY() + 0.5D - y;
        double zd = this.worldPosition.getZ() + 0.5D - z;

        return xd * xd + yd * yd + zd * zd;
    }

    private void checkUsage(int type) {
        ItemStack stack;
        boolean shouldCommit = false;

        try (Transaction tx = Transaction.open(null)) {
            if ((this.useCount[0] + this.useCount[1]) % 4 == 0) {
                stack = getBonemeal();

                if (!stack.isEmpty()) {
                    shouldCommit = this.items.extract(ItemResource.of(stack), 1, tx) > 0;
                }
            }

            switch (type) {
                case 0 -> {
                    ItemResource sapling = ResourceHandlerUtil.findExtractableResource(this.items, item -> item.is(ItemTags.SAPLINGS), tx);

                    if (sapling != null && !sapling.isEmpty()) {
                        shouldCommit &= this.items.extract(sapling, 1, tx) > 0;
                    }
                }

                case 1 -> {
                    if (this.useCount[0] % 4 == 0) {
                        stack = getSeed();

                        if (!stack.isEmpty()) {
                            shouldCommit &= this.items.extract(ItemResource.of(stack), 1, tx) > 0;
                        }
                    }
                }
                case 2 -> shouldCommit &= this.tanks.extract(FluidResource.of(Fluids.WATER), 50, tx) == 50;
            }

            if (shouldCommit) {
                tx.commit();
            }
        }
    }

    private ItemStack getResource(Predicate<ItemResource> predicate) {
        ItemResource resource;
        int index = -1;

        try (Transaction tx = Transaction.open(null)) {
            resource = ResourceHandlerUtil.findExtractableResource(this.items, predicate, tx);

            if (resource != null) {
                index = ResourceHandlerUtil.indexOf(this.items, resource);
            }
        }

        return index >= 0 ? resource.toStack(this.items.getAmountAsInt(index)) : ItemStack.EMPTY;
    }

    private ItemStack getBonemeal() {
        return getResource(resource -> resource.is(Tags.Items.FERTILIZERS));
    }

    private ItemStack getSapling() {
        return getResource(resource -> resource.is(ItemTags.SAPLINGS));
    }

    private ItemStack getSeed() {
        return getResource(resource -> resource.is(Items.WHEAT_SEEDS));
    }

    @Override
    public boolean isFluidValid(FluidStack fluidStack) {
        return fluidStack.is(FluidTags.WATER);
    }

    @Override
    public boolean isDisabled() {
        return this.areTreesDisabled && this.isGrassDisabled;
    }

    @Override
    public void toggleGeneration() {

    }

    public boolean isGrassDisabled() {
        return this.isGrassDisabled;
    }

    public void setGrassDisabled(boolean isGrassDisabled) {
        this.isGrassDisabled = isGrassDisabled;
    }

    public boolean areTreesDisabled() {
        return this.areTreesDisabled;
    }

    public void setTreesDisabled(boolean areTreesDisabled) {
        this.areTreesDisabled = areTreesDisabled;
    }

    @Override
    public float getBubbleSize() {
        return this.bubbleSize;
    }

    @Override
    public void setBubbleVisibility(boolean isBubbleVisible) {
        this.isBubbleVisible = isBubbleVisible;
    }

    @Override
    public boolean isBubbleVisible() {
        return this.isBubbleVisible && this.bubbleSize > 0.0F;
    }

    @Override
    public int getBubbleColor() {
        return ARGB.colorFromFloat(0.0F, 0.125F, 0.5F, 0.125F);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory) {
        return new TerraformerMenu(containerId, inventory, this);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putFloat("BubbleSize", this.bubbleSize);
        output.putIntArray("UseCount", this.useCount);
        output.putBoolean("IsGrassDisabled", this.isGrassDisabled);
        output.putBoolean("AreTreesDisabled", this.areTreesDisabled);
        output.putBoolean("IsBubbleVisible", this.isBubbleVisible);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.bubbleSize = input.getFloatOr("BubbleSize", 6.0F);
        this.useCount = input.getIntArray("UseCount").orElse(new int[2]);
        this.isGrassDisabled = input.getBooleanOr("IsGrassDisabled", false);
        this.areTreesDisabled = input.getBooleanOr("AreTreesDisabled", false);
        this.isBubbleVisible = input.getBooleanOr("IsBubbleVisible", true);
    }

    @Override
    public Properties getProperties() {
        return PROPERTIES;
    }
}
