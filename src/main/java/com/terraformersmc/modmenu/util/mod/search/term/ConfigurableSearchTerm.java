package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;

import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

public class ConfigurableSearchTerm extends SearchTerm {
    private static final TextColor COLOR = TextColor.fromRgb(0x65bbd8);

    private final ModsScreen screen;

    public ConfigurableSearchTerm(TermData data, ModsScreen screen) {
        super(data);
        this.screen = screen;
    }

    @Override
    public boolean matches(Mod mod) {
        return screen.getModHasConfigScreen(mod.getId());
    }

    @Override
    public @Nullable TextColor getColor() {
        return COLOR;
    }
}
