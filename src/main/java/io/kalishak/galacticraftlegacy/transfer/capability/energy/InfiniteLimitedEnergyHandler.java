package io.kalishak.galacticraftlegacy.transfer.capability.energy;

import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.NonNull;

public class InfiniteLimitedEnergyHandler implements EnergyHandler {
    private final int maxExtraction;

    public InfiniteLimitedEnergyHandler(int maxExtraction) {
        this.maxExtraction = maxExtraction;
    }

    @Override
    public long getAmountAsLong() {
        return Long.MAX_VALUE;
    }

    @Override
    public long getCapacityAsLong() {
        return Long.MAX_VALUE;
    }

    @Override
    public int insert(int amount, @NonNull TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return 0;
    }

    @Override
    public int extract(int amount, @NonNull TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);

        return Math.min(this.maxExtraction, amount);
    }
}
