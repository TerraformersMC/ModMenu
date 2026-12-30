package com.terraformersmc.modmenu.util.mod.search;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.type.SearchTypes;

public class ModSearch {
    private Predicate<Mod> matches = _ -> true;
    public final SearchTypes searchTypes = SearchArgumentType.collectAllTags();

    public ModSearch() {}


    public void setMatches(Predicate<Mod> predicate) {
        this.matches = predicate;
    }
    private boolean matches(Mod mod) {
        return matches.test(mod);
    }

    public List<Mod> getResults(Collection<Mod> mods) {
        return mods.stream().filter(this::matches).collect(Collectors.toList());
    }
}
