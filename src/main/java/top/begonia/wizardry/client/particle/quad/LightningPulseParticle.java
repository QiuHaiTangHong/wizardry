package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class LightningPulseParticle extends TextureParticle {
    public LightningPulseParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.scale = 32.0F;
        this.color(1.0F, 1.0F, 1.0F);
        this.shaded = false;
        this.hasPhysics = false;
        this.lifetime = 7;
        this.pitch = -90.0F;
        this.yaw = 0.0F;
    }

    @Override
    protected @NonNull Layer getLayer() {
        return super.getLayer();
    }
}
