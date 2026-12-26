package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.impl.OneQuadParticle;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;

public class SparkleParticle extends OneQuadParticle {
    public SparkleParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.lifetime = 48 + this.random.nextInt(12);
        this.scale *= 0.75f;
        this.gravity = 0;
        this.hasPhysics = false;
        this.shaded = false;
    }

    @Override
    protected float extractAlpha(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // Fading
        if (this.age > this.lifetime / 2) {
            return 1 - ((float) this.age - (float) (this.lifetime / 2)) / (float) this.lifetime;
        }
        return this.alpha;
    }
}
