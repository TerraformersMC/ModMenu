package com.terraformersmc.modmenu.util.mod.search.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.terraformersmc.modmenu.mixin.AccessorCommandSuggestions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;

import java.util.Collection;

public class SearchCommandSuggestions extends CommandSuggestions {
    public SearchCommandSuggestions(Minecraft minecraft, Screen screen, EditBox input, Font font, boolean commandsOnly, boolean onlyShowIfCursorPastError, int lineStartOffset, int suggestionLineLimit, boolean anchorToBottom, int fillColor) {
        super(minecraft, screen, input, font, commandsOnly, onlyShowIfCursorPastError, lineStartOffset, suggestionLineLimit, anchorToBottom, fillColor);
    }

    @Override
    public void updateCommandInfo() {
        AccessorCommandSuggestions extension = (AccessorCommandSuggestions) this;
        String command = extension.getInput().getValue();
        if (extension.getCurrentParse() != null && !extension.getCurrentParse().getReader().getString().equals(command)) {
            extension.setCurrentParse(null);
            extension.setCurrentParseIsCommand(false);
            extension.setCurrentParseIsCommand(false);
        }

        if (!extension.isKeepSuggestions()) {
            extension.getInput().setSuggestion(null);
            extension.setSuggestions(null);
        }

        extension.getCommandUsage().clear();
        StringReader reader = new StringReader(command);
        boolean startsWithSlash = reader.canRead() && reader.peek() == '/';
        if (startsWithSlash) {
            reader.skip();
        }

        boolean isCommand = extension.isCommandsOnly() || startsWithSlash;
        int cursorPosition = extension.getInput().getCursorPosition();
        if (isCommand) {
            CommandDispatcher<ClientSuggestionProvider> commands = extension.getMinecraft().player.connection.getCommands();
            if (extension.getCurrentParse() == null) {
                extension.setCurrentParse(commands.parse(reader, extension.getMinecraft().player.connection.getSuggestionsProvider()));
                extension.setCurrentParseIsCommand(true);
                extension.setCurrentParseIsMessage(AccessorCommandSuggestions.callHasMessageArguments(extension.getCurrentParse()));
            }

            int parseStart = extension.isOnlyShowIfCursorPastError() ? reader.getCursor() : 1;
            if (cursorPosition >= parseStart && (extension.getSuggestions() == null || !extension.isKeepSuggestions())) {
                extension.setPendingSuggestions(commands.getCompletionSuggestions(extension.getCurrentParse(), cursorPosition));
                extension.getPendingSuggestions().thenAccept((suggestionResult) -> {
                    if (extension.getPendingSuggestions().isDone()) {
                        extension.callUpdateUsageInfo(extension.getCurrentParse(), suggestionResult);
                    }
                });
            }
        } else if (!command.isBlank()) {
            extension.setCurrentParseIsMessage(true);
            String partialCommand = command.substring(0, cursorPosition);
            int lastWord = AccessorCommandSuggestions.callGetLastWordIndex(partialCommand);
            Collection<String> nonCommandSuggestions = extension.getMinecraft().player.connection.getSuggestionsProvider().getCustomTabSuggestions();
            extension.setPendingSuggestions(SharedSuggestionProvider.suggest(nonCommandSuggestions, new SuggestionsBuilder(partialCommand, lastWord)));
            if (extension.isCurrentParseIsMessage() && !extension.isMessagesAllowed()) {
                extension.getCommandUsage().add(AccessorCommandSuggestions.getMESSAGES_NOT_ALLOWED_TEXT().getVisualOrderText());
            }

            extension.callRecomputeUsageBoxWidth();
            extension.setCommandUsagePosition(0);
        } else {
            extension.setPendingSuggestions(null);
        }
    }
}
