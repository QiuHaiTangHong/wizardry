package top.begonia.wizardry.api.client.particle.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.particle.CompositeParticle;
import top.begonia.wizardry.core.registry.WizardryParticles;

import java.util.Random;

public final class ParticleBuilder {
    public static final ParticleBuilder instance = new ParticleBuilder();
    private ParticleOptions options;
    private boolean building = false;
    private double x, y, z;
    private double vx, vy, vz;
    private float r, g, b;
    private float fr, fg, fb;
    private double radius;
    private double rpt;
    private int lifetime;
    private boolean gravity;
    private boolean shaded;
    private boolean collide;
    private float scale;
    private Entity entity;
    private float yaw, pitch;
    private double tx, ty, tz;
    private double tvx, tvy, tvz;
    private Entity target;
    private long seed;
    private double length;

    private ParticleBuilder() {
        reset();
    }

    /**
     * Starts building a particle of the given type. Static convenience version of
     * {@link ParticleBuilder#particle(ParticleOptions)}; makes code more concise.
     *
     * @param options The type of particle to build
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is already building.
     */
    public static ParticleBuilder create(ParticleOptions options) {
        return ParticleBuilder.instance.particle(options);
    }

    public ParticleBuilder particle(ParticleOptions options) {
        if (building) {
            throw new IllegalStateException("Already building! Particle being built: " + getCurrentParticleString());
        }
        this.options = options;
        this.building = true;
        return this;
    }

    private String getCurrentParticleString() {
        return String.format("[ Type: %s, Position: (%s, %s, %s), Velocity: (%s, %s, %s), Colour: (%s, %s, %s), "
                        + "Fade Colour: (%s, %s, %s), Radius: %s, Revs/tick: %s, Lifetime: %s, Gravity: %s, Shaded: %s, "
                        + "Scale: %s, Entity: %s ]",
                options, x, y, z, vx, vy, vz, r, g, b, fr, fg, fb, radius, rpt, lifetime, gravity, shaded, scale, entity);
    }

