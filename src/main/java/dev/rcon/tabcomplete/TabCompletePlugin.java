package dev.rcon.tabcomplete;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.List;

public class TabCompletePlugin extends JavaPlugin {

    private Object nmsServer;
    private Method createSourceStack;
    @SuppressWarnings("rawtypes")
    private CommandDispatcher dispatcher;

    @Override
    @SuppressWarnings("rawtypes")
    public void onEnable() {
        try {
            Object craftServer = Bukkit.getServer();
            nmsServer = craftServer.getClass().getMethod("getServer").invoke(craftServer);
            createSourceStack = nmsServer.getClass().getMethod("createCommandSourceStack");
            Object commands = nmsServer.getClass().getMethod("getCommands").invoke(nmsServer);
            dispatcher = (CommandDispatcher) commands.getClass().getMethod("getDispatcher").invoke(commands);
        } catch (Exception e) {
            getLogger().severe("Failed to get Brigadier dispatcher: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("tabcomplete").setExecutor(this::handleCommand);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private boolean handleCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("Usage: /" + label + " <partial command...>");
            sender.sendMessage("Returns tab completions for a partial command string.");
            sender.sendMessage("Example: /" + label + " give @p");
            return true;
        }

        // Bukkit preserves trailing empty strings (split with -1 limit), so
        // "mv tp " arrives as ["mv", "tp", ""] and rejoins correctly as "mv tp ".
        String partial = String.join(" ", args);

        try {
            Object source = createSourceStack.invoke(nmsServer);
            ParseResults results = dispatcher.parse(partial, source);
            Suggestions suggestions = (Suggestions) dispatcher.getCompletionSuggestions(results).join();
            List<String> completions = suggestions.getList().stream()
                    .map(Suggestion::getText)
                    .toList();

            if (completions.isEmpty()) {
                sender.sendMessage("(no completions)");
            } else {
                sender.sendMessage(String.join("\n", completions));
            }
        } catch (Exception e) {
            sender.sendMessage("Error getting completions: " + e.getMessage());
        }
        return true;
    }
}
