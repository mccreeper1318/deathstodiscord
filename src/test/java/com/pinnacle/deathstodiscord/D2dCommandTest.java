package com.pinnacle.deathstodiscord;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class D2dCommandTest {

    @Test
    void registeredCommandAndLevelDirectoryApisExistOnTheTestRuntime() throws NoSuchMethodException {
        assertEquals(void.class, JavaPlugin.class.getMethod(
                "registerCommand", String.class, String.class, BasicCommand.class).getReturnType());
        assertEquals(Path.class, Server.class.getMethod("getLevelDirectory").getReturnType());
    }

    @Test
    void authorizedSenderCanReloadAndGetsUsageForInvalidArguments() {
        List<CommandSender> reloaded = new ArrayList<>();
        List<Component> messages = new ArrayList<>();
        D2dCommand command = new D2dCommand(reloaded::add);
        CommandSender sender = sender(CommandSender.class, true, messages);
        CommandSourceStack source = source(sender);

        assertEquals("d2d.admin", command.permission());
        assertTrue(command.canUse(sender));
        command.execute(source, new String[] {"ReLoAd"});
        assertEquals(List.of(sender), reloaded);
        assertTrue(messages.isEmpty());

        command.execute(source, new String[0]);
        command.execute(source, new String[] {"reload", "extra"});
        assertEquals(1, reloaded.size());
        assertEquals(List.of(
                Component.text("Usage: /d2d reload", NamedTextColor.YELLOW),
                Component.text("Usage: /d2d reload", NamedTextColor.YELLOW)), messages);
    }

    @Test
    void consoleCanReload() {
        List<CommandSender> reloaded = new ArrayList<>();
        D2dCommand command = new D2dCommand(reloaded::add);
        ConsoleCommandSender console = sender(ConsoleCommandSender.class, true, new ArrayList<>());
        assertTrue(command.canUse(console));
        command.execute(source(console), new String[] {"reload"});
        assertEquals(List.of(console), reloaded);
    }

    @Test
    void unauthorizedSenderCannotExecuteOrSeeReloadSuggestions() {
        List<CommandSender> reloaded = new ArrayList<>();
        List<Component> messages = new ArrayList<>();
        D2dCommand command = new D2dCommand(reloaded::add);
        CommandSender sender = sender(CommandSender.class, false, messages);
        CommandSourceStack source = source(sender);

        assertFalse(command.canUse(sender));
        command.execute(source, new String[] {"reload"});
        assertTrue(reloaded.isEmpty());
        assertEquals(List.of(Component.text("You don't have permission to do that.", NamedTextColor.RED)), messages);
        assertTrue(command.suggest(source, new String[] {""}).isEmpty());
        assertTrue(command.suggest(source, new String[0]).isEmpty());
    }

    @Test
    void authorizedSuggestionsAreCaseInsensitiveAndLimitedToFirstArgument() {
        D2dCommand command = new D2dCommand(sender -> {});
        CommandSourceStack source = source(sender(CommandSender.class, true, new ArrayList<>()));

        assertEquals(List.of("reload"), command.suggest(source, new String[] {""}));
        assertEquals(List.of("reload"), command.suggest(source, new String[0]));
        assertEquals(List.of("reload"), command.suggest(source, new String[] {"Re"}));
        assertTrue(command.suggest(source, new String[] {"unknown"}).isEmpty());
        assertTrue(command.suggest(source, new String[] {"reload", ""}).isEmpty());
    }

    private static <T extends CommandSender> T sender(Class<T> type, boolean permitted, List<Component> messages) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, args) -> switch (method.getName()) {
                    case "hasPermission" -> {
                        assertEquals("d2d.admin", args[0]);
                        yield permitted;
                    }
                    case "sendMessage" -> {
                        messages.add((Component) args[0]);
                        yield null;
                    }
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> "TestCommandSender";
                    default -> throw new UnsupportedOperationException(method.toString());
                }));
    }

    private static CommandSourceStack source(CommandSender sender) {
        return (CommandSourceStack) Proxy.newProxyInstance(CommandSourceStack.class.getClassLoader(),
                new Class<?>[] {CommandSourceStack.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getSender")) {
                        return sender;
                    }
                    throw new UnsupportedOperationException(method.toString());
                });
    }
}
