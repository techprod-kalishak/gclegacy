package io.kalishak.galacticraftlegacy.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.fluids.FluidStack;

public interface MultiTankScreen extends MachineScreen {
    int TANK_WIDTH = 10;
    int TANK_HEIGHT = 28;

    default Bounds getTankBounds(int index) {
        return Bounds.ZERO;
    }

    @Override
    default void extractSprites(GuiGraphicsExtractor graphics, int leftOffset, int topOffset, int energyCapacity) {
        MachineScreen.super.extractSprites(graphics,leftOffset,topOffset,energyCapacity);

        for (int index = 0; index < getTankCount(); ++index) {
            FluidStack stack = getFluidStack(index);;

            if (stack.getAmount() > 0) {
                Bounds tankBounds = MachineScreen.offset(getTankBounds(index), leftOffset, topOffset);
                int length = Mth.ceil((float) stack.getAmount() / (float) getFluidCapacity(index) * tankBounds.y());
                Identifier sprite = getSpriteForFluid(stack);

                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, TANK_WIDTH, TANK_HEIGHT, 0, 0, tankBounds.x(), tankBounds.y(), TANK_WIDTH, TANK_HEIGHT - length);
            }
        }
    }

    static Identifier getSpriteForFluid(FluidStack stack) {
        Identifier fluidId = stack.typeHolder().key().identifier();

        return Identifier.fromNamespaceAndPath(
                fluidId.getNamespace(),
                "container/" + fluidId.getPath() + "_tank_bar"
        );
    }

    int getTankCount();
    FluidStack getFluidStack(int index);
    int getFluidCapacity(int index);

    default float getFluidProgress(int index) {
        int stored = getFluidStack(index).amount();

        return stored != 0 ? Math.clamp((float) stored / getFluidCapacity(index), 0.0F, 1.0F) : 0.0F;
    }
}
