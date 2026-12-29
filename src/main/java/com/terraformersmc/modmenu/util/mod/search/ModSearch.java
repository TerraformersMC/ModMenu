package com.terraformersmc.modmenu.util.mod.search;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.mojang.brigadier.context.CommandContext;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.gui.widget.ModListWidget;
import com.terraformersmc.modmenu.util.mod.Mod;

import com.terraformersmc.modmenu.util.mod.search.brigadier.SearchArgumentType;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;

public class ModSearch {
    private final ModsScreen screen;
    private final ModListWidget modList;
    private Predicate<Mod> matches = _ -> true;

    private SearchQuery query;

    public ModSearch(ModsScreen screen, ModListWidget modList, EditBox searchBox) {
        this.screen = screen;
        this.modList = modList;

        this.query = SearchQuery.parse(List.of(), this.screen);

        searchBox.setResponder(this::updateSearch);
//        searchBox.addFormatter(this::formatText);
    }

    private void updateSearch(String s) {
        this.modList.refreshEntries(false);
    }

    //
    public void updateSearch(CommandContext<ModsScreen> context, int argumentCount) {
        List<SearchArgumentType.Search> list = new ArrayList<>();
        for (int i = 0; i < argumentCount; i++) {
            list.add(SearchArgumentType.getSearch(context, "arg" + i));
        }
        this.query = SearchQuery.parse(list, this.screen);
        this.modList.refreshEntries(false);
    }
//
//    private FormattedCharSequence formatText(String original, int firstCharacterIndex) {
////        return this.query.formatText(firstCharacterIndex, original.length());
//        return null;
//    }
//

public void setMatches(Predicate<Mod> predicate) {
    this.matches = predicate;
}
    private boolean matches(Mod mod) {
        return matches.test(mod);
//        if (this.query.matches(mod)) {
//            return true;
//        }
//
//        // Allow parent to pass filter if a child passes
//        if (ModMenu.PARENT_MAP.keySet().contains(mod)) {
//            for (Mod child : ModMenu.PARENT_MAP.get(mod)) {
//                if (this.query.matches(child)) {
//                    return true;
//                }
//            }
//        }
//
//        return false;
    }

    public List<Mod> getResults(Collection<Mod> mods) {
        return mods.stream().filter(this::matches).collect(Collectors.toList());
    }
}
