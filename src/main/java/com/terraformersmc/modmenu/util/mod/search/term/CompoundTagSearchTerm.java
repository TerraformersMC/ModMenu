package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.color.SearchColor;
import com.terraformersmc.modmenu.util.mod.search.color.TextSearchColor;
import com.terraformersmc.modmenu.util.mod.search.type.CompoundTagSearchType;

public record CompoundTagSearchTerm(
        String tag,
        String rhs,
        CompoundTagSearchType searchType
) implements TagSearchTerm {
    @Override
    public boolean matches(ModsScreen screen, Mod mod) {
        return searchType.matches().matches(screen, mod, rhs());
    }

    @Override
    public SearchColor getSearchColor() {
        return new TextSearchColor(searchType().color());
    }
}
