package dev.nxo26.fastgrant.command;

import dev.nxo26.fastgrant.grant.GrantRankMenu;
import dev.nxo26.fastgrant.grant.GrantService;
import dev.nxo26.fastgrant.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class GrantCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.get("command.players-only"));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(Lang.get("command.usage"));
            return true;
        }

        if (!Bukkit.getPluginManager().isPluginEnabled("LuckPerms")) {
            player.sendMessage(Lang.get("common.luckperms-is-not-installed-or-not-enabled"));
            return true;
        }

        GrantService.resolveTarget(args[0], (uuid, name) -> GrantService.loadRanks(
                ranks -> new GrantRankMenu(uuid, name, ranks).openMenu(player),
                player::sendMessage
        ), player::sendMessage);

        return true;
    }
}
