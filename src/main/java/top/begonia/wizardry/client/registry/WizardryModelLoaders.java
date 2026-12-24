package top.begonia.wizardry.client.registry;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.client.model.loader.WizardryModelLoader;

public final class WizardryModelLoaders {
    public static final DeferredRegister<UnbakedModelLoader<?>> UNBAKED_MODEL_LOADER = DeferredRegister.create(
            NeoForgeClientRegistries.Keys.UNBAKED_MODEL_LOADER,
            Wizardry.MODID
    );

    public static final DeferredHolder<UnbakedModelLoader<?>, WizardryModelLoader> MODEL_LOADER = UNBAKED_MODEL_LOADER.register(
            "wizardry_model_loader",
            WizardryModelLoader::new
    );

    public static void register(IEventBus eventBus) {
        UNBAKED_MODEL_LOADER.register(eventBus);
    }
}
