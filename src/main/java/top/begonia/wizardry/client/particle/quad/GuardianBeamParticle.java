package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class GuardianBeamParticle extends TextureParticle {
    public GuardianBeamParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
    }
}
