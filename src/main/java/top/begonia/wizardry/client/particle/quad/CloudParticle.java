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

public class CloudParticle extends OneQuadParticle {
    public CloudParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.color(1, 1, 1);
        this.age = 48 + this.random.nextInt(12);
        this.scale *= 6;
        this.gravity(false);
        this.alpha = 0;
        this.physics(false);
    }

    @Override
    protected float extractAlpha(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // Fading
        float fadeTime = this.age * 0.3f;
        return Mth.clampedLerp(Math.min(this.age / fadeTime, (this.lifetime - this.age) / fadeTime), 0, 1);
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_QUAD_NO_DEPTH_WRITE;
    }
}
