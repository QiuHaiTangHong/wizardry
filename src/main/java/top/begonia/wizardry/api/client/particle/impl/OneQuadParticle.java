package top.begonia.wizardry.api.client.particle.impl;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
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
     * 当前使用的精灵图片
     */
    protected TextureAtlasSprite currentSprite;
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
        this.setSpriteFromAge();
    }

    @Override
    protected void extractSurface(@NonNull CompositeParticleRenderState state, @NonNull Camera camera, float partialTick, @NonNull RenderData renderData) {
        Layer layer = this.getLayer();
        Vector3f scratch = new Vector3f();
        Quaternionf rotation = renderData.rotation();
        float scale = this.scale;

        float renderRed = (float) renderData.renderRed();
        float renderGreen = (float) renderData.renderGreen();
        float renderBlue = (float) renderData.renderBlue();
        int renderColor = ARGB.colorFromFloat(this.alpha, renderRed, renderGreen, renderBlue);

        float renderX = (float) renderData.renderX();
        float renderY = (float) renderData.renderY();
        float renderZ = (float) renderData.renderZ();

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();

        scratch.set(1.0F, -1.0F, 0.0F).rotate(rotation).mul(scale).add(renderX, renderY, renderZ);
        float x0 = scratch.x();
        float y0 = scratch.y();
        float z0 = scratch.z();

        scratch.set(1.0F, 1.0F, 0.0F).rotate(rotation).mul(scale).add(renderX, renderY, renderZ);
        float x1 = scratch.x();
        float y1 = scratch.y();
        float z1 = scratch.z();

        scratch.set(-1.0F, 1.0F, 0.0F).rotate(rotation).mul(scale).add(renderX, renderY, renderZ);
        float x2 = scratch.x();
        float y2 = scratch.y();
        float z2 = scratch.z();

        scratch.set(-1.0F, -1.0F, 0.0F).rotate(rotation).mul(scale).add(renderX, renderY, renderZ);
        float x3 = scratch.x();
        float y3 = scratch.y();
        float z3 = scratch.z();

        state.addQuad(
                layer,
                x0, y0, z0, u1, v1,
                x1, y1, z1, u1, v0,
                x2, y2, z2, u0, v0,
                x3, y3, z3, u0, v1,
                renderColor, this.getLightCoords(partialTick)
        );
    }

    @Override
    public void setCurrentSprite(@NotNull TextureAtlasSprite sprite) {
        this.currentSprite = sprite;
    }

    @Override
    public int getCurrentRawIndex() {
        return this.textureRowIndex;
    }

    @Override
    public @NotNull TextureAtlasSprite getCurrentAtlasSprite(int index) {
        return this.spriteSet.getSprite(index, this.age, this.lifetime);
    }

    @Override
    public void setSpriteFromAge() {
        this.currentSprite = this.getCurrentAtlasSprite(this.getCurrentRawIndex());
    }

    @Override
    public float getU0() {
        return this.currentSprite.getU0();
    }

    @Override
    public float getU1() {
        return this.currentSprite.getU1();
    }

    @Override
    public float getV0() {
        return this.currentSprite.getV0();
    }

    @Override
    public float getV1() {
        return this.currentSprite.getV1();
    }
}
