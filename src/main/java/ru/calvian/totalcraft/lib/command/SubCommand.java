package ru.calvian.totalcraft.lib.command;

import org.bukkit.command.CommandSender;


public interface SubCommand {
    void execute(CommandSender sender, String[] args) throws Exception;

    String getName();
}