    /**
     * Sets the position of the particle being built. If unspecified, this defaults to the origin (0, 0, 0). If an entity
     * is specified using {@link ParticleBuilder#entity(Entity)}, this will be <i>relative to</i> that entity's position.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param x The x coordinate to set
     * @param y The y coordinate to set
     * @param z The z coordinate to set
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder pos(double x, double y, double z) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    /**
     * Sets the position of the particle being built. This is a vector-based alternative to {@link ParticleBuilder#pos(
     *double, double, double)}, allowing for even more concise code when a vector is available.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param pos A vector representing the coordinates of the particle to be built.
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder pos(@NonNull Vec3 pos) {
        return pos(pos.x, pos.y, pos.z);
    }

    /**
     * Sets the velocity of the particle being built. If unspecified, this defaults to the particle's default velocity,
     * specified within its constructor.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param vx The x velocity to set
     * @param vy The y velocity to set
     * @param vz The z velocity to set
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder vel(double vx, double vy, double vz) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.vx = vx;
        this.vy = vy;
        this.vz = vz;
        return this;
    }

    /**
     * Sets the velocity of the particle being built. This is a vector-based alternative to {@link ParticleBuilder#vel(
     *double, double, double)}, allowing for even more concise code when a vector is available.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param vel A vector representing the velocity of the particle to be built.
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder vel(@NonNull Vec3 vel) {
        return vel(vel.x, vel.y, vel.z);
    }

    /**
     * Sets the colour of the particle being built. If unspecified, this defaults to the particle's default colour,
     * specified within its constructor. <i>If all colour components are 0 or 1, at least one must have the float suffix
     * ({@code f} or {@code F}) or the integer overload will be used instead, causing the particle to appear black!</i>
     * <p></p>
     * <b>Affects:</b> All particle types except {@link WizardryParticles#ICE ICE}, {@link WizardryParticles#MAGIC_BUBBLE MAGIC_BUBBLE}
     * and {@link WizardryParticles#MAGIC_FIRE MAGIC_FIRE}
     *
     * @param r The red colour component to set; will be clamped to between 0 and 1
     * @param g The green colour component to set; will be clamped to between 0 and 1
     * @param b The blue colour component to set; will be clamped to between 0 and 1
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder clr(float r, float g, float b) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.r = Mth.clampedLerp(r, 0, 1);
        this.g = Mth.clampedLerp(g, 0, 1);
        this.b = Mth.clampedLerp(b, 0, 1);
        return this;
    }

    /**
     * Sets the colour of the particle being built. This is an 8-bit (0-255) integer version of
     * {@link ParticleBuilder#clr(float, float, float)}.
     * <p></p>
     * <b>Affects:</b> All particle types except {@link WizardryParticles#ICE ICE}, {@link WizardryParticles#MAGIC_BUBBLE MAGIC_BUBBLE}
     * and {@link WizardryParticles#MAGIC_FIRE MAGIC_FIRE}
     *
     * @param r The red colour component to set; will be clamped to between 0 and 255
     * @param g The green colour component to set; will be clamped to between 0 and 255
     * @param b The blue colour component to set; will be clamped to between 0 and 255
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder clr(int r, int g, int b) {
        return this.clr(r / 255f, g / 255f, b / 255f); // Yes, 255 is correct and not 256, or else we can't have pure white
    }

    /**
     * Sets the colour of the particle being built. This is a 6-digit hex colour version of
     * {@link ParticleBuilder#clr(float, float, float)}.
     * <p></p>
     * <b>Affects:</b> All particle types except {@link WizardryParticles#ICE ICE}, {@link WizardryParticles#MAGIC_BUBBLE MAGIC_BUBBLE}
     * and {@link WizardryParticles#MAGIC_FIRE MAGIC_FIRE}
     *
     * @param hex The colour to be set, as a packed 6-digit hex integer (e.g. 0xff0000).
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder clr(int hex) {
        int r = (hex & 0xFF0000) >> 16;
        int g = (hex & 0xFF00) >> 8;
        int b = (hex & 0xFF);
        return this.clr(r, g, b);
    }

    /**
     * Sets the fade colour of the particle being built. If unspecified, this defaults to the whatever the particle's base
     * colour is. <i>If all colour components are 0 or 1, at least one must have the float suffix
     * ({@code f} or {@code F}) or the integer overload will be used instead, causing the particle to appear black!</i>
     * <p></p>
     * <b>Affects:</b> All particle types except {@link WizardryParticles#ICE ICE}, {@link WizardryParticles#MAGIC_BUBBLE MAGIC_BUBBLE}
     * and {@link WizardryParticles#MAGIC_FIRE MAGIC_FIRE}
     *
     * @param r The red colour component to set; will be clamped to between 0 and 1
     * @param g The green colour component to set; will be clamped to between 0 and 1
     * @param b The blue colour component to set; will be clamped to between 0 and 1
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder fade(float r, float g, float b) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.fr = Mth.clampedLerp(r, 0, 1);
        this.fg = Mth.clampedLerp(g, 0, 1);
        this.fb = Mth.clampedLerp(b, 0, 1);
        return this;
    }

    /**
     * Sets the fade colour of the particle being built. This is an 8-bit (0-255) integer version of
     * {@link ParticleBuilder#fade(float, float, float)}.
     * <p></p>
     * <b>Affects:</b> All particle types except {@link WizardryParticles#ICE ICE}, {@link WizardryParticles#MAGIC_BUBBLE MAGIC_BUBBLE}
     * and {@link WizardryParticles#MAGIC_FIRE MAGIC_FIRE}
     *
     * @param r The red colour component to set; will be clamped to between 0 and 255
     * @param g The green colour component to set; will be clamped to between 0 and 255
     * @param b The blue colour component to set; will be clamped to between 0 and 255
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder fade(int r, int g, int b) {
        return this.fade(r / 255f, g / 255f, b / 255f); // Yes, 255 is correct and not 256, or else we can't have pure white
    }

    /**
     * Sets the fade colour of the particle being built. This is a 6-digit hex colour version of
     * {@link ParticleBuilder#fade(float, float, float)}.
     * <p></p>
     * <b>Affects:</b> All particle types except {@link WizardryParticles#ICE ICE}, {@link WizardryParticles#MAGIC_BUBBLE MAGIC_BUBBLE}
     * and {@link WizardryParticles#MAGIC_FIRE MAGIC_FIRE}
     *
     * @param hex The colour to be set, as a packed 6-digit hex integer (e.g. 0xff0000).
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder fade(int hex) {
        int r = (hex & 0xFF0000) >> 16;
        int g = (hex & 0xFF00) >> 8;
        int b = (hex & 0xFF);
        return this.fade(r, g, b);
    }

    /**
     * Sets the scale of the particle being built. If unspecified, this defaults to 1.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param scale The scale to set, as a multiple of the particle's default scale
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder scale(float scale) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.scale = scale;
        return this;
    }

    /**
     * Sets the lifetime of the particle being built. If unspecified, this defaults to the particle's default lifetime,
     * specified within its constructor.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param lifetime The lifetime to set in ticks
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder time(int lifetime) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.lifetime = lifetime;
        return this;
    }

    /**
     * Sets the seed of the particle being built. If unspecified, this defaults to the particle's default seed,
     * specified within its constructor (this is normally chosen at random).
     * <p></p>
     * <i>Pro tip: to get a particle to stay the same while a continuous spell is in use (but change between casts),
     * use {@code .seed(world.getTotalWorldTime() - ticksInUse)}.</i>
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param seed The seed to set
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder seed(long seed) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.seed = seed;
        return this;
    }

    /**
     * Sets the spin parameters of the particle being built. If unspecified, these both default to 0.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param radius The rotation radius to set
     * @param speed  The rotation speed to set, in revolutions per tick
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder spin(double radius, double speed) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.radius = radius;
        this.rpt = speed;
        return this;
    }

    // Used to say Affects: {@link WizardryParticles#ICE}, {@link Type#SPARKLE} - not sure that's true anymore

    /**
     * Sets the gravity of the particle being built. If unspecified, this defaults to false.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param gravity True to enable gravity for the particle, false to disable
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder gravity(boolean gravity) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.gravity = gravity;
        return this;
    }

    /**
     * Sets the shading of the particle being built. If unspecified, this defaults to false.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param shaded True to enable shading for the particle, false for full brightness
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder shaded(boolean shaded) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.shaded = shaded;
        return this;
    }

    /**
     * Sets the collisions of the particle being built. If unspecified, this defaults to false.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param collide True to enable block collisions for the particle, false to disable
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder collide(boolean collide) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.collide = collide;
        return this;
    }

    /**
     * Sets the entity of the particle being built. This will cause the particle to move with the given entity, and will
     * make the position specified using {@link ParticleBuilder#pos(double, double, double)} <i>relative to</i> that
     * entity's position.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param entity The entity to set (passing in null will do nothing but will not cause any problems, so for the sake
     *               of conciseness it is not necessary to perform a null check on the passed-in argument)
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder entity(Entity entity) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.entity = entity;
        return this;
    }

    /**
     * Sets the rotation of the particle being built. If unspecified, the particle will use the default behaviour and
     * rotate to face the viewer.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param yaw   The yaw angle to set in degrees, where 0 is south.
     * @param pitch The pitch angle to set in degrees, where 0 is horizontal.
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder face(float yaw, float pitch) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.yaw = yaw;
        this.pitch = pitch;
        return this;
    }

    /**
     * Sets the rotation of the particle being built. This is an {@code EnumFacing}-based alternative to {@link
     * ParticleBuilder#face(float, float)} which sets the yaw and pitch to the appropriate angles for the given facing.
     * For example, if the given facing is {@code NORTH}, the particle will render parallel to the north face of blocks.
     * If unspecified, the particle will use the default behaviour and rotate to face the viewer.
     * <p></p>
     * <b>Affects:</b> All particle types
     *
     * @param direction The {@code EnumFacing} direction to set.
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder face(@NonNull Direction direction) {
        return face(direction.toYRot(), direction.getAxis().isVertical() ? direction.getAxisDirection().getStep() * 90 : 0);
    }

    // ============================================= Targeted-only methods =============================================

    /**
     * Sets the target of the particle being built. This will cause the particle to stretch to touch the given position.
     * <p></p>
     * <b>Affects:</b> Targeted particles, namely {@link WizardryParticles#BEAM BEAM}, {@link WizardryParticles#LIGHTNING LIGHTNING} and {@link WizardryParticles#VINE VINE}
     *
     * @param x The target x-coordinate to set
     * @param y The target y-coordinate to set
     * @param z The target z-coordinate to set
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder target(double x, double y, double z) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.tx = x;
        this.ty = y;
        this.tz = z;
        return this;
    }

    /**
     * Sets the target of the particle being built. This is a vector-based alternative to
     * {@link ParticleBuilder#target(double, double, double)}, allowing for even more concise code when a vector is
     * available.
     * <p></p>
     * <b>Affects:</b> Targeted particles, namely {@link WizardryParticles#BEAM BEAM}, {@link WizardryParticles#LIGHTNING LIGHTNING} and {@link WizardryParticles#VINE VINE}
     *
     * @param pos A vector representing the target position of the particle to be built.
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder target(Vec3 pos) {
        return target(pos.x, pos.y, pos.z);
    }

    /**
     * Sets the target point velocity of the particle being built. This will cause the position it stretches to touch to move
     * at the given velocity. Has no effect unless {@link ParticleBuilder#target(double, double, double)} or one of its
     * overloads is also set. <p></p>
     * <b>Affects:</b> Targeted particles, namely {@link WizardryParticles#BEAM BEAM}, {@link WizardryParticles#LIGHTNING LIGHTNING} and {@link WizardryParticles#VINE VINE}
     *
     * @param vx The target point x velocity to set
     * @param vy The target point y velocity to set
     * @param vz The target point z velocity to set
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder tvel(double vx, double vy, double vz) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.tvx = vx;
        this.tvy = vy;
        this.tvz = vz;
        return this;
    }

    /**
     * Sets the target point velocity of the particle being built. This is a vector-based alternative to
     * {@link ParticleBuilder#tvel(double, double, double)}, allowing for even more concise code when a vector is
     * available.
     * <p></p>
     * <b>Affects:</b> Targeted particles, namely {@link WizardryParticles#BEAM BEAM}, {@link WizardryParticles#LIGHTNING LIGHTNING} and {@link WizardryParticles#VINE VINE}
     *
     * @param vel A vector representing the target point velocity of the particle to be built.
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder tvel(@NonNull Vec3 vel) {
        return tvel(vel.x, vel.y, vel.z);
    }

    /**
     * Sets the target and target velocity of the particle being built. This method takes an origin entity and a
     * position and estimates the position of the target point based on the given entity's rotational velocities and its
     * distance from the given position.
     * <p></p>
     * <b>Affects:</b> Targeted particles, namely {@link WizardryParticles#BEAM BEAM}, {@link WizardryParticles#LIGHTNING LIGHTNING} and {@link WizardryParticles#VINE VINE}
     *
     * @param length The length of the particle being built.
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder length(double length) {
        this.length = length;
        return this;
    }

    /**
     * Sets the target of the particle being built. This will cause the particle to stretch to touch the given entity.
     * <p></p>
     * <b>Affects:</b> Targeted particles, namely {@link WizardryParticles#BEAM BEAM}, {@link WizardryParticles#LIGHTNING LIGHTNING} and {@link WizardryParticles#VINE VINE}
     *
     * @param target The entity to set
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public ParticleBuilder target(Entity target) {
        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }
        this.target = target;
        return this;
    }

    /**
     * Spawns the particle that has been built and resets the particle builder.
     *
     * @param level The world in which to spawn the particle
     * @throws IllegalStateException if the particle builder is not yet building.
     */
    public void spawn(Level level) {

        if (!building) {
            throw new IllegalStateException("Not building yet!");
        }

        if (x == 0 && y == 0 && z == 0 && entity == null) {
            Wizardry.LOGGER.warn("Spawning particle at (0, 0, 0) - are you"
                    + " sure the position/entity has been set correctly?");
        }

        if (!level.isClientSide()) {
            Wizardry.LOGGER.warn("ParticleBuilder.spawn(...) called on the server side! ParticleBuilder has prevented a "
                    + "server crash, but calling it on the server will do nothing. Consider adding a world.isRemote check.");
            // Must stop here because the line after this if statement would crash the server!
            reset();
            return;
        }

        Particle tempParticle = Minecraft.getInstance().particleEngine.createParticle(this.options, this.x, this.y, this.z, 0, 0, 0);

        if (!(tempParticle instanceof CompositeParticle<?> particle)) {
            // No need to display a warning here, we already did it in the client proxy
            reset();
            return;
        }

        // Anything with an if statement here allows default values to be set in particle constructors
        if (!Double.isNaN(vx) && !Double.isNaN(vy) && !Double.isNaN(vz)) {
            particle.setParticleSpeed(vx, vy, vz);
        }
        if (r >= 0 && g >= 0 && b >= 0) {
            particle.startColor(r, g, b);
        }
        if (fr >= 0 && fg >= 0 && fb >= 0) {
            particle.endColor(fr, fg, fb);
        }
        if (lifetime >= 0) {
            particle.setLifetime(lifetime);
        }
        if (radius > 0) {
            particle.spin(radius, rpt);
        }
        if (!Float.isNaN(yaw) && !Float.isNaN(pitch)) {
            particle.facing(yaw, pitch);
        }
        if (!Double.isNaN(tvx) && !Double.isNaN(tvy) && !Double.isNaN(tvz)) {
            particle.targetVelocity(tvx, tvy, tvz);
        }
        if (length > 0) {
            particle.length(length);
        }

        particle.scale(scale);
        particle.gravity(gravity);
        particle.shaded(shaded);
        particle.physics(collide);
        particle.linkEntity(entity);
        particle.targetPosition(tx, ty, tz);
        particle.targetEntity(target);

        Minecraft.getInstance().particleEngine.add(particle);

        reset();
    }

