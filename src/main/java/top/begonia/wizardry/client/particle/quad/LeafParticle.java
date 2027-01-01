package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.TextureEntry;
import top.begonia.wizardry.api.client.particle.renderer.WizardryParticleRenderState;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class LeafParticle extends TextureParticle {
    private final int frameIndex;

    public LeafParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.speed(0, -0.03, 0);
        this.lifetime = 10 + this.random.nextInt(5);
        this.scale *= 1.4f;
        this.gravity = 0;
        this.hasPhysics = true;
        // Produces a variety of browns and greens
        this.color(0.1f + 0.3f * random.nextFloat(), 0.5f + 0.3f * random.nextFloat(), 0.1f);
        this.frameIndex = this.spriteSet.getRandomVariantIndex(this.random::nextInt);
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
    public @NotNull TextureEntry getCurrentTextureEntry() {
        return this.spriteSet.getEntry(this.frameIndex);
    }
}
