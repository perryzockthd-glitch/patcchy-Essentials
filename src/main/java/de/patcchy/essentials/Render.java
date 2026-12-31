package de.patcchy.essentials;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.state.OutlineRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class Render {
    static void ghosts(WorldRenderContext ctx) {
        if (Effects.GHOSTS.isEmpty() && Effects.WAVES.isEmpty()) return;
        Config c = Config.get;
        Vec3d cam = ctx.worldState().cameraRenderState.pos;
        MatrixStack m = ctx.matrices();
        VertexConsumer out = ctx.consumers().getBuffer(RenderLayers.linesTranslucent());
        int color = 0xFF000000 | Config.rgb(c.outlineHue, c.outlineSat);
        float w = c.outlineWidth;

        waves(m, out, cam);

        for (Effects.Ghost g : Effects.GHOSTS) {
            m.push();
            m.translate(g.pos.x - cam.x, g.pos.y - cam.y, g.pos.z - cam.z);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-g.bodyYaw));
            float s = 0.9375f / 16f;
            m.scale(s, s, s); // ab hier in Modell-Pixeln

            float walk = g.limbPos * 0.6662f, amp = Math.min(g.limbAmp, 1f);
            float right = (float) Math.cos(walk + Math.PI) * amp - (float) Math.sin(g.swing * Math.PI) * 1.2f;
            float left = (float) Math.cos(walk) * amp;
            if (g.using) right -= 0.9f;
            float drop = g.sneaking ? 3 : 0;

            part(m, out, 0, 24 - drop, 0, (float) Math.toRadians(g.headYaw - g.bodyYaw), (float) Math.toRadians(g.pitch), -4, 0, -4, 4, 8, 4, color, w);
            part(m, out, 0, 24 - drop, 0, 0, g.sneaking ? -0.4f : 0, -4, -12, -2, 4, 0, 2, color, w);
            part(m, out, -6, 22 - drop, 0, 0, right, -2, -10, -2, 2, 2, 2, color, w);
            part(m, out, 6, 22 - drop, 0, 0, left, -2, -10, -2, 2, 2, 2, color, w);
            part(m, out, -2, 12 - drop, 0, 0, (float) Math.cos(walk) * 1.4f * amp, -2, -12 + drop, -2, 2, 0, 2, color, w);
            part(m, out, 2, 12 - drop, 0, 0, (float) Math.cos(walk + Math.PI) * 1.4f * amp, -2, -12 + drop, -2, 2, 0, 2, color, w);
            m.pop();
        }
    }

    private static void waves(MatrixStack m, VertexConsumer out, Vec3d cam) {
        Config c = Config.get;
        for (Effects.Wave wave : Effects.WAVES) {
            float t = Math.min(1f, (System.currentTimeMillis() - wave.start()) / 600f);
            int color = ((int) (255 * (1 - t * 0.8f)) << 24) | Config.rgb(c.mazeHue, c.mazeSat);
            float r = 0.3f + (1 - (1 - t) * (1 - t)) * wave.radius();
            m.push();
            m.translate(wave.pos().x - cam.x, wave.pos().y - cam.y, wave.pos().z - cam.z);
            ring(m, out, r, 0.1f, color, 7);
            ring(m, out, r * 0.7f, 0.15f, color, 4);
            ring(m, out, r * 0.4f, 0.2f + t * 2f, color, 3);
            for (int i = 0; i < 12; i++) { // Funken am Rand
                float a = (float) (i * Math.PI / 6);
                float x = (float) Math.cos(a) * r, z = (float) Math.sin(a) * r;
                line(m, out, x, 0.1f, z, x * 1.15f, 0.1f + (1 - t), z * 1.15f, color, 4);
            }
            m.pop();
        }
    }

    private static void ring(MatrixStack m, VertexConsumer out, float r, float y, int color, float w) {
        for (int i = 0; i < 40; i++) {
            float a = (float) (i * Math.PI / 20), b = (float) ((i + 1) * Math.PI / 20);
            line(m, out, (float) Math.cos(a) * r, y, (float) Math.sin(a) * r,
                    (float) Math.cos(b) * r, y, (float) Math.sin(b) * r, color, w);
        }
    }

    private static void part(MatrixStack m, VertexConsumer out, float px, float py, float pz, float yaw, float pitch,
                             float x1, float y1, float z1, float x2, float y2, float z2, int color, float w) {
        m.push();
        m.translate(px, py, pz);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(-yaw));
        m.multiply(RotationAxis.POSITIVE_X.rotation(pitch));
        float[] x = {x1, x2}, y = {y1, y2}, z = {z1, z2};
        for (int a = 0; a < 2; a++)
            for (int b = 0; b < 2; b++) {
                line(m, out, x1, y[a], z[b], x2, y[a], z[b], color, w);
                line(m, out, x[a], y1, z[b], x[a], y2, z[b], color, w);
                line(m, out, x[a], y[b], z1, x[a], y[b], z2, color, w);
            }
        m.pop();
    }

    private static void line(MatrixStack m, VertexConsumer out, float x1, float y1, float z1,
                             float x2, float y2, float z2, int color, float w) {
        MatrixStack.Entry e = m.peek();
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len == 0) return;
        out.vertex(e, x1, y1, z1).color(color).normal(e, dx / len, dy / len, dz / len).lineWidth(w);
        out.vertex(e, x2, y2, z2).color(color).normal(e, dx / len, dy / len, dz / len).lineWidth(w);
    }

    static boolean blockOutline(WorldRenderContext ctx, OutlineRenderState state) {
        Config c = Config.get;
        if (!c.blockOutline) return true; // Vanilla zeichnen lassen
        Vec3d cam = ctx.worldState().cameraRenderState.pos;
        MatrixStack m = ctx.matrices();
        VertexConsumer out = ctx.consumers().getBuffer(RenderLayers.linesTranslucent());
        int color = ((int) (c.blockAlpha * 255) << 24) | Config.rgb(c.blockHue, c.blockSat);
        m.push();
        m.translate(state.pos().getX() - cam.x, state.pos().getY() - cam.y, state.pos().getZ() - cam.z);
        state.shape().forEachEdge((x1, y1, z1, x2, y2, z2) ->
                line(m, out, (float) x1, (float) y1, (float) z1, (float) x2, (float) y2, (float) z2, color, c.blockWidth));
        m.pop();
        return false;
    }
}
