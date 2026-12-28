package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.impl.OneQuadParticle;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;

public class FlashParticle extends OneQuadParticle {
    public FlashParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.startColor(1.0f, 1.0f, 1.0f);
        this.endColor(1.0f, 1.0f, 1.0f);
        this.scale = 0.6f;
        this.lifetime = 6;
    }

    @Override
    public float extractSize(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        return this.scale * Mth.sin(((float) this.age + partialTick - 1.0F) / lifetime * (float) Math.PI);
    }

    @Override
    protected float extractAlpha(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        return 0.6F - ((float) this.age + partialTick - 1.0F) / lifetime * 0.5F;
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_QUAD_NO_DEPTH_WRITE;
    }
}
