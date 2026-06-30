package com.hungergame.commands;

import com.hungergame.HungerGame;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandHandler implements CommandExecutor {

    private final HungerGame plugin;

    public CommandHandler(HungerGame plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return false;
        }

        Player p = (Player) sender;

        if (args.length == 0) {
            return false;
        }

        if (args[0].equalsIgnoreCase("arena")) {
            if (args.length < 2) {
                p.sendMessage(ChatColor.RED + "Usage: /hg arena <create|edit|delete> <name>  OR  /hg arena <name> ready");
                return true;
            }

            if (args[1].equalsIgnoreCase("create")) {
                if (args.length < 3) {
                    p.sendMessage(ChatColor.RED + "Usage: /hg arena create <name>");
                    return true;
                }
                if (!p.hasPermission("hungergame.admin")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission.");
                    return true;
                }
                ArenaCreateCommand.execute(p, new String[]{args[2]}, plugin);
                return true;
            } else if (args[1].equalsIgnoreCase("edit")) {
                if (args.length < 3) {
                    p.sendMessage(ChatColor.RED + "Usage: /hg arena edit <name>");
                    return true;
                }
                if (!p.hasPermission("hungergame.admin")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission.");
                    return true;
                }
                ArenaEditCommand.execute(p, new String[]{args[2]}, plugin);
                return true;
            } else if (args[1].equalsIgnoreCase("delete")) {
                if (args.length < 3) {
                    p.sendMessage(ChatColor.RED + "Usage: /hg arena delete <name>");
                    return true;
                }
                if (!p.hasPermission("hungergame.admin")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission.");
                    return true;
                }
                ArenaDeleteCommand.execute(p, new String[]{args[2]}, plugin);
                return true;
            } else {
                String arenaName = args[1];
                if (args.length >= 3 && args[2].equalsIgnoreCase("ready")) {
                    if (!p.hasPermission("hungergame.admin")) {
                        p.sendMessage(ChatColor.RED + "You don't have permission.");
                        return true;
                    }
                    ArenaReadyCommand.execute(p, new String[]{arenaName}, plugin);
                    return true;
                }
            }
        } else if (args[0].equalsIgnoreCase("startitem")) {
            if (args.length < 2) {
                return false;
            }
            if (!p.hasPermission("hungergame.admin")) {
                p.sendMessage(ChatColor.RED + "You don't have permission.");
                return true;
            }
            StartItemCommand.execute(p, new String[]{args[1]}, plugin);
            return true;
        } else if (args[0].equalsIgnoreCase("create")) {
            if (args.length < 2) {
                return false;
            }
            if (args[1].equalsIgnoreCase("party")) {
                if (args.length < 3) {
                    return false;
                }
                CreatePartyCommand.execute(p, new String[]{args[2]}, plugin);
                return true;
            }
        } else if (args[0].equalsIgnoreCase("join")) {
            if (args.length < 2) {
                return false;
            }
            JoinCommand.execute(p, new String[]{args[1]}, plugin);
            return true;
        } else if (args[0].equalsIgnoreCase("start")) {
            StartCommand.execute(p, new String[]{}, plugin);
            return true;
        } else if (args[0].equalsIgnoreCase("leave")) {
            LeaveCommand.execute(p, new String[]{}, plugin);
            return true;
        } else if (args[0].equalsIgnoreCase("list")) {
            ArenaListCommand.execute(p, new String[]{}, plugin);
            return true;
        }

        p.sendMessage("Unknown command");
        return false;
    }
}
