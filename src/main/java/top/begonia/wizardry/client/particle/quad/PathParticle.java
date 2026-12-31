package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.WizardryParticleRenderState;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.client.particle.variant.TextureParticle;

public class PathParticle extends TextureParticle {
    private final double originX, originY, originZ;
    public static final int PARTICLE_MOVEMENT_INTERVAL = 45;

    public PathParticle(
            @NonNull TextureParticleType options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.originX = x;
        this.originY = y;
        this.originZ = z;

        this.scale = 1.25f;
        this.gravity = 0;
        this.shaded = false;
        this.hasPhysics = false;
        this.color(1, 1, 1);
    }

    @Override
    public void tick() {

        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.move(this.xd, this.yd, this.zd);

        if (this.age % PARTICLE_MOVEMENT_INTERVAL == 0) {
            this.setPos(this.originX, this.originY, this.originZ);
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
        }

    }

    @Override
    protected float extractAlpha(
            WizardryParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // Fading
        if (this.age > this.lifetime / 2) {
            return 1.0F - 2 * (((float) this.age - (float) (this.lifetime / 2)) / (float) this.lifetime);
        }
        return this.alpha;
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_QUAD_NO_DEPTH_WRITE;
    }
}
