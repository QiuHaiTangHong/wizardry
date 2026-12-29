package top.begonia.wizardry.client.particle.quad;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;
import top.begonia.wizardry.api.client.particle.variant.QuadParticle;

public class BuffParticle extends QuadParticle {
    private final boolean mirror;

    public static final Layer BUFF_LAYER = Layer.builder()
            .blend(BlendFunction.ADDITIVE)
            .particleAtlas()
            .topology(PrimitiveTopology.QUADS)
            .depthCompare(CompareOp.GREATER_THAN)
            .depthWrite(false)
            .cull(false)
            .build();

    public BuffParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.yd = 0.162;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.lifetime = 15;
        this.mirror = randomSource.nextBoolean();
    }

    @Override
    protected @NonNull Layer getLayer() {
        return BUFF_LAYER;
    }

    @Override
    protected float extractAlpha(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        float ageFraction = ((float) this.age + partialTick) / this.lifetime;
        return ageFraction > 0.5F ? 2.0F - 2.0F * ageFraction : 1.0F;
    }

    @Override
    protected void extractSurface(
            @NonNull CompositeParticleRenderState state,
            @NonNull Camera camera,
            @NonNull Vec3 renderPosition,
            @NonNull Vec3 renderColor,
            Quaternionf renderRotation,
            float partialTick,
            float alpha,
            float dz
    ) {
        float ageFraction = ((float) this.age + partialTick) / this.lifetime;

        float baseU0 = this.getU0(), baseU1 = this.getU1();
        float baseV0 = this.getV0(), baseV1 = this.getV1();
        float uSpan = baseU1 - baseU0;
        float vSpan = baseV1 - baseV0;

        int frame = Math.clamp((int) (ageFraction * 8.0F), 0, 7);
        float frameV1 = baseV1 - vSpan * (frame * 0.125F);   // 帧顶
        float frameV0 = frameV1 - vSpan * 0.125F;            // 帧底

        float uScroll = (ageFraction * -2.0F) % 1.0F;
        if (uScroll < 0) {
            uScroll += 1.0F;
        }

        int color = ARGB.colorFromFloat(alpha,
                (float) renderColor.x(), (float) renderColor.y(), (float) renderColor.z());
        int light = this.getLightCoords(partialTick);

        float x = (float) renderPosition.x;
        float y = (float) renderPosition.y;
        float z = (float) renderPosition.z;

        float yScale = 0.7F * dz;
        float dx = this.mirror ? -dz : dz;

        BufferSegment seg = state.beginDefaultBufferSegment(BUFF_LAYER);

        addSideQuad(seg, y, yScale,
                x - dx, z - dz, x + dx, z - dz,
                0.00F, 0.25F, baseU0, uSpan, frameV0, frameV1, uScroll,
                color, light);
        addSideQuad(seg, y, yScale,
                x + dx, z - dz, x + dx, z + dz,
                0.25F, 0.50F, baseU0, uSpan, frameV0, frameV1, uScroll,
                color, light);
        addSideQuad(seg, y, yScale,
                x + dx, z + dz, x - dx, z + dz,
                0.50F, 0.75F, baseU0, uSpan, frameV0, frameV1, uScroll,
                color, light);
        addSideQuad(seg, y, yScale,
                x - dx, z + dz, x - dx, z - dz,
                0.75F, 1.00F, baseU0, uSpan, frameV0, frameV1, uScroll,
                color, light);
    }

    private static void addSideQuad(
            BufferSegment seg,
            float y, float yScale,
            float ax, float az, float bx, float bz,
            float uStep0, float uStep1,
            float baseU0, float uSpan,
            float v0, float v1,
            float uScroll,
            int color, int light
    ) {
        float uLocalA = (uStep0 + uScroll) % 1.0F;
        float uLocalB = (uStep1 + uScroll) % 1.0F;
        if (uLocalA < 0) {
            uLocalA += 1.0F;
        }
        if (uLocalB < 0) {
            uLocalB += 1.0F;
        }
        float ua = baseU0 + uLocalA * uSpan;
        float ub = baseU0 + uLocalB * uSpan;

        // quad 顶点顺序：下a → 下b → 上b → 上a
        seg.addVertex(ax, y - yScale, az, ua, v0, color, light);
        seg.addVertex(bx, y - yScale, bz, ub, v0, color, light);
        seg.addVertex(bx, y + yScale, bz, ub, v1, color, light);
        seg.addVertex(ax, y + yScale, az, ua, v1, color, light);
    }
}
