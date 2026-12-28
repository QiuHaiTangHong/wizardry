package top.begonia.wizardry.api.client.particle.renderer;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.CompositeParticle;

import java.util.Objects;

public class CompositeParticleGroup extends ParticleGroup<CompositeParticle<?>> {
    private final CompositeParticleRenderState particleTypeRenderState = new CompositeParticleRenderState();

    public CompositeParticleGroup(ParticleEngine engine) {
        super(engine);
    }

    @Override
    public @NonNull ParticleGroupRenderState extractRenderState(@NonNull Frustum frustum, @NonNull Camera camera, float partialTickTime) {
        for (CompositeParticle<?> particle : this.particles) {
            if (!particle.shouldCullByFrustumPoint() || frustum.pointInFrustum(particle.x(), particle.y(), particle.z())) {
                try {
                    particle.extract(this.particleTypeRenderState, camera, partialTickTime);
                } catch (Throwable throwable) {
                    CrashReport report = CrashReport.forThrowable(throwable, "Rendering Particle");
                    CrashReportCategory category = report.addCategory("Particle being rendered");
                    Objects.requireNonNull(particle);
                    category.setDetail("Particle", particle::toString);
                    throw new ReportedException(report);
                }
            }
        }

        return this.particleTypeRenderState;
    }
}
