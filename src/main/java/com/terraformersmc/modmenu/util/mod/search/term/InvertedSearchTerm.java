package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.color.SearchColor;

public record InvertedSearchTerm(SearchTerm searchTerm) implements SearchTerm {

    @Override
    public boolean matches(ModsScreen screen, Mod mod) {
        return !searchTerm().matches(screen, mod);
    }

    @Override
    public SearchColor getSearchColor() {
        return searchTerm().getSearchColor();
    }
}
