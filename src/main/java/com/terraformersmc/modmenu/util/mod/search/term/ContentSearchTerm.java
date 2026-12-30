package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.color.InheritSearchColor;
import com.terraformersmc.modmenu.util.mod.search.color.NoSearchColor;
import com.terraformersmc.modmenu.util.mod.search.color.SearchColor;

import java.util.Locale;

public record ContentSearchTerm(String content, boolean isColored) implements SearchTerm {
    @Override
    public boolean matches(ModsScreen screen, Mod mod) {
        String content = this.content.toLowerCase(Locale.ROOT);
        String modName = mod.getName().toLowerCase(Locale.ROOT);
        String modTranslatedName = mod.getTranslatedName().toLowerCase(Locale.ROOT);
        String modId = mod.getId().toLowerCase(Locale.ROOT);
        String modDescription = mod.getDescription().toLowerCase(Locale.ROOT);
        String modTranslatedDescription = mod.getTranslatedDescription().toLowerCase(Locale.ROOT);
        String modSummary = mod.getSummary().toLowerCase(Locale.ROOT);

        return modName.contains(content) // Search mod name
                || modTranslatedName.contains(content) // Search mod translated name
                || modId.contains(content) // Search mod ID
                || modDescription.contains(content) // Search mod description
                || modTranslatedDescription.contains(content) // Search mod translated description
                || modSummary.contains(content) // Search mod summary
                || authorMatches(mod, content); // Search via author
    }

    private static boolean authorMatches(Mod mod, String query) {
        return mod.getAuthors().stream()
                .map(s -> s.toLowerCase(Locale.ROOT))
                .anyMatch(s -> s.contains(query));
    }

    @Override
    public SearchColor getSearchColor() {
        return isColored() ? new InheritSearchColor() : new NoSearchColor();
    }
}
