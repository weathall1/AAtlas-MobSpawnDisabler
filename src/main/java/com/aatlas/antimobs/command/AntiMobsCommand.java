package com.aatlas.antimobs.command;

import com.aatlas.antimobs.AntiMobs;
import com.aatlas.antimobs.managers.LanguageManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AntiMobsCommand implements CommandExecutor, TabCompleter {
    private final AntiMobs plugin;
    private final LanguageManager languageManager;

    public AntiMobsCommand(AntiMobs plugin, LanguageManager languageManager, List<String> aliases) {
        this.plugin = plugin;
        this.languageManager = languageManager;
        registerDynamicCommands(aliases);
    }

    private void registerDynamicCommands(List<String> aliases) {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());

            for (String alias : aliases) {
                Command cmd = new Command(alias) {
                    @Override
                    public boolean execute(CommandSender sender, String label, String[] args) {
                        return AntiMobsCommand.this.onCommand(sender, this, label, args);
                    }

                    @Override
                    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
                        return AntiMobsCommand.this.onTabComplete(sender, this, alias, args);
                    }
                };
                commandMap.register("antimobs", cmd);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to register dynamic commands: " + e.getMessage());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                plugin.reload();
                sender.sendMessage(languageManager.getString("command.reload_success"));
                return true;
            }
            sender.sendMessage(languageManager.getString("command.player_only"));
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            if (plugin.isDisabledWorld(player.getWorld().getName())) {
                player.sendMessage(languageManager.getString("command.disabled_world"));
                return true;
            }
            if (!player.hasPermission("antimobs.use")) {
                sender.sendMessage(languageManager.getString("command.no_permission"));
                return true;
            }
            plugin.toggleAntiMobs(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "menu":
                if (plugin.isDisabledWorld(player.getWorld().getName())) {
                    player.sendMessage(languageManager.getString("command.disabled_world"));
                    return true;
                }
                if (!player.hasPermission("antimobs.use")) {
                    player.sendMessage(languageManager.getString("command.no_permission"));
                    return true;
                }
                plugin.getGuiManager().openPlayerMenu(player);
                break;
            case "admin":
                if (!player.hasPermission("antimobs.admin")) {
                    player.sendMessage(languageManager.getString("command.no_permission"));
                    return true;
                }
                plugin.getGuiManager().openAdminMenu(player);
                break;
            case "reload":
                if (!player.hasPermission("antimobs.reload")) {
                    player.sendMessage(languageManager.getString("command.no_permission"));
                    return true;
                }
                plugin.reload();
                player.sendMessage(languageManager.getString("command.reload_success"));
                break;
            default:
                player.sendMessage(languageManager.getString("command.usage"));
                break;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            List<String> commands = new ArrayList<>();
            if (sender.hasPermission("antimobs.use")) commands.add("menu");
            if (sender.hasPermission("antimobs.admin")) commands.add("admin");
            if (sender.hasPermission("antimobs.reload")) commands.add("reload");
            StringUtil.copyPartialMatches(args[0], commands, completions);
            Collections.sort(completions);
            return completions;
        }
        return Collections.emptyList();
    }
}
