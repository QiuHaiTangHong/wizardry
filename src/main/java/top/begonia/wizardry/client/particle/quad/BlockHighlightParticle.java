package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;
import top.begonia.wizardry.client.util.GeometryUtils;

public class BlockHighlightParticle extends TextureParticle {
    public BlockHighlightParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.gravity = 0;
        this.lifetime = 160;
        // 5 makes it the exact size of a block face, plus a little bit to account for the anti-z-fighting offset
        this.scale = 5 * (1 + 2 * (float) GeometryUtils.ANTI_Z_FIGHTING_OFFSET);
        this.shaded = false;
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_QUAD_NO_DEPTH_WRITE;
    }
}
