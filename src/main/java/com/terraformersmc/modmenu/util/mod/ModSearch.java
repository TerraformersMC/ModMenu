package com.terraformersmc.modmenu.util.mod;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import net.minecraft.client.resources.language.I18n;
import org.jetbrains.annotations.Nullable;

public class ModSearch {
    public static boolean validSearchQuery(@Nullable String query) {
        return query != null && !query.isEmpty();
    }

    public static List<Mod> search(ModsScreen screen, @Nullable String query, List<Mod> candidates) {
        if (!validSearchQuery(query)) {
            return candidates;
        } else {
            return candidates.stream()
                    .map(modContainer -> Map.entry(modContainer,
                            passesFilters(screen, modContainer, query.toLowerCase(Locale.ROOT))
                    ))
                    .filter(pair -> pair.getValue() > 0)
                    .sorted(Comparator.<Map.Entry<Mod, Integer>>comparingInt(Map.Entry::getValue).reversed())
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        }
    }

    private static int passesFilters(ModsScreen screen, Mod mod, String query) {
        String modId = mod.getId();
        String modName = mod.getName();
        String modTranslatedName = mod.getTranslatedName();
        String modDescription = mod.getDescription();
        String modSummary = mod.getSummary();

        String library = I18n.get("modmenu.searchTerms.library");
        String patchwork = I18n.get("modmenu.searchTerms.patchwork");
        String modpack = I18n.get("modmenu.searchTerms.modpack");
        String deprecated = I18n.get("modmenu.searchTerms.deprecated");
        String clientside = I18n.get("modmenu.searchTerms.clientside");
        String configurable = I18n.get("modmenu.searchTerms.configurable");
        String hasUpdate = I18n.get("modmenu.searchTerms.hasUpdate");

        // Libraries are currently hidden, ignore them entirely
        if (mod.isHidden() || ModMenuConfig.SHOW_LIBRARIES.getValue().hideMod(mod, ModMenu.hasConfigScreen(mod.getId()))) {
            return 0;
        }

        // Some basic search, could do with something more advanced but this will do for now
        if (modName.toLowerCase(Locale.ROOT).contains(query) // Search default mod name
                || modTranslatedName.toLowerCase(Locale.ROOT).contains(query) // Search localized mod name
                || modId.toLowerCase(Locale.ROOT).contains(query) // Search mod ID
        ) {
            return query.length() >= 3 ? 2 : 1;
        }

        if (modDescription.toLowerCase(Locale.ROOT).contains(query) // Search default mod description
                || modSummary.toLowerCase(Locale.ROOT).contains(query) // Search mod summary
                || authorMatches(mod, query) // Search via author
                || library.contains(query) && mod.getBadges().contains(Mod.Badge.LIBRARY) // Search for lib mods
                || patchwork.contains(query) && mod.getBadges()
                .contains(Mod.Badge.PATCHWORK_FORGE) // Search for patchwork mods
                || modpack.contains(query) && mod.getBadges().contains(Mod.Badge.MODPACK) // Search for modpack mods
                || deprecated.contains(query) && mod.getBadges()
                .contains(Mod.Badge.DEPRECATED) // Search for deprecated mods
                || clientside.contains(query) && mod.getBadges().contains(Mod.Badge.CLIENT) // Search for clientside mods
                || configurable.contains(query) && screen.getModHasConfigScreen(modId) // Search for mods that can be configured
                || hasUpdate.contains(query) && mod.hasUpdate() // Search for mods that have updates
        ) {
            return 1;
        }

        // Allow parent to pass filter if a child passes
        if (ModMenu.PARENT_MAP.keySet().contains(mod)) {
            for (Mod child : ModMenu.PARENT_MAP.get(mod)) {
                int result = passesFilters(screen, child, query);
                if (result > 0) {
                    return result;
                }
            }
        }

        return 0;
    }

    private static boolean authorMatches(Mod mod, String query) {
        return mod.getAuthors()
                .stream()
                .map(s -> s.toLowerCase(Locale.ROOT))
                .anyMatch(s -> s.contains(query.toLowerCase(Locale.ROOT)));
    }
}
