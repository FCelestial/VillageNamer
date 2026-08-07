package top.miragedge.villagenamer.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import top.miragedge.villagenamer.VillageNamerPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VillageCommand implements CommandExecutor, TabCompleter {
    private final VillageNamerPlugin plugin;

    public VillageCommand(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("只有玩家才能使用此命令").color(NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            sendUsage(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "toggle" -> handleToggle(player);
            case "info" -> handleInfo(player);
            case "rename" -> handleRename(player, args);
            default -> sendUsage(player);
        }
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage(Component.text("=== VillageNamer 命令帮助 ===").color(NamedTextColor.LIGHT_PURPLE));
        player.sendMessage(Component.text("/village toggle").color(NamedTextColor.WHITE)
                .append(Component.text(" - 开关村庄名称显示").color(NamedTextColor.GRAY)));
        player.sendMessage(Component.text("/village info").color(NamedTextColor.WHITE)
                .append(Component.text(" - 查看当前所在村庄信息").color(NamedTextColor.GRAY)));
        player.sendMessage(Component.text("/village rename <名称>").color(NamedTextColor.WHITE)
                .append(Component.text(" - 重命名当前村庄（管理员）").color(NamedTextColor.GRAY)));
    }

    private void handleToggle(Player player) {
        var pc = plugin.getPlayerConfig();
        boolean current = pc.isVillageDisplayEnabled(player.getUniqueId());
        pc.setVillageDisplayEnabled(player.getUniqueId(), !current);

        player.sendMessage(
                Component.text("村庄名称显示：")
                        .color(NamedTextColor.WHITE)
                        .append(Component.text(!current ? "已开启" : "已关闭")
                                .color(!current ? NamedTextColor.GREEN : NamedTextColor.RED))
        );
    }

    private void handleInfo(Player player) {
        var vm = plugin.getVillageManager();
        if (!vm.isInVillage(player)) {
            player.sendMessage(Component.text("你当前不在任何已命名的村庄中").color(NamedTextColor.GRAY));
            return;
        }

        String key = vm.getVillageKey(player);
        String name = plugin.getVillageStorage().getVillageName(key);

        if (name != null) {
            player.sendMessage(
                    Component.text("当前村庄：").color(NamedTextColor.WHITE)
                            .append(Component.text(name).color(NamedTextColor.GOLD))
            );
        }
    }

    private void handleRename(Player player, String[] args) {
        if (!player.hasPermission("villagenamer.admin")) {
            player.sendMessage(Component.text("你没有权限重命名村庄").color(NamedTextColor.RED));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(Component.text("用法：/village rename <村庄名称>").color(NamedTextColor.RED));
            return;
        }

        var vm = plugin.getVillageManager();
        if (!vm.isInVillage(player)) {
            player.sendMessage(Component.text("你当前不在任何村庄中，无法重命名").color(NamedTextColor.GRAY));
            return;
        }

        // Build new name from remaining args
        String newName = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        String key = vm.getVillageKey(player);

        plugin.getVillageStorage().setVillageName(key, newName);
        player.sendMessage(
                Component.text("村庄已重命名为：").color(NamedTextColor.WHITE)
                        .append(Component.text(newName).color(NamedTextColor.GOLD))
        );
    }

    // === Tab Completer ===
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.add("toggle");
            completions.add("info");
            if (sender.hasPermission("villagenamer.admin")) {
                completions.add("rename");
            }
        }
        return completions;
    }
}