package top.begonia.wizardry.client.registry;

import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.client.gui.ArcaneWorkbenchScreen;
import top.begonia.wizardry.client.gui.BookshelfScreen;
import top.begonia.wizardry.core.inventory.menu.ArcaneWorkbenchMenu;
import top.begonia.wizardry.core.inventory.menu.BookshelfMenu;
import top.begonia.wizardry.core.registry.WizardryMenus;

public final class WizardryMenuScreens {
    public static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(Wizardry.MODID);

    public static final DeferredHolder<MenuScreens.ScreenConstructor<?, ?>, MenuScreens.ScreenConstructor<ArcaneWorkbenchMenu, ArcaneWorkbenchScreen>> ARCANE_WORKBENCH_SCREEN = MENU_SCREENS.registerScreen(
            WizardryMenus.ARCANE_WORKBENCH,
            ArcaneWorkbenchScreen::new
    );

    public static final DeferredHolder<MenuScreens.ScreenConstructor<?, ?>, MenuScreens.ScreenConstructor<BookshelfMenu, BookshelfScreen>> BOOKSHELF_SCREEN = MENU_SCREENS.registerScreen(
            WizardryMenus.BOOKSHELF,
            BookshelfScreen::new
    );

    public static void register(IEventBus eventBus) {
        MENU_SCREENS.register(eventBus);
    }
}
