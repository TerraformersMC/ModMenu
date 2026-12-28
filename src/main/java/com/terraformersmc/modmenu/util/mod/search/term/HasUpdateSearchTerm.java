package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.util.mod.Mod;

import net.minecraft.network.chat.TextColor;

public class HasUpdateSearchTerm extends SearchTerm {
    private static final TextColor COLOR = TextColor.fromRgb(0xaad865);

    public HasUpdateSearchTerm(TermData data) {
        super(data);
    }

    @Override
    public boolean matches(Mod mod) {
        return mod.hasUpdate();
    }

    @Override
    public TextColor getColor() {
        return COLOR;
    }
}
