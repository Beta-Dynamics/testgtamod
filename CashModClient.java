package com.cashmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

public class CashModClient implements ClientModInitializer {
    private static long balance = 0;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(CashMod.CASH_ENTITY, CashRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(CashSyncPayload.ID,
                (payload, context) -> balance = payload.amount());

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> balance = 0);

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            String text = "$" + balance;
            int width = mc.textRenderer.getWidth(text);
            ctx.drawTextWithShadow(mc.textRenderer, text, ctx.getScaledWindowWidth() - width - 6, 6, 0x55FF55);
        });
    }
}
