package dev.nxo26.fastgrant.grant;

import dev.nxo26.fastgrant.FastGrant;
import dev.nxo26.fastgrant.util.Lang;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class GrantChatListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        GrantSession session = GrantService.getSession(uuid);
        if (session == null) {
            return;
        }

        event.setCancelled(true);
        event.getRecipients().clear();

        String message = event.getMessage().trim();
        if (message.equalsIgnoreCase("cancel")) {
            GrantService.removeSession(uuid);
            sync(() -> player.sendMessage(Lang.get("grant.listener.grant-cancelled")));
            return;
        }

        if (session.getDurationSeconds() == null) {
            long seconds;
            try {
                seconds = GrantService.parseDuration(message);
            } catch (IllegalArgumentException exception) {
                sync(() -> player.sendMessage(exception.getMessage()));
                return;
            }

            session.setDurationSeconds(seconds);
            sync(() -> player.sendMessage(Lang.get("grant.service.type-the-reason")));
            return;
        }

        GrantService.removeSession(uuid);
        String reason = message.length() > 200 ? message.substring(0, 200) : message;
        long seconds = session.getDurationSeconds();
        sync(() -> GrantService.grant(player, session.getTargetUuid(), session.getTargetName(),
                session.getGroupName(), seconds, reason));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        GrantService.removeSession(event.getPlayer().getUniqueId());
    }

    private void sync(Runnable runnable) {
        if (Bukkit.isPrimaryThread()) {
            runnable.run();
        } else {
            Bukkit.getScheduler().runTask(FastGrant.getInstance(), runnable);
        }
    }
}
