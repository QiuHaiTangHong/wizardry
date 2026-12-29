package top.begonia.wizardry.client.particle.target;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;
import top.begonia.wizardry.api.client.particle.variant.TargetedParticle;

public class BeamParticle extends TargetedParticle<SimpleParticleType> {
    private static final float THICKNESS = 0.1F;
    public static final Layer BEAM_LAYER = Layer.builder()
            .blend(BlendFunction.TRANSLUCENT)
            .noTexture()
            .topology(PrimitiveTopology.QUADS)
            .depthWrite(false)
            .cull(false)
            .build();

    public BeamParticle(
            SimpleParticleType options,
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

        BufferSegment segment = state.beginDefaultBufferSegment(this.getLayer());

        this.addShearedBox(
                segment, startPosition, renderRotation,
                localStart, localEnd,
                0.25F * thickness,
                1.0F, 1.0F, 1.0F, 1.0F
        );

        float midWidth = 0.6F * thickness;
        float midR = (this.startRed + 1.0F) * 0.5F;
        float midG = (this.startGreen + 1.0F) * 0.5F;
        float midB = (this.startBlue + 1.0F) * 0.5F;
        this.addShearedBox(
                segment, startPosition, renderRotation,
                localStart, localEnd,
                midWidth,
                midR, midG, midB, 0.65F
        );

        this.addShearedBox(
                segment, startPosition, renderRotation,
                localStart, localEnd,
                thickness,
                this.startRed,
                this.startGreen,
                this.startBlue,
                0.3F
        );
    }

    private void addShearedBox(
            @NonNull BufferSegment segment,
            @NonNull Vec3 origin,
            @NonNull Quaternionf rotation,
            @NonNull Vec3 localStart,
            @NonNull Vec3 localEnd,
            float width,
            float r, float g, float b, float a
    ) {
        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = LightCoordsUtil.FULL_BRIGHT;

        Vec3 s00 = transform(origin, rotation, localStart.x - width, localStart.y - width, localStart.z);
        Vec3 s10 = transform(origin, rotation, localStart.x + width, localStart.y - width, localStart.z);
        Vec3 s11 = transform(origin, rotation, localStart.x + width, localStart.y + width, localStart.z);
        Vec3 s01 = transform(origin, rotation, localStart.x - width, localStart.y + width, localStart.z);
        Vec3 e00 = transform(origin, rotation, localEnd.x - width, localEnd.y - width, localEnd.z);
        Vec3 e10 = transform(origin, rotation, localEnd.x + width, localEnd.y - width, localEnd.z);
        Vec3 e11 = transform(origin, rotation, localEnd.x + width, localEnd.y + width, localEnd.z);
        Vec3 e01 = transform(origin, rotation, localEnd.x - width, localEnd.y + width, localEnd.z);

        this.addQuad(segment, s00, e00, e01, s01, color, light);
        this.addQuad(segment, s01, e01, e11, s11, color, light);
        this.addQuad(segment, s11, e11, e10, s10, color, light);
        this.addQuad(segment, s10, e10, e00, s00, color, light);
    }

    private void addQuad(
            @NonNull BufferSegment segment,
            @NonNull Vec3 a, @NonNull Vec3 b,
            @NonNull Vec3 c, @NonNull Vec3 d,
            int color, int light
    ) {
        segment.addVertex((float) a.x, (float) a.y, (float) a.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) b.x, (float) b.y, (float) b.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) c.x, (float) c.y, (float) c.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) d.x, (float) d.y, (float) d.z, 0.0F, 0.0F, color, light);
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
        return BEAM_LAYER;
    }

    @Override
    public boolean shouldCullByFrustumPoint() {
        return false;
    }
}