package com.cashmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class CashMod implements ModInitializer {
    public static final String MODID = "cashmod";

    public static final EntityType<CashEntity> CASH_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MODID, "cash"),
            EntityType.Builder.<CashEntity>create(CashEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6f, 0.6f)
                    .maxTrackingRange(8)
                    .makeFireImmune()
                    .build("cash"));

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(CashSyncPayload.ID, CashSyncPayload.CODEC);

        // Send saved balance when a player joins.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            sync(player, CashState.get(server).getBalance(player.getUuid()));
        });

        // Hostile mobs killed by a player drop a cash bundle.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof HostileEntity
                    && source.getAttacker() instanceof ServerPlayerEntity
                    && entity.getWorld() instanceof ServerWorld world) {
                int value = 5 + world.random.nextInt(21); // 5-25
                spawnCash(world, entity.getPos().add(0, 0.5, 0), value);
            }
        });

        // /cash spawn <amount>  (ops only) - drops a bundle in front of you for testing.
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("cash")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.literal("spawn")
                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(ctx -> {
                                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            Vec3d pos = p.getPos()
                                                    .add(p.getRotationVec(1.0f).multiply(3, 0, 3).multiply(1, 0, 1))
                                                    .add(0, 0.5, 0);
                                            spawnCash(p.getServerWorld(), pos, amount);
                                            return 1;
                                        })))));
    }

    public static void spawnCash(ServerWorld world, Vec3d pos, int value) {
        CashEntity cash = new CashEntity(CASH_ENTITY, world);
        cash.setPosition(pos.x, pos.y, pos.z);
        cash.setValue(value);
        world.spawnEntity(cash);
    }

    public static void addCash(ServerPlayerEntity player, long amount) {
        long total = CashState.get(player.getServer()).add(player.getUuid(), amount);
        sync(player, total);
        player.getServerWorld().playSound(null, player.getBlockPos(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.3f, 1.6f);
    }

    private static void sync(ServerPlayerEntity player, long total) {
        ServerPlayNetworking.send(player, new CashSyncPayload(total));
    }
}
