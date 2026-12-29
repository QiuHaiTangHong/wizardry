package top.begonia.wizardry.api.client.particle.variant;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.CompositeParticle;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;

public class SphereParticle<T extends ParticleOptions> extends CompositeParticle<T> {
    private static final float LAT_STEP = (float) Math.PI / 20;
    private static final float LONG_STEP = (float) Math.PI / 20;
    public static final Layer SPHERE_LAYER = Layer.builder()
            .blend(BlendFunction.ADDITIVE)
            .noTexture()
            .topology(PrimitiveTopology.TRIANGLES)
            .depthCompare(CompareOp.GREATER_THAN)
            .depthWrite(false)
            .cull(false)
            .build();

    public SphereParticle(
            @NonNull T options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.lifetime = 5;
        this.color(1, 1, 1);
        this.alpha = 0.8F;
        this.shaded = false;
    }

    @Override
    public void extract(@NonNull CompositeParticleRenderState state, @NonNull Camera camera, float partialTick) {
        float progress = (this.age + partialTick - 1.0F) / this.lifetime;
        float clamped = Math.clamp(progress, 0.0F, 1.0F);

        float radius = this.scale * 0.1F * clamped;
        float alpha = this.alpha * (1.0F - clamped);

        float r = this.startRed;
        float g = this.startGreen;
        float b = this.startBlue;

        double rx = this.xo + (this.x - this.xo) * partialTick - camera.position().x();
        double ry = this.yo + (this.y - this.yo) * partialTick - camera.position().y();
        double rz = this.zo + (this.z - this.zo) * partialTick - camera.position().z();

        int color = ARGB.colorFromFloat(alpha, r, g, b);
        int light = this.getLightCoords(partialTick);

        BufferSegment segment = state.beginDefaultBufferSegment(SPHERE_LAYER);
        appendSphere(segment, (float) rx, (float) ry, (float) rz, radius, true, color, light);
        appendSphere(segment, (float) rx, (float) ry, (float) rz, radius, false, color, light);
    }

    private static void appendSphere(
            BufferSegment segment,
            float ox, float oy, float oz,
            float radius,
            boolean inside,
            int color,
            int light
    ) {
        if (radius <= 0.0F) {
            return;
        }

        int latSteps = Math.round((float) Math.PI / LAT_STEP);        // ≈ 20
        int lonSteps = Math.round(2.0F * (float) Math.PI / LONG_STEP); // ≈ 40

        for (int lon = 0; lon < lonSteps; lon++) {
            float lon0 = -(float) Math.PI + lon * LONG_STEP;
            float lon1 = lon0 + LONG_STEP;

            for (int lat = 0; lat < latSteps; lat++) {
                float lat0 = -(float) Math.PI / 2 + lat * LAT_STEP;
                float lat1 = lat0 + LAT_STEP;

                float[] p00 = spherePoint(ox, oy, oz, radius, lon0, lat0);
                float[] p01 = spherePoint(ox, oy, oz, radius, lon0, lat1);
                float[] p10 = spherePoint(ox, oy, oz, radius, lon1, lat0);
                float[] p11 = spherePoint(ox, oy, oz, radius, lon1, lat1);

                // 三角形 1: p00 → p10 → p11
                // 三角形 2: p00 → p11 → p01
                // inside=true 时反转绕序（正反面区分）
                if (inside) {
                    addTri(segment, p00, p11, p10, color, light);
                    addTri(segment, p00, p01, p11, color, light);
                } else {
                    addTri(segment, p00, p10, p11, color, light);
                    addTri(segment, p00, p11, p01, color, light);
                }
            }
        }
    }

    private static void addTri(
            @NonNull BufferSegment segment,
            float @NonNull [] a, float @NonNull [] b, float @NonNull [] c,
            int color, int light
    ) {
        segment.addVertex(a[0], a[1], a[2], 0.0F, 0.0F, color, light);
        segment.addVertex(b[0], b[1], b[2], 0.0F, 0.0F, color, light);
        segment.addVertex(c[0], c[1], c[2], 0.0F, 0.0F, color, light);
    }

    @Contract("_, _, _, _, _, _ -> new")
    private static float @NonNull [] spherePoint(
            float ox, float oy, float oz,
            float radius,
            float lon, float lat
    ) {
        float cosLat = (float) Math.cos(lat);
        float x = radius * cosLat * (float) Math.sin(lon);
        float y = radius * (float) Math.sin(lat);
        float z = radius * cosLat * (float) Math.cos(lon);
        return new float[]{ox + x, oy + y, oz + z};
    }

    @Override
    protected @NotNull Layer getLayer() {
        return SPHERE_LAYER;
    }
}
