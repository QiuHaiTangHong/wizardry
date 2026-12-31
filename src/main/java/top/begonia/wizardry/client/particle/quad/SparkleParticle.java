package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.WizardryParticleRenderState;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class SparkleParticle extends TextureParticle {
    public SparkleParticle(
            @NonNull TextureParticleType options,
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
            WizardryParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // Fading
        if (this.age > this.lifetime / 2) {
            return 1 - ((float) this.age - (float) (this.lifetime / 2)) / (float) this.lifetime;
        }
        return this.alpha;
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_QUAD_NO_DEPTH_WRITE;
    }
}
