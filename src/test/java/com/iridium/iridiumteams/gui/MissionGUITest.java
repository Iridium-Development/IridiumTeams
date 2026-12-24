package com.iridium.iridiumteams.gui;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.cryptomorin.xseries.XMaterial;
import com.google.common.collect.ImmutableMap;
import com.iridium.iridiumcore.Item;
import com.iridium.iridiumcore.Persist;
import com.iridium.iridiumteams.TeamBuilder;
import com.iridium.iridiumteams.UserBuilder;
import com.iridium.iridiumteams.database.TeamMission;
import com.iridium.iridiumteams.missions.Mission;
import com.iridium.iridiumteams.missions.MissionData;
import com.iridium.iridiumteams.missions.MissionType;
import com.iridium.testplugin.TestPlugin;
import com.iridium.testplugin.TestTeam;
import com.iridium.testplugin.User;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissionGUITest {

    private final Map<Integer, Material> dailyInventoryLayout = new ImmutableMap.Builder<Integer, Material>()
            .put(9, Material.LIGHT_GRAY_STAINED_GLASS_PANE)
            .put(10, Material.SUGAR_CANE)
            .put(11, Material.LIGHT_GRAY_STAINED_GLASS_PANE)
            .put(12, Material.BONE)
            .put(13, Material.LIGHT_GRAY_STAINED_GLASS_PANE)
            .put(14, Material.BREAD)
            .put(15, Material.LIGHT_GRAY_STAINED_GLASS_PANE)
            .put(16, Material.GOLD_ORE)
            .put(17, Material.LIGHT_GRAY_STAINED_GLASS_PANE)
            .build();

    private final Map<Integer, Material> onceInventoryLayout = new ImmutableMap.Builder<Integer, Material>()
            .put(10, Material.OAK_LOG)
            .put(11, Material.STONE)
            .put(12, Material.COAL_ORE)
            .put(13, Material.IRON_ORE)
            .put(14, Material.GOLD_ORE)
            .put(15, Material.DIAMOND_ORE)
            .put(16, Material.OBSIDIAN)
            .put(NEXT_PAGE_SLOT, Material.LIME_STAINED_GLASS_PANE)
            .build();

    private static final int NEXT_PAGE_SLOT = 24;
    private static final int PREVIOUS_PAGE_SLOT = 20;

    private ServerMock serverMock;
    private PlayerMock playerMock;

    @BeforeEach
    public void setup() {
        this.serverMock = MockBukkit.mock();
        MockBukkit.load(TestPlugin.class);
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    public void DailyMissionsGUI__HasItems() {
        TestTeam testTeam = new TeamBuilder().withMissions("farmer", "hunter", "baker", "miner").build();
        MissionGUI<TestTeam, User> missionGUI = new MissionGUI<>(testTeam, MissionType.DAILY, null, TestPlugin.getInstance());
        Inventory inventory = missionGUI.getInventory();
        for (int i = 0; i < inventory.getSize(); i++) {
            assertEquals(dailyInventoryLayout.getOrDefault(i, Material.BLACK_STAINED_GLASS_PANE), inventory.getContents()[i].getType(), "Item on slot " + i + " not as expected");
        }
    }

    @Test
    public void OnceMissionsGUI__HasItems() {
        TestTeam testTeam = new TeamBuilder().build();
        MissionGUI<TestTeam, User> missionGUI = new MissionGUI<>(testTeam, MissionType.ONCE, null, TestPlugin.getInstance());
        Inventory inventory = missionGUI.getInventory();
        for (int i = 0; i < inventory.getSize(); i++) {
            assertEquals(onceInventoryLayout.getOrDefault(i, Material.BLACK_STAINED_GLASS_PANE), inventory.getContents()[i].getType(), "Item on slot " + i + " not as expected");
        }
    }

    @Test
    public void MissionGUI__SinglePage__HasNoPageButtons() {
        setMissions(ImmutableMap.of("first", mission(MissionType.ONCE, XMaterial.STONE, 0, 1)));
        Inventory inventory = openMissionGUI();

        inventoryClick(NEXT_PAGE_SLOT);

        assertEquals(1, getMissionGUI().getPage());
        assertEquals(Material.STONE, inventory.getItem(0).getType());
        assertEquals(Material.BLACK_STAINED_GLASS_PANE, inventory.getItem(NEXT_PAGE_SLOT).getType());
        assertEquals(Material.BLACK_STAINED_GLASS_PANE, inventory.getItem(PREVIOUS_PAGE_SLOT).getType());
    }

    @Test
    public void MissionGUI__SwitchesPages() {
        setMissions(ImmutableMap.of(
                "first", mission(MissionType.ONCE, XMaterial.STONE, 0, 1),
                "second", mission(MissionType.ONCE, XMaterial.DIRT, 0, 2),
                "weekly", mission(MissionType.WEEKLY, XMaterial.BREAD, 0, 3)
        ));
        Inventory inventory = openMissionGUI();
        assertEquals(Material.STONE, inventory.getItem(0).getType());
        assertEquals(Material.LIME_STAINED_GLASS_PANE, inventory.getItem(NEXT_PAGE_SLOT).getType());
        assertEquals(Material.BLACK_STAINED_GLASS_PANE, inventory.getItem(PREVIOUS_PAGE_SLOT).getType());

        inventoryClick(NEXT_PAGE_SLOT);
        assertEquals(2, getMissionGUI().getPage());
        assertEquals(Material.DIRT, inventory.getItem(0).getType());
        assertEquals(Material.BLACK_STAINED_GLASS_PANE, inventory.getItem(NEXT_PAGE_SLOT).getType());
        assertEquals(Material.RED_STAINED_GLASS_PANE, inventory.getItem(PREVIOUS_PAGE_SLOT).getType());

        inventoryClick(NEXT_PAGE_SLOT);
        assertEquals(2, getMissionGUI().getPage());

        inventoryClick(PREVIOUS_PAGE_SLOT);
        assertEquals(1, getMissionGUI().getPage());
        assertEquals(Material.STONE, inventory.getItem(0).getType());

        inventoryClick(PREVIOUS_PAGE_SLOT);
        assertEquals(1, getMissionGUI().getPage());
    }

    @Test
    public void MissionGUI__RandomMissionsOnlyOnFirstPage() {
        setMissions(ImmutableMap.of(
                "random", mission(MissionType.ONCE, XMaterial.STONE, null, 1),
                "second", mission(MissionType.ONCE, XMaterial.DIRT, 0, 2)
        ));
        Inventory inventory = openMissionGUI();
        assertEquals(Material.STONE, inventory.getItem(10).getType());

        inventoryClick(NEXT_PAGE_SLOT);

        assertEquals(Material.DIRT, inventory.getItem(0).getType());
        assertEquals(Material.BLACK_STAINED_GLASS_PANE, inventory.getItem(10).getType());
    }

    @Test
    public void MissionGUI__CompletedMission__ShowsCompletedItem() {
        Item completedItem = new Item(XMaterial.EMERALD, 1, "Done %progress_1%", Collections.singletonList("Completed"));
        completedItem.glow = true;
        setMissions(ImmutableMap.of("first", mission(MissionType.ONCE, XMaterial.STONE, 0, 1, completedItem)));

        ItemStack itemStack = openMissionGUI(9).getItem(0);
        assertEquals(Material.STONE, itemStack.getType());
        assertTrue(itemStack.getEnchantments().isEmpty());

        itemStack = openMissionGUI(10).getItem(0);
        assertEquals(Material.EMERALD, itemStack.getType());
        assertEquals("Done 10", itemStack.getItemMeta().getDisplayName());
        assertEquals(Collections.singletonList("Completed"), itemStack.getItemMeta().getLore());
        assertFalse(itemStack.getEnchantments().isEmpty());
        assertTrue(itemStack.getItemMeta().hasItemFlag(ItemFlag.HIDE_ENCHANTS));
    }

    @Test
    public void MissionGUI__CompletedMission__WithoutCompletedItem__ShowsItem() {
        setMissions(ImmutableMap.of("first", mission(MissionType.ONCE, XMaterial.STONE, 0, 1)));

        assertEquals(Material.STONE, openMissionGUI(10).getItem(0).getType());
    }

    @Test
    public void DefaultMissions__OnlyFinalLevelHasGlowingCompletedItem() {
        for (Mission mission : TestPlugin.getInstance().getMissions().missions.values()) {
            int levels = mission.getMissionData().size();
            mission.getMissionData().forEach((level, missionData) -> assertEquals(level == levels, missionData.getCompletedItem() != null && missionData.getCompletedItem().glow));
        }
    }

    @Test
    public void MissionData__CompletedItem__SurvivesSavingAndLoading() {
        Persist persist = new Persist(Persist.PersistType.YAML, TestPlugin.getInstance());
        MissionData missionData = mission(MissionType.ONCE, XMaterial.STONE, 0, 1).getMissionData().get(1);

        String unset = persist.toString(missionData);
        assertTrue(unset.contains("completedItem: null"));
        MissionData loaded = persist.load(MissionData.class, unset);
        assertNull(loaded.getCompletedItem());

        Item completedItem = new Item(XMaterial.EMERALD, 1, "Done", Collections.emptyList());
        completedItem.glow = true;
        missionData = mission(MissionType.ONCE, XMaterial.STONE, 0, 1, completedItem).getMissionData().get(1);
        loaded = persist.load(MissionData.class, persist.toString(missionData));
        assertEquals(XMaterial.EMERALD, loaded.getCompletedItem().material);
        assertTrue(loaded.getCompletedItem().glow);
    }

    private Inventory openMissionGUI(int progress) {
        TestTeam testTeam = new TeamBuilder().build();
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "first");
        TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).setProgress(progress);
        return new MissionGUI<>(testTeam, MissionType.ONCE, null, TestPlugin.getInstance()).getInventory();
    }

    private void setMissions(Map<String, Mission> missions) {
        TestPlugin.getInstance().getMissions().missions = missions;
    }

    private Mission mission(MissionType missionType, XMaterial material, Integer slot, int page) {
        return mission(missionType, material, slot, page, null);
    }

    private Mission mission(MissionType missionType, XMaterial material, Integer slot, int page, Item completedItem) {
        Item item = new Item(material, 1, "Mission", Collections.emptyList());
        item.slot = slot;
        MissionData missionData = new MissionData(item, Collections.singletonList("MINE:STONE:10"), 1, null, "", Collections.emptyList(), page, completedItem);
        return new Mission(ImmutableMap.of(1, missionData), missionType);
    }

    private Inventory openMissionGUI() {
        TestTeam testTeam = new TeamBuilder().build();
        playerMock = new UserBuilder(serverMock).withTeam(testTeam).build();
        playerMock.openInventory(new MissionGUI<>(testTeam, MissionType.ONCE, playerMock, TestPlugin.getInstance()).getInventory());
        return playerMock.getOpenInventory().getTopInventory();
    }

    private MissionGUI<?, ?> getMissionGUI() {
        return (MissionGUI<?, ?>) playerMock.getOpenInventory().getTopInventory().getHolder();
    }

    private void inventoryClick(int slot) {
        playerMock.simulateInventoryClick(slot);
    }
}
