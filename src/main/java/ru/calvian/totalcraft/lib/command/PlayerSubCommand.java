package ru.calvian.totalcraft.lib.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Базовый класс для подкоманд, требующих игрока.
 * Упрощает создание команд, автоматически управляя игроком и проверками.
 */
public abstract class PlayerSubCommand implements SubCommand, PlayerRequired {

    protected Player player;

    @Override
    public void setPlayer(Player player) {
        this.player = player;
    }

    @Override
    public final void execute(CommandSender sender, String[] args) throws Exception {
        if (player == null) {
            sender.sendMessage(Messages.ONLY_PLAYERS);
            return;
        }

        // Проверка минимального количества аргументов
        if (args.length < getMinArgs()) {
            sendUsage();
            return;
        }

        // Проверка прав (если переопределено)
        if (!hasPermission()) {
            sender.sendMessage(Messages.CITY_NO_PERMS);
            return;
        }

        // Выполнение команды
        executePlayer(player, args);
    }

    /**
     * Выполняет логику команды для игрока.
     *
     * @param player Игрок, выполнивший команду
     * @param args   Аргументы команды (включая имя подкоманды в args[0])
     */
    protected abstract void executePlayer(Player player, String[] args) throws Exception;

    /**
     * Возвращает минимальное количество аргументов для команды.
     * По умолчанию 1 (только имя подкоманды).
     * Переопределите для изменения.
     */
    protected int getMinArgs() {
        return 1;
    }

    /**
     * Проверяет наличие прав у игрока для выполнения команды.
     * По умолчанию всегда true. Переопределите для проверки прав.
     */
    protected boolean hasPermission() {
        return true;
    }

    /**
     * Отправляет сообщение об использовании команды.
     * Переопределите для кастомного сообщения.
     */
    protected void sendUsage() {
        player.sendMessage("§cИспользование: /" + getUsage());
    }

    /**
     * Возвращает строку использования команды (без префикса /).
     * Например: "city create <название>"
     */
    protected abstract String getUsage();

    /**
     * Утилитарный метод для отправки сообщения игроку.
     */
    protected void sendMessage(String message) {
        player.sendMessage(message);
    }

    /**
     * Утилитарный метод для отправки сообщения об ошибке.
     */
    protected void sendError(String message) {
        player.sendMessage("§c" + message);
    }

    /**
     * Утилитарный метод для отправки успешного сообщения.
     */
    protected void sendSuccess(String message) {
        player.sendMessage("§a" + message);
    }

    /**
     * Утилитарный метод для отправки информационного сообщения.
     */
    protected void sendInfo(String message) {
        player.sendMessage("§e" + message);
    }
}