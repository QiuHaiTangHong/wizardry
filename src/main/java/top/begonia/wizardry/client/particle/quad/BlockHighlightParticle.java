package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.impl.OneQuadParticle;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;
import top.begonia.wizardry.client.util.GeometryUtils;

public class BlockHighlightParticle extends OneQuadParticle {
    public BlockHighlightParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.gravity = 0;
        this.setLifetime(160);
        this.scale(5 * (1 + 2 * (float) GeometryUtils.ANTI_Z_FIGHTING_OFFSET));
        this.shaded = false;
    }
}
