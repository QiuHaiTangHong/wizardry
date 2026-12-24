package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.extract.IColorFlowOperation;
import top.begonia.wizardry.api.client.particle.impl.OneQuadParticle;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;

public class SparkleParticle extends OneQuadParticle {
    public SparkleParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.lifetime = 48 + this.random.nextInt(12);
        this.quadSize *= 0.75f;
        this.gravity = 0;
        this.hasPhysics = false;
        this.shaded = false;
    }

    @Override
    protected void extractColor(@NonNull IColorFlowOperation colorFlowOperation) {
        super.extractColor(colorFlowOperation);
        float alpha = 1 - ((float) this.age - (float) (this.lifetime / 2)) / (float) this.lifetime;
        colorFlowOperation.setAlpha(alpha);
    }
}
