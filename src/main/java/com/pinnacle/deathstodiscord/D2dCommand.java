package com.pinnacle.deathstodiscord;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

final class D2dCommand implements BasicCommand {

    private static final String ADMIN_PERMISSION = "d2d.admin";

    private final ReloadHandler reloadHandler;

    D2dCommand(ReloadHandler reloadHandler) {
        this.reloadHandler = reloadHandler;
    }

    @Override
    public String permission() {
        return ADMIN_PERMISSION;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        // Also check at execution time in case permissions change after command parsing.
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage(Component.text("You don't have permission to do that.", NamedTextColor.RED));
            return;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadHandler.reload(sender);
            return;
        }

        sender.sendMessage(Component.text("Usage: /d2d reload", NamedTextColor.YELLOW));
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (!source.getSender().hasPermission(ADMIN_PERMISSION) || args.length > 1) {
            return List.of();
        }

        String prefix = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        return "reload".startsWith(prefix) ? List.of("reload") : List.of();
    }

    @FunctionalInterface
    interface ReloadHandler {
        void reload(CommandSender sender);
    }
}
