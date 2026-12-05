package io.kalishak.galacticraftlegacy.world.level.block.entity.machine;

public interface BubbleProvider {
    float getBubbleSize();

    void setBubbleVisibility(boolean isBubbleVisible);
    boolean isBubbleVisible();

    int getBubbleColor();
}
