package dev.nxo26.fastgrant.grant;

import dev.nxo26.fastgrant.FastGrant;
import dev.nxo26.fastgrant.util.Lang;
import dev.nxo26.fastgrant.util.TimeUtils;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.actionlog.Action;
import net.luckperms.api.model.data.DataMutateResult;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.node.Node;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GrantService {

    private static final Pattern DURATION_PATTERN = Pattern.compile("^(\\d+)(s|m|h|d|w|mo|y)$");
    private static final Map<UUID, GrantSession> SESSIONS = new ConcurrentHashMap<>();

    private GrantService() {
    }

    public static boolean isAvailable() {
        return Bukkit.getPluginManager().isPluginEnabled("LuckPerms");
    }

    public static void resolveTarget(String name, BiConsumer<UUID, String> success, Consumer<String> failure) {
        if (name == null || name.trim().isEmpty()) {
            failure.accept(Lang.get("grant.service.invalid-player-name"));
            return;
        }

        api().getUserManager().lookupUniqueId(name.trim())
                .thenCompose(uuid -> uuid == null
                        ? CompletableFuture.<net.luckperms.api.model.user.User>completedFuture(null)
                        : api().getUserManager().loadUser(uuid))
                .thenAccept(user -> {
                    if (user == null) {
                        sync(() -> failure.accept(Lang.get("grant.service.player-not-found", name)));
                        return;
                    }
                    sync(() -> success.accept(user.getUniqueId(), user.getUsername()));
                })
                .exceptionally(throwable -> {
                    sync(() -> failure.accept(Lang.get("grant.service.lookup-failed", rootMessage(throwable))));
                    return null;
                });
    }

    public static void loadRanks(Consumer<List<GrantRank>> success, Consumer<String> failure) {
        api().getGroupManager().loadAllGroups().thenAccept(ignored -> {
            List<GrantRank> ranks = new ArrayList<>();
            for (Group group : api().getGroupManager().getLoadedGroups()) {
                String prefix = group.getCachedData().getMetaData().getPrefix();
                ranks.add(new GrantRank(
                        group.getName(),
                        group.getWeight().orElse(0),
                        prefix == null ? "" : prefix
                ));
            }
            ranks.sort(Comparator.comparingInt(GrantRank::getWeight).reversed());
            sync(() -> success.accept(ranks));
        }).exceptionally(throwable -> {
            sync(() -> failure.accept(Lang.get("grant.service.load-ranks-failed", rootMessage(throwable))));
            return null;
        });
    }

    public static void startDuration(Player player, UUID targetUuid, String targetName, String groupName) {
        SESSIONS.put(player.getUniqueId(), new GrantSession(targetUuid, targetName, groupName, null));
        player.closeInventory();
        player.sendMessage(Lang.get("grant.service.type-the-duration"));
    }

    public static void startReason(Player player, UUID targetUuid, String targetName, String groupName, long durationSeconds) {
        SESSIONS.put(player.getUniqueId(), new GrantSession(targetUuid, targetName, groupName, durationSeconds));
        player.closeInventory();
        player.sendMessage(Lang.get("grant.service.type-the-reason"));
    }

    public static GrantSession getSession(UUID uuid) {
        return SESSIONS.get(uuid);
    }

    public static void removeSession(UUID uuid) {
        SESSIONS.remove(uuid);
    }

    public static void grant(Player sender, UUID targetUuid, String targetName, String groupName, long durationSeconds, String reason) {
        apply(targetUuid, targetName, groupName, durationSeconds, reason, sender.getUniqueId(), sender.getName())
                .thenRun(() -> sync(() -> {
                    String duration = formatDuration(durationSeconds);
                    sender.sendMessage(Lang.get("grant.service.granted-to", groupName, targetName, duration));
                    sender.sendMessage(Lang.get("grant.service.reason", reason));

                    Player target = Bukkit.getPlayerExact(targetName);
                    if (target != null) {
                        String suffix = durationSeconds > 0
                                ? Lang.get("grant.service.received-for", duration)
                                : Lang.get("grant.service.received-permanent");
                        target.sendMessage(Lang.get("grant.service.you-have-received-the-rank", groupName, suffix));
                    }
                }))
                .exceptionally(throwable -> {
                    sync(() -> sender.sendMessage(Lang.get("grant.service.failed", rootMessage(throwable))));
                    return null;
                });
    }

    public static CompletableFuture<Void> apply(UUID targetUuid, String targetName, String groupName,
                                                long durationSeconds, String reason, UUID actorUuid, String actorName) {
        LuckPerms luckPerms = api();

        return luckPerms.getGroupManager().loadAllGroups().thenCompose(ignored -> {
            Group group = luckPerms.getGroupManager().getGroup(groupName);
            if (group == null) {
                throw new CompletionException(new IllegalStateException(
                        Lang.get("grant.service.rank-not-found", groupName)));
            }
            return luckPerms.getUserManager().loadUser(targetUuid);
        }).thenCompose(user -> {
            Node node = durationSeconds > 0
                    ? Node.builder("group." + groupName).expiry(Duration.ofSeconds(durationSeconds)).build()
                    : Node.builder("group." + groupName).build();

            DataMutateResult result = user.data().add(node);
            if (!result.wasSuccessful()) {
                throw new CompletionException(new IllegalStateException(
                        Lang.get("grant.service.already-has-rank", targetName, groupName)));
            }

            return luckPerms.getUserManager().saveUser(user);
        }).thenRun(() -> logAction(luckPerms, actorUuid, actorName, targetUuid, targetName, groupName,
                durationSeconds, reason));
    }

    public static long parseDuration(String input) {
        String value = input.trim().toLowerCase();
        if (value.equals("perm") || value.equals("permanent") || value.equals("never")) {
            return 0L;
        }

        Matcher matcher = DURATION_PATTERN.matcher(value);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(Lang.get("grant.service.invalid-duration"));
        }

        long amount = Long.parseLong(matcher.group(1));
        long seconds;
        switch (matcher.group(2)) {
            case "s":
                seconds = amount;
                break;
            case "m":
                seconds = amount * 60L;
                break;
            case "h":
                seconds = amount * 3600L;
                break;
            case "d":
                seconds = amount * 86400L;
                break;
            case "w":
                seconds = amount * 604800L;
                break;
            case "mo":
                seconds = amount * 2592000L;
                break;
            case "y":
                seconds = amount * 31536000L;
                break;
            default:
                throw new IllegalArgumentException(Lang.get("grant.service.invalid-duration-unit"));
        }

        if (seconds <= 0) {
            throw new IllegalArgumentException(Lang.get("grant.service.duration-positive"));
        }

        return seconds;
    }

    public static String formatDuration(long seconds) {
        if (seconds <= 0) {
            return Lang.get("grant.service.permanent");
        }
        return TimeUtils.formatIntoDetailedString((int) Math.min(seconds, Integer.MAX_VALUE));
    }

    private static void logAction(LuckPerms luckPerms, UUID actorUuid, String actorName, UUID targetUuid,
                                  String targetName, String groupName, long durationSeconds, String reason) {
        if (actorUuid == null || actorName == null) {
            return;
        }
        try {
            Action action = luckPerms.getActionLogger().actionBuilder()
                    .source(actorUuid)
                    .sourceName(actorName)
                    .targetType(Action.Target.Type.USER)
                    .target(targetUuid)
                    .targetName(targetName)
                    .description("granted group " + groupName + " (" + formatDuration(durationSeconds) + "): " + reason)
                    .build();
            luckPerms.getActionLogger().submit(action);
        } catch (Exception exception) {
            FastGrant.getInstance().getLogger().warning("Failed to submit grant action log: " + exception.getMessage());
        }
    }

    private static String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getMessage() == null) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return message == null || message.isEmpty() ? current.getClass().getSimpleName() : message;
    }

    private static LuckPerms api() {
        return LuckPermsProvider.get();
    }

    private static void sync(Runnable runnable) {
        if (Bukkit.isPrimaryThread()) {
            runnable.run();
        } else {
            Bukkit.getScheduler().runTask(FastGrant.getInstance(), runnable);
        }
    }
}
