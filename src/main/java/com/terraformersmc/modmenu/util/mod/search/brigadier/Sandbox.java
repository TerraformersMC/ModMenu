package com.terraformersmc.modmenu.util.mod.search.brigadier;

import com.google.common.collect.Iterables;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.ModSearch;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.HelpCommand;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static com.mojang.brigadier.builder.LiteralArgumentBuilder.literal;
import static com.mojang.brigadier.builder.RequiredArgumentBuilder.argument;

public class Sandbox {
//    void main() throws NoSuchFieldException, IllegalAccessException, IOException {
////        CommandDispatcher<Object> dispatcher = new CommandDispatcher<>();
////        //var search = literal("search");
////        //search.then(argument("string", StringArgumentType.string()));
////        //dispatcher.getRoot().
////       // dispatcher.getRoot().addChild(argument("string", StringArgumentType.string()).build());
////        make(dispatcher);
////        //dispatcher.register(search);
////        help(dispatcher, new Object());
//        run();
//    }

private boolean searchMatches(ModsScreen screen, Mod mod, List<SearchArgumentType.Search> searches) {
    for (SearchArgumentType.Search search : searches) {
        if (!search.matches(screen, mod)) {
            return false;
        }
    }
    return true;
}
    private boolean matches(ModsScreen screen, Mod mod, List<SearchArgumentType.Search> searches) {
        if (this.searchMatches(screen, mod, searches)) {
            return true;
        }
        // return true;

        // Allow parent to pass filter if a child passes
        if (ModMenu.PARENT_MAP.keySet().contains(mod)) {
            for (Mod child : ModMenu.PARENT_MAP.get(mod)) {
                if (this.searchMatches(screen, child, searches)) {
                    return true;
                }
            }
        }

        return false;
    }

    private CommandDispatcher<ModsScreen> make() throws IOException /*throws NoSuchFieldException, IllegalAccessException*/ {
        CommandDispatcher<ModsScreen> dispatcher = new CommandDispatcher<>(new RootCommandNode<>() {
            @Override
            public Command<ModsScreen> getCommand() {
                return s -> {
//                    ModSearch search = s.getSource().getSearch();
//                    search.setMatches(_ -> true);
                    return 0; // done just so erugh eirh reirie
                };
            }
        });
//        Field command = CommandNode.class.getDeclaredField("command");
//        command.setAccessible(true);
//        command.set(dispatcher.getRoot(), (Command<T>) a -> 0);
//        dispatcher.getRoot().command = a -> 0;
        // argument("string", StringArgumentType.string())
        //RequiredArgumentBuilder<T, String> argument = RequiredArgumentBuilder.argument("string", StringArgumentType.string());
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
//                System.out.println();
                return 0;
            });
//            System.out.println("applying " + argument1 + " to " + Objects.toIdentityString(q));
            if (q != null) argument1.then(q);
//            System.out.println(q.getArguments());
            q = argument1;
        }
//        System.out.println(argument.getArguments());
//        for (CommandNode<T> argumentArgument : argument.getArguments()) {
//            System.out.println(argumentArgument.getChildren());
//        }
        dispatcher.getRoot().addChild(q.build());
        return dispatcher;
    }

    <T> void help(CommandDispatcher<T> dispatcher, T src) {
        ParseResults<T> aBC = dispatcher.parse("' mod menu '", src);
//        Map<CommandNode<T>, String> usage = dispatcher.getSmartUsage(dispatcher.getRoot(), src);

        Map<CommandNode<T>, String> usage = dispatcher.getSmartUsage(Iterables.getLast(aBC.getContext().getNodes()).getNode(), src);

        for(String line : usage.values()) {
            System.out.println("/" + line);
        }
    }

//    public static CommandDispatcher<Object> DISPATCHER = makey();
    public static CommandDispatcher<ModsScreen> createCommandDispatcher(ModsScreen screen) {

        Object source = new Object();

        try {
            return new Sandbox().make();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // UNDER HERE IS THE SLOP THAT I'M USING TO TEST THIS WITHOUT STARTING MC

//    private void run() throws IOException {
//        CommandDispatcher<Object> dispatcher = new CommandDispatcher<>();
//        Object source = new Object();
//
//        make(dispatcher);
//
//        Scanner scanner = new Scanner(System.in);
//
//        System.out.println("Brigadier Sandbox");
//        System.out.println("Type a command to execute it.");
//        System.out.println(":complete <input> - Show autocomplete");
//        System.out.println(":help              - Show command usage");
//        System.out.println(":quit              - Exit");
//        System.out.println();
//
//        while (true) {
//            System.out.print("> ");
//
//            if (!scanner.hasNextLine()) {
//                break;
//            }
//
//            String input = scanner.nextLine();
//
//            if (input.equals(":quit")) {
//                break;
//            }
//
//            if (input.equals(":help")) {
//                help(dispatcher, source);
//                continue;
//            }
//
//            if (input.startsWith(":complete ")) {
//                String command = input.substring(10);
//                complete(dispatcher, source, command);
//                continue;
//            }
//
//            if (input.isBlank()) {
//                continue;
//            }
//
//            if (input.startsWith("/")) {
//                input = input.substring(1);
//            }
//
//            execute(dispatcher, source, input);
//        }
//    }
//
//    private <T> void execute(
//            CommandDispatcher<T> dispatcher,
//            T source,
//            String input
//    ) {
//        try {
//            ParseResults<T> result = dispatcher.parse(input, source);
//
//            System.out.println("Parsed nodes: "
//                    + result.getContext().getNodes().size());
//
//            int value = dispatcher.execute(result);
//
//            System.out.println("Result: " + value);
//
//        } catch (Exception e) {
//            System.out.println("Execution failed: " + e.getMessage());
//        }
//    }
//
//    private <T> void complete(
//            CommandDispatcher<T> dispatcher,
//            T source,
//            String input
//    ) {
//        ParseResults<T> result = dispatcher.parse(input, source);
//
//        Suggestions suggestions =
//                dispatcher.getCompletionSuggestions(result).join();
//
//        System.out.println("Input: " + input);
//        System.out.println("Suggestions: " + suggestions.getList().size());
//
//        for (Suggestion suggestion : suggestions.getList()) {
//            System.out.println("  " + suggestion.getText()
//                    + "  (range: " + suggestion.getRange() + ")");
//        }
//
//        if (suggestions.isEmpty()) {
//            System.out.println("  No suggestions.");
//        }
//    }
}
