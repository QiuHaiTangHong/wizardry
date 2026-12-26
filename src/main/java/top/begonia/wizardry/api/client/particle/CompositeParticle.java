package top.begonia.wizardry.api.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.FacingCameraMode;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.extension.TextureParticle;
import top.begonia.wizardry.api.client.particle.extension.builder.ParticleBuilder;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;
import top.begonia.wizardry.api.core.entity.atom.ICustomHitbox;

import javax.annotation.Nullable;
import java.util.List;

public abstract class CompositeParticle<T extends ParticleOptions> extends Particle implements ParticleBuilder {
    public static final ParticleRenderType RENDER_TYPE = new ParticleRenderType("wizardry_composite_quad", "WCQ");
    private static final double SPREAD_FACTOR = 0.2;
    private static final double IMPACT_FRICTION = 0.2;
    protected ParticleOptions options;
    protected float alpha = 1.0F;
    protected float startRed = 1.0F, startGreen = 1.0F, startBlue = 1.0F;
    protected float endRed = 1.0F, endGreen = 1.0F, endBlue = 1.0F;
    protected float scale;
    /**
     * 是否启用阴影
     */
    protected boolean shaded = false;
    protected float roll;
    protected float oRoll;
    /**
     * 粒子的速度
     */
    protected double speed;
    /**
     * 粒子的角度
     */
    protected float angle;
    /**
     * 粒子的范围
     */
    protected double radius = 0;
    @Nullable
    protected EntityReference<Entity> linkEntityReference = null;
    protected double relativeX, relativeY, relativeZ;
    protected double prevVelX, prevVelY, prevVelZ;
    protected double relativeMotionX, relativeMotionY, relativeMotionZ;
    /**
     * 粒子的当前俯仰和偏航角
     */
    protected float yaw, pitch;

