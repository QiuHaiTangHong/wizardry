package top.begonia.wizardry.client.particle.target;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;
import top.begonia.wizardry.api.client.particle.variant.TargetedParticle;

public class LightningParticle extends TargetedParticle<SimpleParticleType> {
    /**
     * 最外层的半宽
     */
    private static final float THICKNESS = 0.04F;
    /**
     * 单段最大长度
     */
    private static final double MAX_SEGMENT_LENGTH = 0.6;
    /**
     * 单段最小长度（分叉用）
     */
    private static final double MIN_SEGMENT_LENGTH = 0.2;
    /**
     * 顶点相对中心线的最大偏移
     */
    private static final double VERTEX_JITTER = 0.15;
    /**
     * 分叉的最大段数
     */
    private static final int MAX_FORK_SEGMENTS = 3;
    /**
     * 顶点产生分叉的概率
     */
    private static final float FORK_CHANCE = 0.3F;
    /**
     * 每隔多少 tick 改变一次形状
     */
    private static final int UPDATE_PERIOD = 1;

    private final long seed;

    private static final Layer LIGHTNING_LAYER = Layer.builder()
            .blend(BlendFunction.ADDITIVE)
            .noTexture()
            .topology(PrimitiveTopology.QUADS)
            .depthCompare(CompareOp.GREATER_THAN)
            .depthWrite(false)
            .cull(false)
            .build();

    public LightningParticle(
            @NonNull SimpleParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.seed = randomSource.nextLong();
        this.time(3);
        this.color(0.2F, 0.6F, 1.0F);
        this.setScale(1.0F);
        this.shaded(false);
    }

    @Override
    protected @NonNull Layer getLayer() {
        return LIGHTNING_LAYER;
    }

