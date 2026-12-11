package dev.nxo26.fastgrant.grant;

import dev.nxo26.fastgrant.menu.Button;
import dev.nxo26.fastgrant.menu.Menu;
import dev.nxo26.fastgrant.util.Lang;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GrantDurationMenu extends Menu {

    private final UUID targetUuid;
    private final String targetName;
    private final GrantRank rank;
    private final List<GrantRank> ranks;

    public GrantDurationMenu(UUID targetUuid, String targetName, GrantRank rank, List<GrantRank> ranks) {
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.rank = rank;
        this.ranks = ranks;
    }

    @Override
    public String getTitle(Player player) {
        return Lang.get("menu.title.grant", this.rank.getName());
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(11, durationButton("permanent", Material.NETHER_STAR, 0L));
        buttons.put(12, durationButton("one-day", Material.WATCH, 86400L));
        buttons.put(13, durationButton("seven-days", Material.SEEDS, 604800L));
        buttons.put(14, durationButton("thirty-days", Material.BREAD, 2592000L));
        buttons.put(15, durationButton("ninety-days", Material.GOLDEN_APPLE, 7776000L));

        buttons.put(22, new Button() {
            @Override
            public String getName(Player player) {
                return Lang.get("ui.grant.grantdurationmenu.custom-duration");
            }

            @Override
            public List<String> getDescription(Player player) {
                return List.of(
                        Lang.get("ui.grant.grantdurationmenu.choose-the-duration-in-chat"),
                        Lang.get("ui.grant.grantdurationmenu.examples"),
                        "",
                        Lang.get("ui.grant.grantdurationmenu.getdescription-click-to-continue")
                );
            }

            @Override
            public Material getMaterial(Player player) {
                return Material.PAPER;
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType) {
                GrantService.startDuration(player, targetUuid, targetName, rank.getName());
            }
        });

        buttons.put(18, new Button() {
            @Override
            public String getName(Player player) {
                return Lang.get("ui.grant.grantdurationmenu.back");
            }

            @Override
            public List<String> getDescription(Player player) {
                return List.of(Lang.get("ui.grant.grantdurationmenu.return-to-the-rank-list"));
            }

            @Override
            public Material getMaterial(Player player) {
                return Material.ARROW;
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType) {
                new GrantRankMenu(targetUuid, targetName, ranks).openMenu(player);
            }
        });

        return buttons;
    }

    private Button durationButton(String key, Material material, long seconds) {
        return new Button() {
            @Override
            public String getName(Player player) {
                return Lang.get("ui.grant.grantdurationmenu.duration." + key + ".name");
            }

            @Override
            public List<String> getDescription(Player player) {
                return List.of(
                        Lang.get("ui.grant.grantdurationmenu.duration." + key + ".lore"),
                        "",
                        Lang.get("ui.grant.grantdurationmenu.getdescription-click-to-select-this-duration")
                );
            }

            @Override
            public Material getMaterial(Player player) {
                return material;
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType) {
                GrantService.startReason(player, targetUuid, targetName, rank.getName(), seconds);
            }
        };
    }
}
