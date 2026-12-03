package com.cashmod;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Per-player cash balances, saved in the world folder (data/cashmod_balances.dat). */
public class CashState extends PersistentState {
    private static final PersistentState.Type<CashState> TYPE =
            new PersistentState.Type<>(CashState::new, CashState::fromNbt, null);

    private final Map<UUID, Long> balances = new HashMap<>();

    public static CashState get(MinecraftServer server) {
        PersistentStateManager mgr = server.getOverworld().getPersistentStateManager();
        return mgr.getOrCreate(TYPE, "cashmod_balances");
    }

    public long getBalance(UUID id) {
        return balances.getOrDefault(id, 0L);
    }

    public long add(UUID id, long amount) {
        long total = getBalance(id) + amount;
        balances.put(id, total);
        markDirty();
        return total;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound compound = new NbtCompound();
        balances.forEach((id, value) -> compound.putLong(id.toString(), value));
        nbt.put("balances", compound);
        return nbt;
    }

    public static CashState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        CashState state = new CashState();
        NbtCompound compound = nbt.getCompound("balances");
        for (String key : compound.getKeys()) {
            try {
                state.balances.put(UUID.fromString(key), compound.getLong(key));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return state;
    }
}
