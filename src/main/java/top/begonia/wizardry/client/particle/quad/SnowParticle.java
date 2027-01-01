package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.TextureEntry;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class SnowParticle extends TextureParticle {
    private final int frameIndex;

    public SnowParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);

        this.speed(0, -0.02, 0);
        this.scale *= 0.6f;
        this.gravity = 0;
        this.hasPhysics = true;
        this.age = 40 + this.random.nextInt(10);
        // Produces a variety of light blues and whites
        this.color(0.9f + 0.1f * random.nextFloat(), 0.95f + 0.05f * random.nextFloat(), 1);
        this.frameIndex = this.spriteSet.getRandomVariantIndex(this.random::nextInt);
    }

    @Override
    public @NotNull TextureEntry getCurrentTextureEntry() {
        return this.spriteSet.getEntry(this.frameIndex);
    }
}
