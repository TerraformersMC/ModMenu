package com.terraformersmc.modmenu.util.mod.search.type;

import com.terraformersmc.modmenu.gui.ModsScreen;

import java.util.function.Consumer;

public interface AutocompleteProvider {
    void provide(ModsScreen screen, Consumer<String> consumer);
}
