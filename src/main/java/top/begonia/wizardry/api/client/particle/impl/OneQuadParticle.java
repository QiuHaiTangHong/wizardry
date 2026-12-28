package top.begonia.wizardry.api.client.particle.impl;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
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

    @Override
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
