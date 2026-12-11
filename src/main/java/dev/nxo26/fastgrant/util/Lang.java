package dev.nxo26.fastgrant.util;

import dev.nxo26.fastgrant.FastGrant;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class Lang {

    private static final Map<String, String> MESSAGES = new ConcurrentHashMap<>();
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private Lang() {
    }

    public static void load(FastGrant plugin) {
        final File file = new File(plugin.getDataFolder(), "lang.yml");

        if (!file.exists()) {
            plugin.saveResource("lang.yml", false);
        }

        final YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        MESSAGES.clear();

        for (String key : config.getKeys(true)) {
            final String value = config.getString(key);
            if (value != null) {
                MESSAGES.put(key, value);
            }
        }

        try (InputStream stream = plugin.getResource("lang.yml")) {
            if (stream != null) {
                final YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(stream, StandardCharsets.UTF_8));

                boolean changed = false;

                for (String key : defaults.getKeys(true)) {
                    final String value = defaults.getString(key);
                    if (value != null && !MESSAGES.containsKey(key)) {
                        config.set(key, value);
                        MESSAGES.put(key, value);
                        changed = true;
                    }
                }

                if (changed) {
                    config.save(file);
                }
            }
        } catch (Exception exception) {
            plugin.getLogger().warning("Failed to load lang.yml defaults: " + exception.getMessage());
        }
    }

    public static String get(String key, Object... args) {
        String message = MESSAGES.get(key);

        if (message == null) {
            if (WARNED.add(key)) {
                FastGrant.getInstance().getLogger().warning("Missing lang key: " + key);
            }
            return key;
        }

        for (int i = 0; i < args.length; i++) {
            message = message.replace("{" + i + "}", String.valueOf(args[i]));
        }

        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
