package com.terraformersmc.modmenu.util.mod.search;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.RootCommandNode;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;

import java.util.ArrayList;
import java.util.List;

public class SearchCommand {

    private static boolean searchMatches(ModsScreen screen, Mod mod, List<SearchArgumentType.Search> searches) {
        for (SearchArgumentType.Search search : searches) {
            if (!search.matches(screen, mod)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matches(ModsScreen screen, Mod mod, List<SearchArgumentType.Search> searches) {
        if (
            mod.isHidden() ||
            ModMenuConfig.SHOW_LIBRARIES.getValue().hideMod(mod, ModMenu.hasConfigScreen(mod.getId()))
        ) {
            return false;
        }
        if (searchMatches(screen, mod, searches)) {
            return true;
        }

        // Allow parent to pass filter if a child passes
        if (ModMenu.PARENT_MAP.keySet().contains(mod)) {
            for (Mod child : ModMenu.PARENT_MAP.get(mod)) {
                if (
                    child.isHidden() ||
                    ModMenuConfig.SHOW_LIBRARIES.getValue().hideMod(child, ModMenu.hasConfigScreen(child.getId()))
                ) {
                    continue;
                }
                if (searchMatches(screen, child, searches)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static CommandDispatcher<ModsScreen> createCommandDispatcher() {
        CommandDispatcher<ModsScreen> dispatcher = new CommandDispatcher<>(new RootCommandNode<>() {
            @Override
            public Command<ModsScreen> getCommand() {
                return _ -> {
                    throw new AssertionError(); // done to give autocomplete a hint, this is never called
                };
            }
        });

        RequiredArgumentBuilder<ModsScreen, SearchArgumentType.Search> q = null;
        for (int i = 100; i >= 0; i--) {
            int finalI = i;
            RequiredArgumentBuilder<ModsScreen, SearchArgumentType.Search> argument1 = RequiredArgumentBuilder.<ModsScreen, SearchArgumentType.Search>
                    argument("arg" + i, SearchArgumentType.search())
                    .suggests(SearchArgumentType.listSuggestions(i))
                    .executes(a -> {
                        ModSearch search = a.getSource().getSearch();
                        List<SearchArgumentType.Search> searches = new ArrayList<>();
                for (int j = 0; j <= finalI; j++) {
                    searches.add(SearchArgumentType.getSearch(a, "arg" + j));
                    System.out.println(SearchArgumentType.getSearch(a, "arg" + j));
                }
                search.setMatches(mod -> matches(a.getSource(), mod, searches));
                return 0;
            });
            if (q != null) argument1.then(q);
            q = argument1;
        }
        dispatcher.getRoot().addChild(q.build());
        return dispatcher;
    }
}
