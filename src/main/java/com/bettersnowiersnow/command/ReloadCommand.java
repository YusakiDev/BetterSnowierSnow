package com.bettersnowiersnow.command;

import com.bettersnowiersnow.BetterSnowierSnow;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Main command handler for BetterSnowierSnow
 *
 * @author JimiIT92
 */
public class ReloadCommand implements CommandExecutor, TabCompleter {

    private static final String PREFIX = ChatColor.DARK_AQUA + "[" + ChatColor.AQUA + "BetterSnowierSnow" + ChatColor.DARK_AQUA + "] " + ChatColor.RESET;
    private static final String PERMISSION = "bettersnowiersnow.admin";

    /**
     * Handle the command execution
     *
     * @param sender {@link CommandSender The issuer of the Command}
     * @param command {@link Command The command to run}
     * @param label {@link String The command label}
     * @param args {@link String The command arguments}
     * @return {@link Boolean True if command was handled}
     */
    @Override
    public boolean onCommand(@Nonnull CommandSender sender, @Nonnull Command command, @Nonnull String label, @Nonnull String[] args) {
        // Check permission
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(PREFIX + ChatColor.RED + "You don't have permission to use this command!");
            return true;
        }

        // Check arguments
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        // Handle subcommands
        String subCommand = args[0].toLowerCase();
        switch (subCommand) {
            case "reload":
                handleReload(sender);
                break;
            default:
                sender.sendMessage(PREFIX + ChatColor.RED + "Unknown subcommand: " + ChatColor.YELLOW + subCommand);
                sendHelp(sender);
                break;
        }
        return true;
    }

    /**
     * Handle the reload subcommand
     *
     * @param sender Command sender
     */
    private void handleReload(@Nonnull CommandSender sender) {
        try {
            BetterSnowierSnow.getInstance().reloadConfig();
            sender.sendMessage(PREFIX + ChatColor.GREEN + "Configuration reloaded successfully!");
        } catch (Exception e) {
            sender.sendMessage(PREFIX + ChatColor.RED + "Error reloading configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send help message to the sender
     *
     * @param sender Command sender
     */
    private void sendHelp(@Nonnull CommandSender sender) {
        sender.sendMessage(PREFIX + ChatColor.YELLOW + "Available commands:");
        sender.sendMessage(ChatColor.AQUA + "  /bettersnow reload " + ChatColor.GRAY + "- Reload the configuration");
        sender.sendMessage(ChatColor.GRAY + "  Aliases: /bss");
    }

    /**
     * Handle tab completion
     *
     * @param sender Command sender
     * @param command Command
     * @param alias Command alias used
     * @param args Arguments
     * @return List of tab completions
     */
    @Override
    @Nullable
    public List<String> onTabComplete(@Nonnull CommandSender sender, @Nonnull Command command, @Nonnull String alias, @Nonnull String[] args) {
        // Only show tab completions if player has permission
        if (!sender.hasPermission(PERMISSION)) {
            return Collections.emptyList();
        }

        // First argument - show subcommands
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            String input = args[0].toLowerCase();
            
            if ("reload".startsWith(input)) {
                completions.add("reload");
            }
            
            return completions;
        }

        // No further tab completions
        return Collections.emptyList();
    }
}
