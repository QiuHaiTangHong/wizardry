package top.begonia.wizardry.api.client.particle.impl;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.particle.CompositeParticle;
import top.begonia.wizardry.api.client.particle.extension.DelayedParticle;
import top.begonia.wizardry.api.client.particle.options.TargetParticleOptions;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleRenderState;

import javax.annotation.Nullable;

public abstract class TargetedParticle<T extends TargetParticleOptions> extends CompositeParticle<T> {
    protected static final double THIRD_PERSON_AXIAL_OFFSET = 1.2;
    protected double virtualTargetX = Double.NaN;
    protected double virtualTargetY = Double.NaN;
    protected double virtualTargetZ = Double.NaN;
    protected double virtualTargetVelocityX = Double.NaN;
    protected double virtualTargetVelocityY = Double.NaN;
    protected double virtualTargetVelocityZ = Double.NaN;
    protected double length;

    @Nullable
    protected EntityReference<Entity> target = null;

    public TargetedParticle(
            @NonNull T options,
            ClientLevel level,
            double x, double y, double z,
            double xa, double ya, double za,
            RandomSource randomSource
    ) {
        super(options, level, x, y, z, xa, ya, za, randomSource);
    }

    protected boolean shouldApplyOriginOffset() {
        return true;
    }

    @Override
    public DelayedParticle virtualTargetPosition(double x, double y, double z) {
        this.virtualTargetX = x;
        this.virtualTargetY = y;
        this.virtualTargetZ = z;
        return this;
    }

    @Override
    public DelayedParticle virtualTargetVelocity(double vx, double vy, double vz) {
        this.virtualTargetVelocityX = vx;
        this.virtualTargetVelocityY = vy;
        this.virtualTargetVelocityZ = vz;
        return this;
    }

    @Override
    public DelayedParticle targetEntity(Entity target) {
        this.target = EntityReference.of(target);
        return this;
    }

    @Override
    public DelayedParticle length(double length) {
        this.length = length;
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        if (!Double.isNaN(virtualTargetVelocityX)
                && !Double.isNaN(virtualTargetVelocityY)
                && !Double.isNaN(virtualTargetVelocityZ)
        ) {
            this.virtualTargetX += this.virtualTargetVelocityX;
            this.virtualTargetY += this.virtualTargetVelocityY;
            this.virtualTargetZ += this.virtualTargetVelocityZ;
        }
    }

    protected Entity getTargetEntity() {
        if (this.target != null) {
            return this.target.getEntity(this.level, Entity.class);
        }
        return null;
    }

    @Override
    public void extract(CompositeParticleRenderState state, @NonNull Camera camera, float partialTick) {
        Vec3 startPosition = this.extractStartPosition(state, camera, partialTick);
        Vec3 endPosition = this.extractEndPosition(state, camera, partialTick);
        if (Double.isNaN(endPosition.x)
                || Double.isNaN(endPosition.y)
                || Double.isNaN(endPosition.z)) {
            Wizardry.LOGGER.warn("Attempted to render a targeted particle, but neither its target entity nor target"
                    + "position was set, and it either had no length assigned or was not linked to an entity!");
            return;
        }
        double length = this.extractLength(state, camera, partialTick, startPosition, endPosition);
        Quaternionf rotation = this.extractRotation(state, camera, partialTick, startPosition, endPosition);
        this.extractSurface(state, camera, startPosition, endPosition, rotation, partialTick, length);
    }

    protected Vec3 extractStartPosition(CompositeParticleRenderState state, @NonNull Camera camera, float partialTick) {
        float startX = (float) (this.xo + (this.x - this.xo) * partialTick);
        float startY = (float) (this.yo + (this.y - this.yo) * partialTick);
        float startZ = (float) (this.zo + (this.z - this.zo) * partialTick);

        // Translates the particle a short distance in front of the entity
        Entity linkEntity = this.getLinkEntity();
        if (linkEntity != null && this.shouldApplyOriginOffset()) {
            if (linkEntity != camera.entity()
                    || !Minecraft.getInstance().options.getCameraType().isFirstPerson()
            ) {
                Vec3 look = linkEntity.getViewVector(partialTick).scale(THIRD_PERSON_AXIAL_OFFSET);
                startX = (float) (startX + look.x);
                startY = (float) (startY + look.y);
                startZ = (float) (startZ + look.z);
            }
        }

        Vec3 cameraPos = camera.position();
        return new Vec3(startX - cameraPos.x(), startY - cameraPos.y(), startZ - cameraPos.z());
    }

    protected Vec3 extractEndPosition(CompositeParticleRenderState state, @NonNull Camera camera, float partialTick) {
        Entity targetEntity = this.getTargetEntity();
        Entity linkEntity = this.getLinkEntity();
        double targetX = this.virtualTargetX;
        double targetY = this.virtualTargetY;
        double targetZ = this.virtualTargetZ;
        if (targetEntity != null) {
            targetX = targetEntity.xo + (targetEntity.getX() - targetEntity.xo) * partialTick;
            double correction = targetEntity.getY() - targetEntity.yo;
            targetY = targetEntity.yo + (targetEntity.getY() - targetEntity.yo) * partialTick
                    + targetEntity.getBbHeight() / 2 + correction;
            targetZ = targetEntity.zo + (targetEntity.getZ() - targetEntity.zo) * partialTick;
        } else if (linkEntity != null && this.length > 0) {
            Vec3 look = linkEntity.getViewVector(partialTick).scale(length);
            targetX = x + look.x;
            targetY = y + look.y;
            targetZ = z + look.z;
        }
        Vec3 cameraPos = camera.position();
        return new Vec3(targetX - cameraPos.x(), targetY - cameraPos.y(), targetZ - cameraPos.z());
    }

    protected double extractLength(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick,
            @NonNull Vec3 startPosition,
            @NonNull Vec3 endPosition
    ) {
        double dx = endPosition.x - startPosition.x;
        double dy = endPosition.y - startPosition.y;
        double dz = endPosition.z - startPosition.z;
        if (!Double.isNaN(virtualTargetVelocityX)
                && !Double.isNaN(virtualTargetVelocityY)
                && !Double.isNaN(virtualTargetVelocityZ)
        ) {
            dx += partialTick * this.virtualTargetVelocityX;
            dy += partialTick * this.virtualTargetVelocityY;
            dz += partialTick * this.virtualTargetVelocityZ;
        }
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    protected Quaternionf extractRotation(
            CompositeParticleRenderState state,
            @NonNull Camera camera,
            float partialTick,
            @NonNull Vec3 startPosition,
            @NonNull Vec3 endPosition
    ) {
        double dx = endPosition.x - startPosition.x;
        double dy = endPosition.y - startPosition.y;
        double dz = endPosition.z - startPosition.z;

        if (!Double.isNaN(virtualTargetVelocityX)
                && !Double.isNaN(virtualTargetVelocityY)
                && !Double.isNaN(virtualTargetVelocityZ)) {
            dx += partialTick * this.virtualTargetVelocityX;
            dy += partialTick * this.virtualTargetVelocityY;
            dz += partialTick * this.virtualTargetVelocityZ;
        }

        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.atan2(dx, dz);
        float pitch = (float) Math.atan2(-dy, horizontal);
        return new Quaternionf().rotationY(yaw).rotateX(pitch);
    }

    protected abstract void extractSurface(
            @NonNull CompositeParticleRenderState state,
            @NonNull Camera camera,
            @NonNull Vec3 startPosition,
            @NonNull Vec3 endPosition,
            Quaternionf renderRotation,
            float partialTick,
            double length
    );
}
