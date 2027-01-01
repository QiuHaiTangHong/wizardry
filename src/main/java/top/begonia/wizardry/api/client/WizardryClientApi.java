package top.begonia.wizardry.api.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.data.ClientDataManager;
import top.begonia.wizardry.api.client.particle.extension.ParticleConfigurator;
import top.begonia.wizardry.api.core.data.IResultData;
import top.begonia.wizardry.core.registry.WizardryParticles;

import java.util.Map;
import java.util.Optional;

public class WizardryClientApi {
    private static final WizardryClientApi INSTANCE = new WizardryClientApi();
    private final ClientDataManager dataManager = new ClientDataManager();

    private WizardryClientApi() {
    }

    public static WizardryClientApi getInstance() {
        return WizardryClientApi.INSTANCE;
    }

    public void init(@NonNull IEventBus modEventBus, @NonNull ModContainer modContainer) {
        modEventBus.addListener(this::onRegisterReloadListeners);
    }

    private void onRegisterReloadListeners(final @NonNull AddClientReloadListenersEvent event) {
        event.addListener(
                Identifier.fromNamespaceAndPath(Wizardry.MODID, "data_manager"),
                this.dataManager
        );
    }

    public ClientDataManager dataManager() {
        return this.dataManager;
    }

    public <T extends IResultData> Optional<T> getData(Identifier identifier, Class<T> type) {
        return this.dataManager.getData(identifier, type);
    }

    public <T extends IResultData> Map<Identifier, T> getAllDataByType(Class<T> expectedType) {
        return this.dataManager.getAllDataByType(expectedType);
    }

    public void spawnHealParticles(Level level, @NonNull LivingEntity entity) {
        Vec3 entityPos = entity.position();
        for (int i = 0; i < 10; i++) {
            double x = entityPos.x() + level.getRandom().nextDouble() * 2 - 1;
            double y = entityPos.y() + entity.getEyeHeight() - 0.5 + level.getRandom().nextDouble();
            double z = entityPos.z() + level.getRandom().nextDouble() * 2 - 1;
            WizardryClientApi.getParticle(
                    level,
                    WizardryParticles.SPARKLE.get(),
                    x, y, z
            ).ifPresent(p -> p.speed(0, 0.1, 0)
                    .color(1, 1, 0.3F)
            );
        }

        WizardryClientApi.getParticle(
                level,
                WizardryParticles.BUFF.get(),
                entityPos.x(), entityPos.y(), entityPos.z()
        ).ifPresent(p -> p.linkEntity(entity)
                .color(1, 1, 0.3F)
        );
    }

    public void spawnShockParticles(Level level, double x, double y, double z) {
        double px, py, pz;
        for (int i = 0; i < 8; i++) {
            px = x + level.getRandom().nextDouble() - 0.5;
            py = y + level.getRandom().nextDouble() - 0.5;
            pz = z + level.getRandom().nextDouble() - 0.5;
            WizardryClientApi.getParticle(
                    level,
                    WizardryParticles.SPARK.get(),
                    px, py, pz
            );
            px = x + level.getRandom().nextDouble() - 0.5;
            py = y + level.getRandom().nextDouble() - 0.5;
            pz = z + level.getRandom().nextDouble() - 0.5;
            level.addParticle(
                    ParticleTypes.LARGE_SMOKE,
                    px, py, pz,
                    0, 0, 0
            );
        }
    }

    @NotNull
    public static <T extends ParticleOptions> Optional<ParticleConfigurator> getParticle(
            Level level,
            @NonNull T options,
            double x, double y, double z
    ) {
        return Optional.ofNullable(createParticle(options, x, y, z));
    }

    @NotNull
    public static <T extends ParticleOptions> Optional<ParticleConfigurator> getParticle(
            Level level,
            @NonNull RandomSource random,
            @NonNull T options,
            double x, double y, double z,
            double radius, boolean move
    ) {
        double px = x + (random.nextDouble() * 2 - 1) * radius;
        double py = y + (random.nextDouble() * 2 - 1) * radius;
        double pz = z + (random.nextDouble() * 2 - 1) * radius;

        ParticleConfigurator particleConfigurator = createParticle(options, px, py, pz);
        if (move && particleConfigurator != null) {
            particleConfigurator.speed(px - x, py - y, pz - z);
        }
        return Optional.ofNullable(particleConfigurator);
    }

    private static <T extends ParticleOptions> @Nullable ParticleConfigurator createParticle(T options, double x, double y, double z) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, 0, 0, 0);
        if (particle instanceof ParticleConfigurator particleConfigurator) {
            return particleConfigurator;
        }
        return null;
    }
}
