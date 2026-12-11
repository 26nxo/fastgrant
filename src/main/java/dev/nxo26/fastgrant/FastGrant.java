package dev.nxo26.fastgrant;

import dev.nxo26.fastgrant.command.GrantCommand;
import dev.nxo26.fastgrant.grant.GrantChatListener;
import dev.nxo26.fastgrant.menu.MenuListener;
import dev.nxo26.fastgrant.util.Lang;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class FastGrant extends JavaPlugin {

    private static FastGrant instance;

    public static FastGrant getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        Lang.load(this);

        getServer().getPluginManager().registerEvents(new GrantChatListener(), this);
        getServer().getPluginManager().registerEvents(new MenuListener(), this);

        PluginCommand command = getCommand("grant");
        if (command != null) {
            command.setExecutor(new GrantCommand());
        }
    }

    @Override
    public void onDisable() {
        instance = null;
    }
}
