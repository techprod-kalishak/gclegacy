package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.status;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MachineStatusRegistry {
    private static final DeferredRegister<MachineStatusType> REGISTRY = DeferredRegister.create(GalacticraftRegistries.Keys.MACHINE_STATUS_TYPE, Galacticraft.MODID);

    public static final DeferredHolder<MachineStatusType, MachineStatusType> IDLE = REGISTRY.register("default", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> GENERATING = REGISTRY.register("generating", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> COLLECTING = REGISTRY.register("collecting", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> NOT_ENOUGH_POWER = REGISTRY.register("not_enough_power", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> NOT_ENOUGH_OXYGEN = REGISTRY.register("not_enough_oxygen", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> EMPTY_TANK = REGISTRY.register("empty_tank", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> NEEDS_REDSTONE_SIGNAL = REGISTRY.register("needs_redstone_signal", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> BLOCKED = REGISTRY.register("blocked", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> SUN_NOT_VISIBLE = REGISTRY.register("sun_not_visible", MachineStatusType::new);
    public static final DeferredHolder<MachineStatusType, MachineStatusType> DISABLED = REGISTRY.register("disabled", MachineStatusType::new);

    public static void init(IEventBus bus) {
        REGISTRY.register(bus);
    }
}