    /**
     * Resets the state of the particle builder and resets all the builder variables to their default values.
     */
    private void reset() {
        this.building = false;
        this.options = null;
        this.x = 0;
        this.y = 0;
        this.z = 0;
        // NaN indicates the velocity was not set (can't use -1 since it could very reasonably be -1)
        // For all other values -1 indicates the value was not set
        this.vx = Double.NaN;
        this.vy = Double.NaN;
        this.vz = Double.NaN;
        this.r = -1;
        this.g = -1;
        this.b = -1;
        this.fr = -1;
        this.fg = -1;
        this.fb = -1;
        this.radius = 0;
        this.rpt = 0;
        this.lifetime = -1;
        this.gravity = false;
        this.shaded = false;
        this.collide = false;
        this.scale = 1;
        this.entity = null;
        this.yaw = Float.NaN;
        this.pitch = Float.NaN;
        this.tx = Double.NaN;
        this.ty = Double.NaN;
        this.tz = Double.NaN;
        this.tvx = Double.NaN;
        this.tvy = Double.NaN;
        this.tvz = Double.NaN;
        this.target = null;
        this.seed = 0;
        this.length = -1;
    }

    // ============================================== Convenience methods ==============================================

    // These may seem to go against the whole point of this class, but of course they return the ParticleBuilder instance
    // so anything else can still be chained onto them - centralising commonly-used particle spawning patterns without
    // losing any of the flexibility of the particle builder. In addition, callers of these methods are still free to
    // change any of the parameters that were set within them afterwards.

