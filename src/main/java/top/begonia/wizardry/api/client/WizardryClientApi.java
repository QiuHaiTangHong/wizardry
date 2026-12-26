package top.begonia.wizardry.api.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.data.ClientDataManager;
import top.begonia.wizardry.api.client.particle.CompositeParticle;
import top.begonia.wizardry.api.client.particle.utils.ParticleBuilder;
import top.begonia.wizardry.api.core.data.IResultData;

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

    public void spawnHealParticles(Level level, LivingEntity entity) {
        ParticleBuilder.spawnHealParticles(level, entity);
    }

    public void spawnShockParticles(Level level, double x, double y, double z) {
        ParticleBuilder.spawnShockParticles(level, x, y, z);
    }

    @SuppressWarnings("unchecked")
    @NotNull
    public static <T extends ParticleOptions> Optional<CompositeParticle<T>> getParticle(
            Level level,
            @NonNull T options,
            double x, double y, double z
    ) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, 0, 0, 0);
        if (particle instanceof CompositeParticle<?> compositeParticle) {
            CompositeParticle<T> result = (CompositeParticle<T>) compositeParticle;
            return Optional.of(result);
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    @NotNull
    public static <T extends ParticleOptions> Optional<CompositeParticle<T>> getParticle(
            Level level,
            @NonNull RandomSource random,
            @NonNull T options,
            double x, double y, double z,
            double radius, boolean move
    ) {
        double px = x + (random.nextDouble() * 2 - 1) * radius;
        double py = y + (random.nextDouble() * 2 - 1) * radius;
        double pz = z + (random.nextDouble() * 2 - 1) * radius;

        Particle particle = Minecraft.getInstance().particleEngine.createParticle(options, px, py, pz, 0, 0, 0);
        if (particle instanceof CompositeParticle<?> compositeParticle) {
            if (move) {
                compositeParticle.speed(px - x, py - y, pz - z);
            }
            return Optional.of((CompositeParticle<T>) compositeParticle);
        }
        return Optional.empty();
    }
}
