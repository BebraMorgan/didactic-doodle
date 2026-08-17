package ru.calvian.totalcraft.lib.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.calvian.totalcraft.Totalcraft;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public abstract class AbstractCommand implements CommandExecutor {

    protected final Map<String, SubCommand> subCommands = new HashMap<>();
    protected final Totalcraft plugin;

    public AbstractCommand(Totalcraft plugin, String commandName, Stream<SubCommand> subCommandsStream) {
        this.plugin = plugin;

        PluginCommand pluginCommand = plugin.getCommand(commandName);
        if (pluginCommand != null) {
            pluginCommand.setExecutor(this);
        } else {
            plugin.getLogger().warning("Command '" + commandName + "' is not defined in plugin.yml!");
        }

        subCommandsStream.forEach(subCommand ->
                subCommands.put(subCommand.getName().toLowerCase(), subCommand)
        );
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        try {
            execute(sender, args);
        } catch (Exception e) {
            plugin.getLogger().severe("Error executing command: " + e.getMessage());
            e.printStackTrace();
            sender.sendMessage("§cПроизошла ошибка при выполнении команды.");
        }
        return true;
    }

    protected void execute(CommandSender sender, String[] args) throws Exception {
        beforeExecute(sender);

        if (args.length < 1) {
            sendHelp(sender);
            afterExecute(sender);
            return;
        }

        String subCommandName = args[0].toLowerCase();
        SubCommand subCommand = subCommands.get(subCommandName);

        if (subCommand == null) {
            sender.sendMessage("§cНеизвестная подкоманда: " + args[0]);
            sendHelp(sender);
            afterExecute(sender);
            return;
        }

        if (subCommand instanceof PlayerRequired && !(sender instanceof Player)) {
            sender.sendMessage(Messages.ONLY_PLAYERS);
            afterExecute(sender);
            return;
        }

        if (subCommand instanceof PlayerRequired playerRequiredCmd && sender instanceof Player player) {
            playerRequiredCmd.setPlayer(player);
        }

        subCommand.execute(sender, args);

        afterExecute(sender);
    }

    protected void beforeExecute(CommandSender sender) {
    }

    protected void afterExecute(CommandSender sender) {
    }

    protected void sendHelp(CommandSender sender) {
        sender.sendMessage("§eИспользуйте: /" + getMainCommandName() + " <подкоманда>");
        sender.sendMessage("§eДоступные подкоманды: " + String.join(", ", subCommands.keySet()));
    }

    private String getMainCommandName() {
        return "command";
    }
}