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
import top.begonia.wizardry.api.client.particle.renderer.WizardryParticleRenderState;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;
import top.begonia.wizardry.api.client.particle.variant.TargetedParticle;

public class BeamParticle extends TargetedParticle<SimpleParticleType> {
    private static final float THICKNESS = 0.1F;
    public static final Layer BEAM_LAYER = Layer.builder()
            .blend(BlendFunction.TRANSLUCENT)
            .noTexture()
            .topology(PrimitiveTopology.TRIANGLE_STRIP)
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
            @NonNull WizardryParticleRenderState state,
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

        this.drawLayer(segment, startPosition, renderRotation, localStart, localEnd,
                0.25F * thickness, 1.0F, 1.0F, 1.0F, 1.0F);

        float midWidth = 0.6F * thickness;
        float midR = (this.startRed + 1.0F) * 0.5F;
        float midG = (this.startGreen + 1.0F) * 0.5F;
        float midB = (this.startBlue + 1.0F) * 0.5F;
        this.drawLayer(segment, startPosition, renderRotation, localStart, localEnd,
                midWidth, midR, midG, midB, 0.65F);

        this.drawLayer(segment, startPosition, renderRotation, localStart, localEnd,
                thickness, this.startRed, this.startGreen, this.startBlue, 0.3F);
    }

    private void drawLayer(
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

        segment.beginPrimitive();
        segment.addVertex((float) s00.x, (float) s00.y, (float) s00.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) e00.x, (float) e00.y, (float) e00.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) s01.x, (float) s01.y, (float) s01.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) e01.x, (float) e01.y, (float) e01.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) s11.x, (float) s11.y, (float) s11.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) e11.x, (float) e11.y, (float) e11.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) s10.x, (float) s10.y, (float) s10.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) e10.x, (float) e10.y, (float) e10.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) s00.x, (float) s00.y, (float) s00.z, 0.0F, 0.0F, color, light);
        segment.addVertex((float) e00.x, (float) e00.y, (float) e00.z, 0.0F, 0.0F, color, light);
        segment.endPrimitive();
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