package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.impl.OneQuadParticle;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;

public class MagicFlameParticle extends OneQuadParticle {
    public MagicFlameParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.setCurrentRawIndex(this.spriteSet.getRandomVariantIndex(this.random));
        this.color(1, 1, 1);
        this.alpha = 1;
        this.lifetime = 12 + this.random.nextInt(4);
        this.shaded = false;
        this.physics(true);
    }
}
