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
    private static final float THICKNESS = 0.1F;

    public BeamParticle(
            TargetParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.lifetime = 0;
        this.scale = 1.0F;
        this.length = 5.0F;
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
        if (this.lifetime > 0) {
            float ageFraction = ((float) this.age + partialTick - 1.0F) / (float) this.lifetime;
            scale = this.scale * (1.0F - ageFraction * ageFraction);
        }

        float thickness = THICKNESS * scale;
        Vec3 localStart = new Vec3(0.0D, 0.0D, 0.0D);
        Vec3 localEnd = new Vec3(0.0D, 0.0D, length);

        int innerSegment = state.beginSegment(this.getLayer());
        this.addShearedBox(
                state, innerSegment, startPosition, renderRotation,
                localStart, localEnd,
                0.25F * thickness,
                1.0F, 1.0F, 1.0F, 1.0F
        );

        float midWidth = 0.6F * thickness;
        float midR = (this.startRed + 1.0F) * 0.5F;
        float midG = (this.startGreen + 1.0F) * 0.5F;
        float midB = (this.startBlue + 1.0F) * 0.5F;
        int midSegment = state.beginSegment(this.getLayer());
        this.addShearedBox(
                state, midSegment, startPosition, renderRotation,
                localStart, localEnd,
                midWidth,
                midR, midG, midB, 0.65F
        );

        int outerSegment = state.beginSegment(this.getLayer());
        this.addShearedBox(
                state, outerSegment, startPosition, renderRotation,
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
            int segmentId,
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

        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = LightCoordsUtil.FULL_BRIGHT;
        Vec3 p0 = transform(origin, rotation, localStart.x + signs[0] * width, localStart.y + signs[1] * width, localStart.z);
        Vec3 p1 = transform(origin, rotation, localEnd.x + signs[2] * width, localEnd.y + signs[3] * width, localEnd.z);
        Vec3 p2 = transform(origin, rotation, localStart.x + signs[4] * width, localStart.y + signs[5] * width, localStart.z);
        CompositeParticleRenderState.NoTexTriangleStripBuilder builder = state.addNoTexTriangleStrip(
                this.getLayer(),
                segmentId,
                (float) p0.x, (float) p0.y, (float) p0.z,
                (float) p1.x, (float) p1.y, (float) p1.z,
                (float) p2.x, (float) p2.y, (float) p2.z,
                color, light
        );

        for (int i = 3; i < signs.length / 2; i++) {
            float sx = signs[i * 2] * width;
            float sy = signs[i * 2 + 1] * width;
            boolean atStart = (i % 2 == 0);
            double lx = (atStart ? localStart.x : localEnd.x) + sx;
            double ly = (atStart ? localStart.y : localEnd.y) + sy;
            double lz = atStart ? localStart.z : localEnd.z;
            Vec3 p = transform(origin, rotation, lx, ly, lz);
            builder.addNoTexVertexAttribute((float) p.x, (float) p.y, (float) p.z, color, light);
        }
    }

    private static @NonNull Vec3 transform(
            @NonNull Vec3 origin,
            Quaternionf rotation,
            double lx, double ly, double lz
    ) {
        Vector3f v = new Vector3f((float) lx, (float) ly, (float) lz).rotate(rotation);
        return new Vec3(origin.x + v.x, origin.y + v.y, origin.z + v.z);
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_NO_TEX_TRIANGLE_NC_NO_DEPTH_WRITE;
    }

    @Override
    public boolean shouldCullByFrustumPoint() {
        return false;
    }
}