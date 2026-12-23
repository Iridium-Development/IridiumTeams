package com.iridium.iridiumteams.gui;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.google.common.collect.ImmutableMap;
import com.iridium.iridiumcore.utils.StringUtils;
import com.iridium.iridiumteams.TeamBuilder;
import com.iridium.iridiumteams.UserBuilder;
import com.iridium.iridiumteams.configs.inventories.MissionTypeSelectorInventoryConfig;
import com.iridium.iridiumteams.missions.MissionType;
import com.iridium.testplugin.TestPlugin;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MissionTypeSelectorGUITest {

    private ServerMock serverMock;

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
    public void MissionTypeSelectorGUI__HasItems() {
        assertLayout(ImmutableMap.of(11, Material.IRON_INGOT, 13, Material.GOLD_INGOT, 15, Material.DIAMOND), createInventory());
    }

    @Test
    public void MissionTypeSelectorGUI__ShowsInfinite__WhenEnabled() {
        MissionTypeSelectorInventoryConfig config = TestPlugin.getInstance().getInventories().missionTypeSelectorGUI;
        config.daily.enabled = false;
        config.infinite.enabled = true;

        Inventory inventory = createInventory();

        assertLayout(ImmutableMap.of(11, Material.IRON_INGOT, 13, Material.GOLD_INGOT, 15, Material.DIAMOND), inventory);
        assertEquals(StringUtils.color(config.infinite.item.displayName), inventory.getItem(11).getItemMeta().getDisplayName());
    }

    @Test
    public void MissionTypeSelectorGUI__HidesItems__WhenDisabled() {
        disableAll();

        assertLayout(Collections.emptyMap(), createInventory());
    }

    @Test
    public void MissionTypeSelectorGUI__ClickDaily__OpensMissions() {
        assertClickOpens(11, MissionType.DAILY);
    }

    @Test
    public void MissionTypeSelectorGUI__ClickWeekly__OpensMissions() {
        assertClickOpens(13, MissionType.WEEKLY);
    }

    @Test
    public void MissionTypeSelectorGUI__ClickInfinite__OpensMissions() {
        MissionTypeSelectorInventoryConfig config = TestPlugin.getInstance().getInventories().missionTypeSelectorGUI;
        config.daily.enabled = false;
        config.infinite.enabled = true;

        assertClickOpens(11, MissionType.INFINITE);
    }

    @Test
    public void MissionTypeSelectorGUI__ClickOnce__OpensMissions() {
        assertClickOpens(15, MissionType.ONCE);
    }

    @Test
    public void MissionTypeSelectorGUI__Click__DoesNothing__WhenDisabled() {
        PlayerMock playerMock = openInventory();
        disableAll();
        Inventory inventory = playerMock.getOpenInventory().getTopInventory();

        playerMock.simulateInventoryClick(11);
        playerMock.simulateInventoryClick(13);
        playerMock.simulateInventoryClick(15);

        assertSame(inventory, playerMock.getOpenInventory().getTopInventory());
    }

    private void disableAll() {
        MissionTypeSelectorInventoryConfig config = TestPlugin.getInstance().getInventories().missionTypeSelectorGUI;
        config.daily.enabled = false;
        config.weekly.enabled = false;
        config.infinite.enabled = false;
        config.once.enabled = false;
    }

    private Inventory createInventory() {
        return new MissionTypeSelectorGUI<>(null, TestPlugin.getInstance()).getInventory();
    }

    private PlayerMock openInventory() {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(new TeamBuilder().build()).build();
        playerMock.openInventory(new MissionTypeSelectorGUI<>(playerMock, TestPlugin.getInstance()).getInventory());
        return playerMock;
    }

    private void assertClickOpens(int slot, MissionType missionType) {
        PlayerMock playerMock = openInventory();

        InventoryClickEvent inventoryClickEvent = playerMock.simulateInventoryClick(slot);

        assertTrue(inventoryClickEvent.isCancelled());
        MissionGUI<?, ?> missionGUI = assertInstanceOf(MissionGUI.class, playerMock.getOpenInventory().getTopInventory().getHolder());
        assertEquals(missionType, missionGUI.getMissionType());
    }

    private void assertLayout(Map<Integer, Material> expectedItems, Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            Material background = i >= 9 && i < 18 ? Material.LIGHT_GRAY_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE;
            assertEquals(expectedItems.getOrDefault(i, background), inventory.getItem(i).getType(), "Item on slot " + i + " not as expected");
        }
    }

}
