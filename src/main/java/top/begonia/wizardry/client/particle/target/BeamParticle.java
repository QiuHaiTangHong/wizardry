package top.begonia.wizardry.client.particle.target;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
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

        // 第一层：内芯（创建 strip）
        float innerWidth = 0.25F * thickness;
        CompositeParticleRenderState.NoTexTriangleStripBuilder builder = this.addShearedBox(
                state, startPosition, renderRotation,
                localStart, localEnd,
                innerWidth,
                1.0F, 1.0F, 1.0F, 1.0F
        );

        // 层间退化桥接
        this.addDegenerateBridge(
                builder, startPosition, renderRotation,
                localStart, localEnd,
                innerWidth,
                1.0F, 1.0F, 1.0F, 1.0F
        );

        // 第二层：中层
        float midWidth = 0.6F * thickness;
        float midR = (this.startRed + 1.0F) * 0.5F;
        float midG = (this.startGreen + 1.0F) * 0.5F;
        float midB = (this.startBlue + 1.0F) * 0.5F;
        this.addShearedBoxTo(
                builder, startPosition, renderRotation,
                localStart, localEnd,
                midWidth,
                midR, midG, midB, 0.65F
        );

        // 层间退化桥接
        this.addDegenerateBridge(
                builder, startPosition, renderRotation,
                localStart, localEnd,
                midWidth,
                midR, midG, midB, 0.65F
        );

        // 第三层：外层
        this.addShearedBoxTo(
                builder, startPosition, renderRotation,
                localStart, localEnd,
                thickness,
                this.startRed,
                this.startGreen,
                this.startBlue,
                0.3F
        );

        this.addDegenerateBridge(
                builder, startPosition, renderRotation,
                localStart, localEnd,
                thickness,
                this.startRed,
                this.startGreen,
                this.startBlue,
                0.3F
        );
    }

    /**
     * 创建第一条闭合方管：先用 {@code addNoTexTriangleStrip} 写入前 3 个顶点，
     * 再把剩余 7 个顶点追加到同一个 strip。
     */
    private CompositeParticleRenderState.NoTexTriangleStripBuilder addShearedBox(
            @NonNull CompositeParticleRenderState state,
            @NonNull Vec3 origin,
            @NonNull Quaternionf rotation,
            @NonNull Vec3 localStart,
            @NonNull Vec3 localEnd,
            float width,
            float r, float g, float b, float a
    ) {
        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = LightCoordsUtil.FULL_BRIGHT;

        // 前三个顶点：start(-w,-w), end(-w,-w), start(-w,+w)
        Vec3 p0 = transform(origin, rotation, localStart.x - width, localStart.y - width, localStart.z);
        Vec3 p1 = transform(origin, rotation, localEnd.x - width, localEnd.y - width, localEnd.z);
        Vec3 p2 = transform(origin, rotation, localStart.x - width, localStart.y + width, localStart.z);

        CompositeParticleRenderState.NoTexTriangleStripBuilder builder =
                state.addNoTexTriangleStrip(
                        this.getLayer(),
                        (float) p0.x, (float) p0.y, (float) p0.z,
                        (float) p1.x, (float) p1.y, (float) p1.z,
                        (float) p2.x, (float) p2.y, (float) p2.z,
                        color, light
                );

        // 剩余 7 个顶点：end(-w,+w), start(+w,+w), end(+w,+w), start(+w,-w),
        // end(+w,-w), start(-w,-w), end(-w,-w)
        float[] remaining = {
                -1, +1,  // end(-w,+w)
                +1, +1,  // start(+w,+w)
                +1, +1,  // end(+w,+w)
                +1, -1,  // start(+w,-w)
                +1, -1,  // end(+w,-w)
                -1, -1,  // start(-w,-w)
                -1, -1   // end(-w,-w)
        };

        for (int i = 0; i < remaining.length / 2; i++) {
            float sx = remaining[i * 2] * width;
            float sy = remaining[i * 2 + 1] * width;
            boolean atStart = (i % 2 == 0);
            double lx = (atStart ? localStart.x : localEnd.x) + sx;
            double ly = (atStart ? localStart.y : localEnd.y) + sy;
            double lz = atStart ? localStart.z : localEnd.z;
            Vec3 p = transform(origin, rotation, lx, ly, lz);
            builder.addNoTexVertexAttribute((float) p.x, (float) p.y, (float) p.z, color, light);
        }

        return builder;
    }

    /**
     * 将一整条闭合方管（10 顶点）追加到已有的 strip builder 上。
     */
    private CompositeParticleRenderState.NoTexTriangleStripBuilder addShearedBoxTo(
            CompositeParticleRenderState.@NonNull NoTexTriangleStripBuilder builder,
            @NonNull Vec3 origin,
            @NonNull Quaternionf rotation,
            @NonNull Vec3 localStart,
            @NonNull Vec3 localEnd,
            float width,
            float r, float g, float b, float a
    ) {
        // 5 个角点，每个角点依次写 start、end，共 10 个顶点
        float[] signs = {
                -1, -1,
                -1, +1,
                +1, +1,
                +1, -1,
                -1, -1
        };

        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = LightCoordsUtil.FULL_BRIGHT;

        for (int i = 0; i < signs.length / 2; i++) {
            float sx = signs[i * 2] * width;
            float sy = signs[i * 2 + 1] * width;

            Vec3 startCorner = transform(origin, rotation,
                    localStart.x + sx, localStart.y + sy, localStart.z);
            builder.addNoTexVertexAttribute(
                    (float) startCorner.x, (float) startCorner.y, (float) startCorner.z,
                    color, light
            );

            Vec3 endCorner = transform(origin, rotation,
                    localEnd.x + sx, localEnd.y + sy, localEnd.z);
            builder.addNoTexVertexAttribute(
                    (float) endCorner.x, (float) endCorner.y, (float) endCorner.z,
                    color, light
            );
        }

        return builder;
    }

    /**
     * 在两条 strip 之间插入退化三角形：重复上一层末尾两个顶点
     * （start(-w,-w)、end(-w,-w)），让连接三角形面积为 0。
     */
    @Contract("_, _, _, _, _, _, _, _, _, _ -> param1")
    private CompositeParticleRenderState.@NonNull NoTexTriangleStripBuilder addDegenerateBridge(
            CompositeParticleRenderState.@NonNull NoTexTriangleStripBuilder builder,
            @NonNull Vec3 origin,
            @NonNull Quaternionf rotation,
            @NonNull Vec3 localStart,
            @NonNull Vec3 localEnd,
            float width,
            float r, float g, float b, float a
    ) {
        int color = ARGB.colorFromFloat(a, r, g, b);
        int light = LightCoordsUtil.FULL_BRIGHT;

        Vec3 startCorner = transform(origin, rotation,
                localStart.x - width, localStart.y - width, localStart.z);
        Vec3 endCorner = transform(origin, rotation,
                localEnd.x - width, localEnd.y - width, localEnd.z);

        builder.addNoTexVertexAttribute(
                (float) startCorner.x, (float) startCorner.y, (float) startCorner.z,
                color, light
        );
        builder.addNoTexVertexAttribute(
                (float) endCorner.x, (float) endCorner.y, (float) endCorner.z,
                color, light
        );

        return builder;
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