    public CompositeParticle(
            @NonNull T options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(level, x, y, z, xa, ya, za);
        this.xd = 0;
        this.yd = 0;
        this.zd = 0;
        this.options = options;
        this.friction = 0.98F;
        this.scale = (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
    }

    public double x() {
        return this.x;
    }

    public double y() {
        return this.y;
    }

    public double z() {
        return this.z;
    }

    public void setSeed(long seed) {
        this.random.setSeed(seed);
    }

    @Override
    public ParticleBuilder setScale(float scale) {
        this.scale = scale;
        super.scale(scale);
        return this;
    }

    @Override
    public ParticleBuilder time(int time) {
        this.lifetime = time;
        return this;
    }

    @Override
    public ParticleBuilder speed(double xd, double yd, double zd) {
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        return this;
    }

    @Override
    public ParticleBuilder startColor(float red, float green, float blue) {
        this.startRed = red;
        this.startGreen = green;
        this.startBlue = blue;
        return this;
    }

    @Override
    public ParticleBuilder endColor(float red, float green, float blue) {
        this.endRed = red;
        this.endGreen = green;
        this.endBlue = blue;
        return this;
    }

    @Override
    public ParticleBuilder alpha(float alpha) {
        this.alpha = alpha;
        return this;
    }

    @Override
    public ParticleBuilder shaded(boolean shaded) {
        this.shaded = shaded;
        return this;
    }

    @Override
    public ParticleBuilder gravity(boolean gravity) {
        this.gravity = gravity ? 1.0F : 0.0F;
        return this;
    }

    @Override
    public ParticleBuilder spin(double radius, double speed) {
        this.radius = radius;
        this.speed = speed * 2 * Math.PI;
        this.angle = this.random.nextFloat() * (float) Math.PI * 2;

        this.x = relativeX - radius * Mth.cos(angle);
        this.z = relativeZ + radius * Mth.sin(angle);

        this.relativeMotionX = xd;
        this.relativeMotionY = yd;
        this.relativeMotionZ = zd;

        return this;
    }

    @Override
    public ParticleBuilder facing(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
        return this;
    }

    @Override
    public ParticleBuilder linkEntity(Entity linkEntity) {
        this.linkEntityReference = EntityReference.of(linkEntity);
        return this;
    }

    @Override
    public ParticleBuilder targetPosition(double x, double y, double z) {
        return this;
    }

    @Override
    public ParticleBuilder targetVelocity(double vx, double vy, double vz) {
        return this;
    }

    @Override
    public ParticleBuilder targetEntity(Entity target) {
        return this;
    }

    @Override
    public ParticleBuilder length(double length) {
        return this;
    }

    @Override
    public ParticleBuilder physics(boolean hasPhysics) {
        this.hasPhysics = hasPhysics;
        return this;
    }

    @Override
    public void spawn() {
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.yd -= 0.04D * (double) this.gravity;
        this.move(this.xd, this.yd, this.zd);
        if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
            this.xd *= 1.1;
            this.zd *= 1.1;
        }
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;

        if (this.onGround && !this.hasPhysics) {
            this.xd *= 0.699999988079071D;
            this.zd *= 0.699999988079071D;
        }

        Entity linkEntity = this.getLinkEntity();
        if (linkEntity != null || this.radius > 0) {
            double tx = this.relativeX;
            double ty = this.relativeY;
            double tz = this.relativeZ;
            if (linkEntity != null) {
                if (linkEntity.isRemoved()) {
                    this.remove();
                } else {
                    Vec3 entityCenter = linkEntity.getBoundingBox().getCenter();
                    tx += entityCenter.x();
                    ty += entityCenter.y();
                    tz += entityCenter.z();
                }
            }
            if (this.radius > 0) {
                this.angle += (float) this.speed;
                tx += this.radius * -Mth.cos(this.angle);
                tz += this.radius * Mth.sin(this.angle);
            }
            this.setPos(tx, ty, tz);

            this.relativeX += this.relativeMotionX;
            this.relativeY += this.relativeMotionY;
            this.relativeZ += this.relativeMotionZ;
        }

        if (this.hasPhysics) {
            if (this.xd == 0 && this.prevVelX != 0) {
                this.yd *= IMPACT_FRICTION;
                this.zd *= IMPACT_FRICTION;
                this.yd += (this.random.nextDouble() * 2 - 1) * this.prevVelX * SPREAD_FACTOR;
                this.zd += (this.random.nextDouble() * 2 - 1) * this.prevVelX * SPREAD_FACTOR;
            }

            if (this.yd == 0 && this.prevVelY != 0) {
                this.xd *= IMPACT_FRICTION;
                this.zd *= IMPACT_FRICTION;
                this.xd += (this.random.nextDouble() * 2 - 1) * this.prevVelY * SPREAD_FACTOR;
                this.zd += (this.random.nextDouble() * 2 - 1) * this.prevVelY * SPREAD_FACTOR;
            }

            if (this.zd == 0 && this.prevVelZ != 0) {
                this.xd *= IMPACT_FRICTION;
                this.yd *= IMPACT_FRICTION;
                this.xd += (this.random.nextDouble() * 2 - 1) * this.prevVelZ * SPREAD_FACTOR;
                this.yd += (this.random.nextDouble() * 2 - 1) * this.prevVelZ * SPREAD_FACTOR;
            }
            double searchRadius = 20.0D;
            AABB searchBox = new AABB(this.x, this.y, this.z, this.x, this.y, this.z).inflate(searchRadius);
            List<Entity> nearbyEntities = this.level.getEntities(null, searchBox);
            Vec3 currentPos = new Vec3(this.x, this.y, this.z);
            Vec3 previousPos = new Vec3(this.xo, this.yo, this.zo);
            for (Entity e : nearbyEntities) {
                if (e instanceof ICustomHitbox customHitbox) {
                    if (customHitbox.calculateIntercept(currentPos, previousPos, 0) != null) {
                        this.remove();
                        break;
                    }
                }
            }
        }
        this.prevVelX = this.xd;
        this.prevVelY = this.yd;
        this.prevVelZ = this.zd;
    }

