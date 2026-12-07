package top.begonia.wizardry.api.client.config.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.config.NeoForgeClientConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashSet;
import java.util.Set;

public class TranslationChecker {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Set<String> untranslatable = new HashSet<>();
    private final Set<String> untranslatableWithFallback = new HashSet<>();

    public String check(final String translationKey) {
        if (!Language.getInstance().has(translationKey)) {
            untranslatable.add(translationKey);
        }
        return translationKey;
    }

    public String check(final String translationKey, final String fallback) {
        if (!Language.getInstance().has(translationKey)) {
            untranslatableWithFallback.add(translationKey);
            return check(fallback);
        }
        return translationKey;
    }

    public boolean existsWithFallback(final String translationKey) {
        if (!Language.getInstance().has(translationKey)) {
            untranslatableWithFallback.add(translationKey);
            return false;
        }
        return true;
    }

    /**
     * If the given translation key exists, returns it formatted with the given style(s) and as prefixed with the given component.
     * Otherwise returns an empty Component.
     */
    public Component optional(final Component prefix, final String translationKey, final ChatFormatting... style) {
        if (Language.getInstance().has(translationKey)) {
            return Component.empty().append(prefix).append(Component.translatable(translationKey).withStyle(style));
        }
        return Component.empty();
    }

    public void finish() {
        if (NeoForgeClientConfig.INSTANCE.logUntranslatedConfigurationWarnings.get() && !FMLEnvironment.isProduction() && (!untranslatable.isEmpty() || !untranslatableWithFallback.isEmpty())) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("""
                    \n	Dev warning - Untranslated configuration keys encountered. Please translate your configuration keys so users can properly configure your mod.
                    """);
            if (!untranslatable.isEmpty()) {
                stringBuilder.append("\nUntranslated keys:");
                for (String key : untranslatable) {
                    stringBuilder.append("\n  \"").append(key).append("\": \"\",");
                }
            }
            if (!untranslatableWithFallback.isEmpty()) {
                stringBuilder.append("\nThe following keys have fallbacks. Please check if those are suitable, and translate them if they're not.");
                for (String key : untranslatableWithFallback) {
                    stringBuilder.append("\n  \"").append(key).append("\": \"\",");
                }
            }

            LOGGER.warn(stringBuilder);
        }
        untranslatable.clear();
    }
}
