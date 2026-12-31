package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class MagicBubbleParticle extends TextureParticle {
    public MagicBubbleParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.color(1.0F, 1.0F, 1.0F);
        this.scale *= (float) (randomSource.nextDouble() * 0.6F + 0.2F);
        this.lifetime = (int) (8.0D / (randomSource.nextDouble() * 0.8D + 0.2D));
        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) {
            return;
        }
        this.yd += 0.002D;
        this.xd *= 0.85D;
        this.yd *= 0.85D;
        this.zd *= 0.85D;
    }
}
