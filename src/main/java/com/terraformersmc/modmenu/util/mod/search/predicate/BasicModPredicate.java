package com.terraformersmc.modmenu.util.mod.search.predicate;

import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;

public interface BasicModPredicate {
    boolean matches(ModsScreen screen, Mod mod);
}
