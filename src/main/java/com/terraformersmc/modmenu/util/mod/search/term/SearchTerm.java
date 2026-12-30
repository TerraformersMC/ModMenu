package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.color.SearchColor;

public interface SearchTerm {
    boolean matches(ModsScreen screen, Mod mod);

    SearchColor getSearchColor();
}
