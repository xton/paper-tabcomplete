package dev.rcon.tabcomplete;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.List;

public class TabCompletePlugin extends JavaPlugin {

    private SimpleCommandMap commandMap;

    @Override
    public void onEnable() {
        try {
            Method m = Bukkit.getServer().getClass().getDeclaredMethod("getCommandMap");
            commandMap = (SimpleCommandMap) m.invoke(Bukkit.getServer());
        } catch (Exception e) {
            getLogger().severe("Failed to get command map: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("tabcomplete").setExecutor(this::onTabComplete);
    }

    private boolean onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            return false;
        }

        // Reconstruct the partial command with its original spacing.
        // Bukkit preserves trailing empty strings when splitting args (split with -1 limit),
        // so "mv tp " arrives as ["mv", "tp", ""] and rejoins correctly as "mv tp ".
        String partial = "/" + String.join(" ", args);

        List<String> completions = commandMap.tabComplete(Bukkit.getConsoleSender(), partial);
        if (completions != null && !completions.isEmpty()) {
            sender.sendMessage(String.join("\n", completions));
        }
        return true;
    }
}
