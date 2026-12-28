package top.begonia.wizardry.api.client.particle.impl;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.CompositeParticle;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.extension.MutableDoubleSpriteSet;
import top.begonia.wizardry.api.client.particle.extension.TextureParticle;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;

public class OneQuadParticle extends CompositeParticle<QuadParticleOptions> implements TextureParticle {
    /**
     * 二维纹理集
     */
    protected MutableDoubleSpriteSet spriteSet;
    /**
     * 二维纹理组中当前的行索引
     */
    protected int textureRowIndex = 0;

    public OneQuadParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.spriteSet = options.getSpriteSet();
    }

    /**
     * 渲染提交的入口
     *
     * @param state       渲染状态
     * @param camera      摄像机
     * @param partialTick 帧间时差
     */
    @Override
    public void extract(CompositeParticleRenderState state, @NonNull Camera camera, float partialTick) {
        Vec3 renderPosition = extractPosition(state, camera, partialTick);
        Vec3 renderColor = extractColor(state, camera, partialTick);
        Quaternionf renderRotation = extractRotation(state, camera, partialTick);
        float alpha = extractAlpha(state, camera, partialTick);
        float size = extractSize(state, camera, partialTick);
        this.extractSurface(
                state,
                camera,
                renderPosition,
                renderColor,
                renderRotation,
                partialTick,
                alpha,
                size
        );
    }

    protected Vec3 extractColor(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // 计算粒子颜色
        float ageFraction = (float) this.age / this.lifetime;
        float renderRed = (this.endRed - this.startRed) * ageFraction + this.startRed;
        float renderGreen = (this.endGreen - this.startGreen) * ageFraction + this.startGreen;
        float renderBlue = (this.endBlue - this.startBlue) * ageFraction + this.startBlue;

        return new Vec3(renderRed, renderGreen, renderBlue);
    }

    protected float extractAlpha(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        return this.alpha;
    }

    public float extractSize(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        return this.scale * 0.1F;
    }

    protected Vec3 extractPosition(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // 计算粒子的渲染位置
        Vec3 cameraPos = camera.position();
        double renderX = this.xo + (this.x - this.xo) * partialTick - cameraPos.x();
        double renderY = this.yo + (this.y - this.yo) * partialTick - cameraPos.y();
        double renderZ = this.zo + (this.z - this.zo) * partialTick - cameraPos.z();

        return new Vec3(renderX, renderY, renderZ);
    }

    protected Quaternionf extractRotation(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // 计算粒子旋转
        Quaternionf rotation = new Quaternionf();
        this.getFacingCameraMode().setRotation(rotation, camera, partialTick);
        if (this.roll != 0.0F) {
            rotation.rotateZ(Mth.lerp(partialTick, this.oRoll, this.roll));
        }
        return rotation;
    }

    protected void extractSurface(
            @NonNull CompositeParticleRenderState state,
            @NonNull Camera camera,
            @NonNull Vec3 renderPosition,
            @NonNull Vec3 renderColor,
            Quaternionf renderRotation,
            float partialTick,
            float alpha,
            float size
    ) {
        Layer layer = this.getLayer();
        Vector3f scratch = new Vector3f();

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();

        float renderX = (float) renderPosition.x();
        float renderY = (float) renderPosition.y();
        float renderZ = (float) renderPosition.z();

        scratch.set(1.0F, -1.0F, 0.0F)
                .rotate(renderRotation)
                .mul(size)
                .add(renderX, renderY, renderZ);
        float x0 = scratch.x();
        float y0 = scratch.y();
        float z0 = scratch.z();

        scratch.set(1.0F, 1.0F, 0.0F)
                .rotate(renderRotation)
                .mul(size)
                .add(renderX, renderY, renderZ);
        float x1 = scratch.x();
        float y1 = scratch.y();
        float z1 = scratch.z();

        scratch.set(-1.0F, 1.0F, 0.0F)
                .rotate(renderRotation)
                .mul(size)
                .add(renderX, renderY, renderZ);
        float x2 = scratch.x();
        float y2 = scratch.y();
        float z2 = scratch.z();

        scratch.set(-1.0F, -1.0F, 0.0F)
                .rotate(renderRotation)
                .mul(size)
                .add(renderX, renderY, renderZ);
        float x3 = scratch.x();
        float y3 = scratch.y();
        float z3 = scratch.z();

        int finalColor = ARGB.colorFromFloat(alpha, (float) renderColor.x(), (float) renderColor.y(), (float) renderColor.z());

        state.addQuad(
                layer,
                x0, y0, z0, u1, v1,
                x1, y1, z1, u1, v0,
                x2, y2, z2, u0, v0,
                x3, y3, z3, u0, v1,
                finalColor, this.getLightCoords(partialTick)
        );
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_QUAD_DEPTH_WRITE;
    }

    @Override
    public void setCurrentRawIndex(int rawIndex) {
        this.textureRowIndex = rawIndex;
    }

    @Override
    public int getCurrentRawIndex() {
        return this.textureRowIndex;
    }

    @Override
    public @NotNull TextureAtlasSprite getCurrentAtlasSprite() {
        return this.spriteSet.getSprite(this.getCurrentRawIndex(), this.age, this.lifetime);
    }
}
