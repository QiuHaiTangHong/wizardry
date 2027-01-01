package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.TextureEntry;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class IceParticle extends TextureParticle {
    private final int frameIndex;

    public IceParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.color(1.0F, 1.0F, 1.0F);
        this.scale *= 0.75F;
        this.gravity = 1.0F;
        this.shaded = false;
        this.hasPhysics = true;
        this.frameIndex = randomSource.nextInt(8);
    }

    @Override
    @NotNull
    public TextureEntry getCurrentTextureEntry() {
        return this.spriteSet.getEntry(this.getCurrentRawIndex(), frameIndex, 8);
    }
}
