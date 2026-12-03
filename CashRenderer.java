package com.cashmod;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/** Draws the cash bundle as two crossed, spinning, bobbing, fullbright quads. */
public class CashRenderer extends EntityRenderer<CashEntity> {
    private static final Identifier TEXTURE = Identifier.of(CashMod.MODID, "textures/entity/cash.png");
    private static final float HALF = 0.32f;

    public CashRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.2f;
    }

    @Override
    public void render(CashEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        float t = entity.age + tickDelta;
        float bob = 0.4f + MathHelper.sin(t * 0.1f) * 0.08f;

        matrices.push();
        matrices.translate(0.0, bob, 0.0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 4.0f));

        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        int fullBright = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        quad(vc, matrices, fullBright);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0f));
        quad(vc, matrices, fullBright);

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private static void quad(VertexConsumer vc, MatrixStack matrices, int light) {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f m = entry.getPositionMatrix();
        vertex(vc, entry, m, -HALF, -HALF, 0f, 1f, light);
        vertex(vc, entry, m, HALF, -HALF, 1f, 1f, light);
        vertex(vc, entry, m, HALF, HALF, 1f, 0f, light);
        vertex(vc, entry, m, -HALF, HALF, 0f, 0f, light);
    }

    private static void vertex(VertexConsumer vc, MatrixStack.Entry entry, Matrix4f m,
                               float x, float y, float u, float v, int light) {
        vc.vertex(m, x, y, 0f)
                .color(255, 255, 255, 255)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(entry, 0f, 1f, 0f);
    }

    @Override
    public Identifier getTexture(CashEntity entity) {
        return TEXTURE;
    }
}
