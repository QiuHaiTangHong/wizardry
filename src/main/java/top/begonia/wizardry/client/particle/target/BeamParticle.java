package top.begonia.wizardry.client.particle.target;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.impl.TargetedParticle;
import top.begonia.wizardry.api.client.particle.options.TargetParticleOptions;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;

public class BeamParticle extends TargetedParticle<TargetParticleOptions> {
    private static final float THICKNESS = 0.1f;

    public BeamParticle(
            TargetParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.lifetime = 0;
        this.scale = 1.0f;
        this.length = 5f;
    }

    @Override
    protected void extractSurface(
            @NonNull CompositeParticleRenderState state,
            @NonNull Camera camera,
            @NonNull Vec3 startPosition,
            @NonNull Vec3 endPosition,
            Quaternionf renderRotation,
            float partialTick,
            double length
    ) {
        float scale = this.scale;
//        if (this.lifetime > 0) {
//            float ageFraction = ((float) this.age + partialTick - 1.0F) / (float) this.lifetime;
//            scale = this.scale * (1.0F - ageFraction * ageFraction);
//        }
        float thickness = THICKNESS * scale;
        Vec3 localStart = new Vec3(0.0D, 0.0D, 0.0D);
        Vec3 localEnd = new Vec3(0.0D, 0.0D, length);
        this.addShearedBox(
                state, startPosition, renderRotation,
                localStart, localEnd,
                0.25F * thickness,
                1.0F, 1.0F, 1.0F, 1.0F
        );

        this.addShearedBox(
                state, startPosition, renderRotation,
                localStart, localEnd,
                0.6F * thickness,
                (this.startRed + 1.0F) * 0.5F,
                (this.startGreen + 1.0F) * 0.5F,
                (this.startBlue + 1.0F) * 0.5F,
                0.65F
        );

        this.addShearedBox(
                state, startPosition, renderRotation,
                localStart, localEnd,
                thickness,
                this.startRed,
                this.startGreen,
                this.startBlue,
                0.3F
        );
    }

    private void addShearedBox(
            @NonNull CompositeParticleRenderState state,
            @NonNull Vec3 origin,
            @NonNull Quaternionf rotation,
            @NonNull Vec3 localStart,
            @NonNull Vec3 localEnd,
            float width,
            float r, float g, float b, float a
    ) {
        float[] signs = {
                -1, -1,
                -1, -1,
                -1, +1,
                -1, +1,
                +1, +1,
                +1, +1,
                +1, -1,
                +1, -1,
                -1, -1,
                -1, -1
        };

        int vertexCount = signs.length / 2;
        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = LightCoordsUtil.FULL_BRIGHT;

        // 第一个顶点
        float sx0 = signs[0] * width;
        float sy0 = signs[1] * width;
        Vec3 p0 = transform(origin, rotation, localStart.x + sx0, localStart.y + sy0, localStart.z);
        float x0 = (float) p0.x, y0 = (float) p0.y, z0 = (float) p0.z;

        float sx1 = signs[2] * width;
        float sy1 = signs[3] * width;
        Vec3 p1 = transform(origin, rotation, localEnd.x + sx1, localEnd.y + sy1, localEnd.z);
        float x1 = (float) p1.x, y1 = (float) p1.y, z1 = (float) p1.z;

        float sx2 = signs[4] * width;
        float sy2 = signs[5] * width;
        Vec3 p2 = transform(origin, rotation, localStart.x + sx2, localStart.y + sy2, localStart.z);
        float x2 = (float) p2.x, y2 = (float) p2.y, z2 = (float) p2.z;

        CompositeParticleRenderState.NoTexTriangleStripBuilder builder = state.addNoTexTriangleStrip(
                this.getLayer(),
                x0, y0, z0,
                x1, y1, z1,
                x2, y2, z2,
                color, light
        );

        // 追加剩余顶点
        for (int i = 3; i < vertexCount; i++) {
            float sx = signs[i * 2] * width;
            float sy = signs[i * 2 + 1] * width;
            boolean atStart = (i % 2 == 0);
            float lz = atStart ? (float) localStart.z : (float) localEnd.z;
            Vec3 p = transform(origin, rotation, (atStart ? (float) localStart.x : (float) localEnd.x) + sx,
                    (atStart ? (float) localStart.y : (float) localEnd.y) + sy, lz);
            builder.addNoTexVertexAttribute((float) p.x, (float) p.y, (float) p.z, color, light);
        }
    }

    private static @NonNull Vec3 transform(@NonNull Vec3 origin, Quaternionf rotation, double lx, double ly, double lz) {
        Vector3f v = new Vector3f((float) lx, (float) ly, (float) lz).rotate(rotation);
        return new Vec3(origin.x + v.x, origin.y + v.y, origin.z + v.z);
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_NO_TEX_TRIANGLE_NO_DEPTH_WRITE;
    }
}
