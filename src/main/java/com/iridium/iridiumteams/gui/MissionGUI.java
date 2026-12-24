package com.iridium.iridiumteams.gui;

import com.iridium.iridiumcore.Item;
import com.iridium.iridiumcore.gui.BackGUI;
import com.iridium.iridiumcore.utils.ItemStackUtils;
import com.iridium.iridiumcore.utils.Placeholder;
import com.iridium.iridiumcore.utils.StringUtils;
import com.iridium.iridiumteams.IridiumTeams;
import com.iridium.iridiumteams.configs.inventories.NoItemGUI;
import com.iridium.iridiumteams.database.IridiumUser;
import com.iridium.iridiumteams.database.Team;
import com.iridium.iridiumteams.database.TeamMission;
import com.iridium.iridiumteams.missions.MissionData;
import com.iridium.iridiumteams.missions.MissionType;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MissionGUI<T extends Team, U extends IridiumUser<T>> extends BackGUI {

    private final T team;
    @Getter
    private final MissionType missionType;
    private final IridiumTeams<T, U> iridiumTeams;
    @Getter
    private int page = 1;

    public MissionGUI(T team, MissionType missionType, Player player, IridiumTeams<T, U> iridiumTeams) {
        super(iridiumTeams.getInventories().missionGUI.get(missionType).background, player, iridiumTeams.getInventories().backButton);
        this.team = team;
        this.missionType = missionType;
        this.iridiumTeams = iridiumTeams;
    }

    @NotNull
    @Override
    public Inventory getInventory() {
        NoItemGUI noItemGUI = iridiumTeams.getInventories().missionGUI.get(missionType);
        Inventory inventory = Bukkit.createInventory(this, noItemGUI.size, StringUtils.color(noItemGUI.title));
        addContent(inventory);
        return inventory;
    }

    @Override
    public void addContent(Inventory inventory) {
        super.addContent(inventory);

        iridiumTeams.getMissionManager().generateMissionData(team, missionType);

        List<TeamMission> teamMissions = getTeamMissions();
        int dailyIndex = 0;
        for (TeamMission teamMission : teamMissions) {
            MissionData missionData = getMissionData(teamMission);
            if (missionData.getItem().slot != null) {
                if (missionData.getPage() != page) continue;
                inventory.setItem(missionData.getItem().slot, getItem(teamMission));
            } else if (page == 1 && dailyIndex < iridiumTeams.getMissions().dailySlots.size()) {
                inventory.setItem(iridiumTeams.getMissions().dailySlots.get(dailyIndex), getItem(teamMission));
                dailyIndex++;
            }
        }

        if (hasNextPage(teamMissions)) {
            inventory.setItem(getNextPageSlot(inventory), ItemStackUtils.makeItem(iridiumTeams.getInventories().nextPage));
        }
        if (hasPreviousPage()) {
            inventory.setItem(getPreviousPageSlot(inventory), ItemStackUtils.makeItem(iridiumTeams.getInventories().previousPage));
        }
    }

    @Override
    public void onInventoryClick(InventoryClickEvent event) {
        super.onInventoryClick(event);

        if (event.getSlot() == getNextPageSlot(event.getInventory()) && hasNextPage(getTeamMissions())) {
            page++;
            addContent(event.getInventory());
        } else if (event.getSlot() == getPreviousPageSlot(event.getInventory()) && hasPreviousPage()) {
            page--;
            addContent(event.getInventory());
        }
    }

    private int getNextPageSlot(Inventory inventory) {
        return inventory.getSize() - 3;
    }

    private int getPreviousPageSlot(Inventory inventory) {
        return inventory.getSize() - 7;
    }

    private boolean hasNextPage(List<TeamMission> teamMissions) {
        return teamMissions.stream()
                .map(this::getMissionData)
                .anyMatch(missionData -> missionData.getItem().slot != null && missionData.getPage() > page);
    }

    private boolean hasPreviousPage() {
        return page > 1;
    }

    private List<TeamMission> getTeamMissions() {
        return iridiumTeams.getTeamManager().getTeamMissions(team).stream()
                .filter(teamMission -> iridiumTeams.getMissions().missions.containsKey(teamMission.getMissionName()))
                .filter(teamMission -> iridiumTeams.getMissions().missions.get(teamMission.getMissionName()).getMissionType() == missionType)
                .collect(Collectors.toList());
    }

    private MissionData getMissionData(TeamMission teamMission) {
        return iridiumTeams.getMissions().missions.get(teamMission.getMissionName()).getMissionData().get(teamMission.getMissionLevel());
    }

    private ItemStack getItem(TeamMission teamMission) {
        MissionData missionData = getMissionData(teamMission);

        List<Placeholder> placeholders = IntStream.range(0, missionData.getMissions().size())
                .boxed()
                .map(integer -> iridiumTeams.getTeamManager().getTeamMissionData(teamMission, integer))
                .map(islandMission -> new Placeholder("progress_" + (islandMission.getMissionIndex() + 1), String.valueOf(islandMission.getProgress())))
                .collect(Collectors.toList());

        int seconds = Math.max((int) (teamMission.getRemainingTime() % 60), 0);
        int minutes = Math.max((int) ((teamMission.getRemainingTime() % 3600) / 60), 0);
        int hours = Math.max((int) (teamMission.getRemainingTime() / 3600), 0);
        placeholders.add(new Placeholder("timeremaining_hours", String.valueOf(hours)));
        placeholders.add(new Placeholder("timeremaining_minutes", String.valueOf(minutes)));
        placeholders.add(new Placeholder("timeremaining_seconds", String.valueOf(seconds)));
        return ItemStackUtils.makeItem(getDisplayItem(teamMission, missionData), placeholders);
    }

    private Item getDisplayItem(TeamMission teamMission, MissionData missionData) {
        if (missionData.getCompletedItem() == null) return missionData.getItem();
        boolean completed = iridiumTeams.getMissionManager().hasCompletedMission(team, teamMission.getMissionName(), missionData);
        return completed ? missionData.getCompletedItem() : missionData.getItem();
    }
}
