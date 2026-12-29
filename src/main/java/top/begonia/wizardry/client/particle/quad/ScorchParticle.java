package top.begonia.wizardry.client.particle.quad;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;
import top.begonia.wizardry.api.client.particle.variant.QuadParticle;

public class ScorchParticle extends QuadParticle {
    public ScorchParticle(
            @NonNull QuadParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
        this.gravity = 0;
        this.lifetime = 100 + this.random.nextInt(40);
        this.scale *= 2;
        this.color(0, 0, 0);
        this.shaded = false;
    }

    @Override
    public void tick() {
        super.tick();
        // TODO
//        Direction direction = Direction.fromYRot(yaw);
//        if (pitch == 90) {
//            direction = Direction.UP;
//        }
//        if (pitch == -90) {
//            direction = Direction.DOWN;
//        }
//        BlockPos behind = BlockPos.containing(this.x, this.y, this.z).offset(direction.getOpposite().getStep());
//        BlockState state = level.getBlockState(behind);
//        if (state.getCollisionShape(level, behind).isEmpty()) {
//            this.remove();
//        }
    }

    @Override
    protected Vec3 extractColor(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        float ageFraction = Math.min((float) this.age / ((float) this.lifetime * 0.5f), 1);
        float red = this.startRed + (this.endRed - this.startRed) * ageFraction;
        float green = this.startGreen + (this.endGreen - this.startGreen) * ageFraction;
        float blue = this.startBlue + (this.endBlue - this.startBlue) * ageFraction;
        return new Vec3(red, green, blue);
    }

    @Override
    protected float extractAlpha(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        if (this.age > this.lifetime / 2) {
            return 1 - ((float) this.age - this.lifetime / 2f) / (this.lifetime / 2f);
        }
        return this.alpha;
    }

    @Override
    protected @NonNull Layer getLayer() {
        return Layer.TRANSLUCENT_QUAD_NO_DEPTH_WRITE;
    }
}