    /**
     * Starts building a particle of the given type and positions it randomly within the given entity's bounding box.
     * Equivalent to calling {@code ParticleBuilder.create(type).pos(...)}; users should chain any additional builder
     * methods onto this one and finish with {@code .spawn(world)} as normal.
     * Used extensively with summoned creatures; makes code much neater and more concise.
     * <p></p>
     * <i>N.B. this does <b>not</b> cause the particle to move with the given entity.</i>
     *
     * @param options The type of particle to build
     * @param entity  The entity to position the particle at
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is already building.
     */
    public static ParticleBuilder create(ParticleOptions options, Entity entity) {

        double x = entity.position().x() + (entity.level().getRandom().nextDouble() - 0.5D) * (double) entity.getBbWidth();
        double y = entity.position().y() + entity.level().getRandom().nextDouble() * (double) entity.getBbHeight();
        double z = entity.position().z() + (entity.level().getRandom().nextDouble() - 0.5D) * (double) entity.getBbWidth();

        return ParticleBuilder.instance.particle(options).pos(x, y, z);
    }

    /**
     * Starts building a particle of the given type and positions it randomly within the given radius of the given position,
     * with velocity proportional to distance from the given position if move is true. Good for making explosion-type effects.
     * Equivalent to calling {@code ParticleBuilder.create(type).pos(...).vel(...)}; users should chain any additional builder
     * methods onto this one and finish with {@code .spawn(world)} as normal.
     *
     * @param options The type of particle to build
     * @param random  An RNG instance
     * @param x       The x coordinate of the centre of the region in which to position the particle
     * @param y       The y coordinate of the centre of the region in which to position the particle
     * @param z       The z coordinate of the centre of the region in which to position the particle
     * @param radius  The radius of the region in which to position the particle
     * @param move    Whether the particle should move outwards from the centre (note that if this is false, the particle's
     *                default velocity will apply)
     * @return The particle builder instance, allowing other methods to be chained onto this one
     * @throws IllegalStateException if the particle builder is already building.
     */
    public static ParticleBuilder create(ParticleOptions options, Random random, double x, double y, double z, double radius, boolean move) {

        double px = x + (random.nextDouble() * 2 - 1) * radius;
        double py = y + (random.nextDouble() * 2 - 1) * radius;
        double pz = z + (random.nextDouble() * 2 - 1) * radius;

        if (move) {
            return ParticleBuilder.instance.particle(options).pos(px, py, pz).vel(px - x, py - y, pz - z);
        }

        return ParticleBuilder.instance.particle(options).pos(px, py, pz);
    }

