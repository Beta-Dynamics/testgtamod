package com.cashmod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

/** A floating bundle of cash. Collected automatically when a player gets close. */
public class CashEntity extends Entity {
    private static final TrackedData<Integer> VALUE =
            DataTracker.registerData(CashEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private static final double PICKUP_RANGE = 1.6;
    private static final int PICKUP_DELAY = 10;
    private static final int LIFETIME = 12000; // 10 minutes

    public CashEntity(EntityType<? extends CashEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.setInvulnerable(true);
    }

    public void setValue(int value) {
        this.dataTracker.set(VALUE, value);
    }

    public int getValue() {
        return this.dataTracker.get(VALUE);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(VALUE, 10);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        if (this.age > LIFETIME) {
            this.discard();
            return;
        }
        if (this.age < PICKUP_DELAY) return;

        PlayerEntity player = this.getWorld().getClosestPlayer(
                this.getX(), this.getY() + 0.3, this.getZ(), PICKUP_RANGE, false);
        if (player instanceof ServerPlayerEntity serverPlayer && serverPlayer.isAlive()) {
            CashMod.addCash(serverPlayer, getValue());
            this.discard();
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        setValue(nbt.getInt("Value"));
        this.age = nbt.getInt("CashAge");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("Value", getValue());
        nbt.putInt("CashAge", this.age);
    }
}