    @Override
    public boolean shouldCullByFrustumPoint() {
        return false;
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
        if (length <= 0.0D) {
            return;
        }

        boolean freeEnd = this.getTargetEntity() == null;
        int numberOfSegments = (int) Math.round(length / MAX_SEGMENT_LENGTH);

        float ox = (float) startPosition.x;
        float oy = (float) startPosition.y;
        float oz = (float) startPosition.z;

        BufferSegment segment = state.beginDefaultBufferSegment(LIGHTNING_LAYER);

        for (int layer = 0; layer < 3; layer++) {
            double px = 0, py = 0, pz = 0;
            RandomSource random = RandomSource.create(this.seed + this.age / UPDATE_PERIOD);
            for (int i = 0; i < numberOfSegments - 1; i++) {
                double px2 = (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale;
                double py2 = (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale;
                double pz2 = pz + length / (double) numberOfSegments;
                drawSegment(
                        segment, layer,
                        renderRotation,
                        ox, oy, oz,
                        px, py, pz,
                        px2, py2, pz2,
                        THICKNESS * this.scale
                );

                if (random.nextFloat() < FORK_CHANCE) {
                    double px3 = px, py3 = py, pz3 = pz;
                    int forkCount = random.nextInt(MAX_FORK_SEGMENTS - 1) + 1;
                    for (int j = 0; j < forkCount; j++) {
                        double px4 = px3 + (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale;
                        double py4 = py3 + (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale;
                        double pz4 = pz3 + MIN_SEGMENT_LENGTH + random.nextDouble() * (MAX_SEGMENT_LENGTH - MIN_SEGMENT_LENGTH);

                        drawSegment(
                                segment, layer,
                                renderRotation,
                                ox, oy, oz,
                                px3, py3, pz3,
                                px4, py4, pz4,
                                THICKNESS * 0.8F * this.scale
                        );

                        if (random.nextFloat() < FORK_CHANCE) {
                            double px5 = px3 + (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale;
                            double py5 = py3 + (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale;
                            double pz5 = pz3 + MIN_SEGMENT_LENGTH + random.nextDouble() * (MAX_SEGMENT_LENGTH - MIN_SEGMENT_LENGTH);

                            drawSegment(
                                    segment, layer,
                                    renderRotation,
                                    ox, oy, oz,
                                    px3, py3, pz3,
                                    px5, py5, pz5,
                                    THICKNESS * 0.6F * this.scale
                            );
                        }
                        px3 = px4;
                        py3 = py4;
                        pz3 = pz4;
                    }
                }
                px = px2;
                py = py2;
                pz = pz2;
            }
            double px2 = freeEnd ? (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale : 0;
            double py2 = freeEnd ? (random.nextDouble() * 2 - 1) * VERTEX_JITTER * this.scale : 0;
            drawSegment(
                    segment, layer,
                    renderRotation,
                    ox, oy, oz,
                    px, py, pz,
                    px2, py2,
                    length,
                    THICKNESS * this.scale
            );
        }
    }

    private void drawSegment(
            BufferSegment segment,
            int layer,
            Quaternionf rotation,
            float ox, float oy, float oz,
            double x1, double y1, double z1,
            double x2, double y2, double z2,
            float thickness
    ) {
        float width;
        float r, g, b, a;
        switch (layer) {
            case 0 -> {
                width = 0.25F * thickness;
                r = 1.0F;
                g = 1.0F;
                b = 1.0F;
                a = 1.0F;
            }
            case 1 -> {
                width = 0.6F * thickness;
                r = (this.startRed + 1.0F) / 2.0F;
                g = (this.startGreen + 1.0F) / 2.0F;
                b = (this.startBlue + 1.0F) / 2.0F;
                a = 0.65F;
            }
            default -> {
                width = thickness;
                r = this.startRed;
                g = this.startGreen;
                b = this.startBlue;
                a = 0.3F;
            }
        }

        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = this.getLightCoords(0.0F);

        float fx1 = (float) x1, fy1 = (float) y1, fz1 = (float) z1;
        float fx2 = (float) x2, fy2 = (float) y2, fz2 = (float) z2;

        Vector3f s00 = new Vector3f(fx1 - width, fy1 - width, fz1).rotate(rotation);
        Vector3f s10 = new Vector3f(fx1 + width, fy1 - width, fz1).rotate(rotation);
        Vector3f s11 = new Vector3f(fx1 + width, fy1 + width, fz1).rotate(rotation);
        Vector3f s01 = new Vector3f(fx1 - width, fy1 + width, fz1).rotate(rotation);
        Vector3f e00 = new Vector3f(fx2 - width, fy2 - width, fz2).rotate(rotation);
        Vector3f e10 = new Vector3f(fx2 + width, fy2 - width, fz2).rotate(rotation);
        Vector3f e11 = new Vector3f(fx2 + width, fy2 + width, fz2).rotate(rotation);
        Vector3f e01 = new Vector3f(fx2 - width, fy2 + width, fz2).rotate(rotation);

        addQuad(segment, s00, e00, e01, s01, ox, oy, oz, color, light); // -x 侧
        addQuad(segment, s01, e01, e11, s11, ox, oy, oz, color, light); // +y 侧
        addQuad(segment, s11, e11, e10, s10, ox, oy, oz, color, light); // +x 侧
        addQuad(segment, s10, e10, e00, s00, ox, oy, oz, color, light); // -y 侧
    }

    private void addQuad(
            BufferSegment segment,
            Vector3f a, Vector3f b, Vector3f c, Vector3f d,
            float ox, float oy, float oz,
            int color, int light
    ) {
        segment.addVertex(a.x + ox, a.y + oy, a.z + oz, 0.0F, 0.0F, color, light);
        segment.addVertex(b.x + ox, b.y + oy, b.z + oz, 0.0F, 0.0F, color, light);
        segment.addVertex(c.x + ox, c.y + oy, c.z + oz, 0.0F, 0.0F, color, light);
        segment.addVertex(d.x + ox, d.y + oy, d.z + oz, 0.0F, 0.0F, color, light);
    }
}