    // Methods for spawning specific effects (similar to the FX playing methods with the ids in RenderGlobal)

    /**
     * Spawns spark and large smoke particles (8 of each) within a 1x1x1 volume centred on the given position.
     */
    public static void spawnShockParticles(Level level, double x, double y, double z) {

        double px, py, pz;

        for (int i = 0; i < 8; i++) {
            px = x + level.getRandom().nextDouble() - 0.5;
            py = y + level.getRandom().nextDouble() - 0.5;
            pz = z + level.getRandom().nextDouble() - 0.5;
            ParticleBuilder.create(WizardryParticles.SPARK.get()).pos(px, py, pz).spawn(level);
            px = x + level.getRandom().nextDouble() - 0.5;
            py = y + level.getRandom().nextDouble() - 0.5;
            pz = z + level.getRandom().nextDouble() - 0.5;
            level.addParticle(ParticleTypes.LARGE_SMOKE, px, py, pz, 0, 0, 0);
        }
    }

    /**
     * Spawns golden-yellow sparkle particles around the given entity's head and a golden-yellow buff particle around
     * its entire body.
     */
    public static void spawnHealParticles(Level level, Entity entity) {

        for (int i = 0; i < 10; i++) {
            double x = entity.position().x() + level.getRandom().nextDouble() * 2 - 1;
            double y = entity.position().y() + entity.getEyeHeight() - 0.5 + level.getRandom().nextDouble();
            double z = entity.position().z() + level.getRandom().nextDouble() * 2 - 1;
            ParticleBuilder.create(WizardryParticles.SPARKLE.get())
                    .pos(x, y, z)
                    .vel(0, 0.1, 0)
                    .clr(1, 1, 0.3f)
                    .spawn(level);
        }

        ParticleBuilder.create(WizardryParticles.BUFF.get())
                .entity(entity)
                .clr(1, 1, 0.3f)
                .spawn(level);
    }
}
