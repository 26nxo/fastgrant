package dev.nxo26.fastgrant.grant;

import dev.nxo26.fastgrant.menu.Button;
import dev.nxo26.fastgrant.menu.Menu;
import dev.nxo26.fastgrant.util.Lang;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GrantRankMenu extends Menu {

    private final UUID targetUuid;
    private final String targetName;
    private final List<GrantRank> ranks;

    public GrantRankMenu(UUID targetUuid, String targetName, List<GrantRank> ranks) {
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.ranks = ranks;
    }

    @Override
    public String getTitle(Player player) {
        return Lang.get("menu.title.grant", this.targetName);
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (this.ranks.isEmpty()) {
            buttons.put(22, new Button() {
                @Override
                public String getName(Player player) {
                    return Lang.get("ui.grant.grantrankmenu.no-ranks-found");
                }

                @Override
                public List<String> getDescription(Player player) {
                    return List.of(Lang.get("ui.grant.grantrankmenu.create-a-group-in-luckperms-first"));
                }

                @Override
                public Material getMaterial(Player player) {
                    return Material.BARRIER;
                }
            });
            return buttons;
        }

        int slot = 0;
        for (GrantRank rank : this.ranks) {
            if (slot >= 54) {
                break;
            }

            buttons.put(slot++, new Button() {
                @Override
                public String getName(Player player) {
                    String prefix = rank.getPrefix().isEmpty()
                            ? ""
                            : ChatColor.translateAlternateColorCodes('&', rank.getPrefix()) + " ";
                    return prefix + ChatColor.YELLOW + rank.getName();
                }

                @Override
                public List<String> getDescription(Player player) {
                    List<String> lore = new ArrayList<>();
                    lore.add(Lang.get("ui.grant.grantrankmenu.getdescription-group", rank.getName()));
                    lore.add(Lang.get("ui.grant.grantrankmenu.getdescription-weight", rank.getWeight()));
                    if (!rank.getPrefix().isEmpty()) {
                        lore.add(Lang.get("ui.grant.grantrankmenu.prefix", ChatColor.translateAlternateColorCodes('&', rank.getPrefix())));
                    }
                    lore.add("");
                    lore.add(Lang.get("ui.grant.grantrankmenu.click-to-select-this-rank"));
                    return lore;
                }

                @Override
                public Material getMaterial(Player player) {
                    return Material.NAME_TAG;
                }

                @Override
                public void clicked(Player player, int slot, ClickType clickType) {
                    new GrantDurationMenu(targetUuid, targetName, rank, ranks).openMenu(player);
                }
            });
        }

        return buttons;
    }
}
