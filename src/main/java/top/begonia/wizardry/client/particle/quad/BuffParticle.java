package top.begonia.wizardry.client.particle.quad;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.WizardryParticleRenderState;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class BuffParticle extends TextureParticle {
    private final boolean mirror;

    public static final Layer BUFF_LAYER = Layer.builder()
            .blend(BlendFunction.ADDITIVE)
            .topology(PrimitiveTopology.TRIANGLE_STRIP)
            .depthCompare(CompareOp.GREATER_THAN)
            .depthWrite(false)
            .cull(false)
            .build();

    public BuffParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.speed(0, 0.162F, 0);
        this.onGround = false;
        this.hasPhysics = false;
        this.lifetime = 15;
        this.mirror = randomSource.nextBoolean();
    }

    @Override
    protected @NonNull Layer getLayer() {
        return BUFF_LAYER;
    }

    @Override
    public float extractSize(
            WizardryParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        return 0.6F;
    }

    @Override
    protected void extractSurface(
            @NonNull WizardryParticleRenderState state,
            @NonNull Camera camera,
            @NonNull Vec3 renderPosition,
            @NonNull Vec3 renderColor,
            Quaternionf renderRotation,
            float partialTick,
            float alpha,
            float size
    ) {
        float ageFraction = this.lifetime <= 0 ? 0.0F : ((float) this.age + partialTick) / this.lifetime;
        float baseU0 = this.getU0();
        float baseU1 = this.getU1();
        float baseV0 = this.getV0();
        float baseV1 = this.getV1();
        float uSpan = baseU1 - baseU0;
        float vSpan = baseV1 - baseV0;

        int frame = Math.clamp(Mth.floor(ageFraction * 8.0F - 1.0e-6F), 0, 7);
        float topLocalV = Math.clamp(0.875F - frame * 0.125F, 0.0F, 1.0F);
        float bottomLocalV = Math.clamp(topLocalV + 0.125F, 0.0F, 1.0F);

        float topV = baseV0 + topLocalV * vSpan;
        float bottomV = baseV0 + bottomLocalV * vSpan;

        float uOffset = (ageFraction * -2.0F) % 1.0F;
        if (uOffset < 0.0F) {
            uOffset += 1.0F;
        }

        int color = ARGB.colorFromFloat(
                Math.clamp(alpha, 0.0F, 1.0F),
                (float) renderColor.x(),
                (float) renderColor.y(),
                (float) renderColor.z()
        );
        int light = this.getLightCoords(partialTick);

        float x = (float) renderPosition.x;
        float y = (float) renderPosition.y;
        float z = (float) renderPosition.z;

        float scale = size;
        float yScale = 0.7F * scale;
        float dx = this.mirror ? -scale : scale;
        float dz = scale;

        BufferSegment segment = state.beginDefaultBufferSegment(BUFF_LAYER);
        segment.beginPrimitive();
        segment.beginTexture(this.getCurrentTextureEntry().config());
        addVertex(segment, x - dx, y - yScale, z - dz, 0.00F, bottomV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x - dx, y + yScale, z - dz, 0.00F, topV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x + dx, y - yScale, z - dz, 0.25F, bottomV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x + dx, y + yScale, z - dz, 0.25F, topV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x + dx, y - yScale, z + dz, 0.50F, bottomV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x + dx, y + yScale, z + dz, 0.50F, topV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x - dx, y - yScale, z + dz, 0.75F, bottomV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x - dx, y + yScale, z + dz, 0.75F, topV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x - dx, y - yScale, z - dz, 1.00F, bottomV, baseU0, uSpan, uOffset, color, light);
        addVertex(segment, x - dx, y + yScale, z - dz, 1.00F, topV, baseU0, uSpan, uOffset, color, light);
        segment.endTexture();
        segment.endPrimitive();
    }

    private static void addVertex(
            @NonNull BufferSegment segment,
            float x, float y, float z,
            float uStep, float v,
            float baseU0, float uSpan,
            float uOffset,
            int color, int light
    ) {
        float uLocal = Math.clamp(uOffset + uStep, 0.0F, 1.0F);
        float u = baseU0 + uLocal * uSpan;
        segment.addVertex(x, y, z, u, v, color, light);
    }
}