    @Override
    public void move(double x, double y, double z) {
        double origX = x;
        double origY = y;
        double origZ = z;

        if (this.hasPhysics && (x != 0.0D || y != 0.0D || z != 0.0D)) {
            Vec3 movement = Entity.collideBoundingBox(
                    CollisionContext.positionContext(this.y),
                    new Vec3(x, y, z),
                    this.getBoundingBox(),
                    this.level,
                    List.of()
            );
            x = movement.x;
            y = movement.y;
            z = movement.z;
        }

        if (x != 0.0D || y != 0.0D || z != 0.0D) {
            this.setBoundingBox(this.getBoundingBox().move(x, y, z));
            this.setLocationFromBoundingbox();
        }

        this.onGround = origY != y && origY < 0.0D;

        if (origX != x) {
            this.xd = 0.0D;
        }
        if (origY != y) {
            this.yd = 0.0D;
        }
        if (origZ != z) {
            this.zd = 0.0D;
        }
    }

    @Override
    public @NonNull ParticleRenderType getGroup() {
        return CompositeParticle.RENDER_TYPE;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        if (this.shaded) {
            return super.getLightCoords(partialTick);
        } else {
            return LightCoordsUtil.FULL_BRIGHT;
        }
    }

    protected Entity getLinkEntity() {
        if (this.linkEntityReference != null) {
            return this.linkEntityReference.getEntity(this.level, Entity.class);
        }
        return null;
    }

    public FacingCameraMode getFacingCameraMode() {
        return FacingCameraMode.LOOK_AT_XYZ;
    }

    /**
     * 渲染提交的入口
     *
     * @param state       渲染状态
     * @param camera      摄像机
     * @param partialTick 帧间时差
     */
    public void extract(CompositeParticleRenderState state, @NonNull Camera camera, float partialTick) {
        Vec3 renderPosition = extractPosition(state, camera, partialTick);
        Vec3 renderColor = extractColor(state, camera, partialTick);
        Quaternionf renderRotation = extractRotation(state, camera, partialTick);
        float alpha = extractAlpha(state, camera, partialTick);
        float size = extractSize(state, camera, partialTick);
        this.extractSurface(
                state,
                camera,
                renderPosition,
                renderColor,
                renderRotation,
                partialTick,
                alpha,
                size
        );
    }

    protected Vec3 extractColor(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // 计算粒子颜色
        float ageFraction = (float) this.age / this.lifetime;
        float renderRed = (this.endRed - this.startRed) * ageFraction + this.startRed;
        float renderGreen = (this.endGreen - this.startGreen) * ageFraction + this.startGreen;
        float renderBlue = (this.endBlue - this.startBlue) * ageFraction + this.startBlue;

        return new Vec3(renderRed, renderGreen, renderBlue);
    }

    protected float extractAlpha(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        return this.alpha;
    }

    public float extractSize(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        return this.scale * 0.1F;
    }

    protected Vec3 extractPosition(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // 计算粒子的渲染位置
        Vec3 cameraPos = camera.position();
        double renderX = ((this.x - this.xo) * partialTick + this.xo) - cameraPos.x();
        double renderY = ((this.y - this.yo) * partialTick + this.yo) - cameraPos.y();
        double renderZ = ((this.z - this.zo) * partialTick + this.zo) - cameraPos.z();

        return new Vec3(renderX, renderY, renderZ);
    }

    protected Quaternionf extractRotation(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick
    ) {
        // 计算粒子旋转
        Quaternionf rotation = new Quaternionf();
        this.getFacingCameraMode().setRotation(rotation, camera, partialTick);
        if (this.roll != 0.0F) {
            rotation.rotateZ(Mth.lerp(partialTick, this.oRoll, this.roll));
        }
        return rotation;
    }

    protected abstract void extractSurface(
            @NonNull CompositeParticleRenderState state,
            @NonNull Camera camera,
            @NonNull Vec3 renderPosition,
            @NonNull Vec3 renderColor,
            Quaternionf renderRotation,
            float partialTick,
            float alpha,
            float size
    );

    protected Layer getLayer() {
        if (this instanceof TextureParticle textureParticle) {
            return Layer.bySprite(textureParticle.getCurrentAtlasSprite());
        }
        return Layer.NO_TEX_QUAD;
    }
}
