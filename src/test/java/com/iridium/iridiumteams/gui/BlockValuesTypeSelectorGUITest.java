package com.iridium.iridiumteams.gui;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.cryptomorin.xseries.XMaterial;
import com.google.common.collect.ImmutableMap;
import com.iridium.iridiumcore.utils.StringUtils;
import com.iridium.iridiumteams.TeamBuilder;
import com.iridium.iridiumteams.UserBuilder;
import com.iridium.testplugin.TestPlugin;
import com.iridium.testplugin.TestTeam;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BlockValuesTypeSelectorGUITest {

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
    public void BlockValuesTypeSelectorGUI__HasItems() {
        assertLayout(ImmutableMap.of(11, Material.DIAMOND_BLOCK, 15, Material.SPAWNER), createInventory());
    }

    @Test
    public void BlockValuesTypeSelectorGUI__HidesBlocks__WhenDisabled() {
        TestPlugin.getInstance().getInventories().blockValuesTypeSelectorGUI.blocks.enabled = false;

        assertLayout(Collections.singletonMap(15, Material.SPAWNER), createInventory());
    }

    @Test
    public void BlockValuesTypeSelectorGUI__HidesSpawners__WhenDisabled() {
        TestPlugin.getInstance().getInventories().blockValuesTypeSelectorGUI.spawners.enabled = false;

        assertLayout(Collections.singletonMap(11, Material.DIAMOND_BLOCK), createInventory());
    }

    @Test
    public void BlockValuesTypeSelectorGUI__ClickBlocks__OpensSelectedTeam() {
        TestTeam otherTeam = new TeamBuilder("OtherTeam").withBlocks(XMaterial.DIAMOND_BLOCK, 4).build();
        PlayerMock playerMock = openForTeam(otherTeam);

        InventoryClickEvent inventoryClickEvent = playerMock.simulateInventoryClick(11);
        serverMock.getScheduler().performOneTick();

        assertTrue(inventoryClickEvent.isCancelled());
        Inventory inventory = playerMock.getOpenInventory().getTopInventory();
        assertInstanceOf(BlockValueGUI.class, inventory.getHolder());
        assertEquals(StringUtils.color("&9Team Value: &740.0 (4)"), inventory.getItem(12).getItemMeta().getLore().get(1));
    }

    @Test
    public void BlockValuesTypeSelectorGUI__ClickSpawners__OpensSelectedTeam() {
        TestTeam otherTeam = new TeamBuilder("OtherTeam").withSpawners(EntityType.PIG, 4).build();
        PlayerMock playerMock = openForTeam(otherTeam);

        InventoryClickEvent inventoryClickEvent = playerMock.simulateInventoryClick(15);
        serverMock.getScheduler().performOneTick();

        assertTrue(inventoryClickEvent.isCancelled());
        Inventory inventory = playerMock.getOpenInventory().getTopInventory();
        assertInstanceOf(SpawnerValueGUI.class, inventory.getHolder());
        assertEquals(StringUtils.color("&9Team Value: &7400.0 (4)"), inventory.getItem(10).getItemMeta().getLore().get(1));
    }

    @Test
    public void BlockValuesTypeSelectorGUI__Click__DoesNothing__WhenDisabled() {
        PlayerMock playerMock = openForTeam(new TeamBuilder("OtherTeam").build());
        TestPlugin.getInstance().getInventories().blockValuesTypeSelectorGUI.blocks.enabled = false;
        TestPlugin.getInstance().getInventories().blockValuesTypeSelectorGUI.spawners.enabled = false;
        Inventory inventory = playerMock.getOpenInventory().getTopInventory();

        playerMock.simulateInventoryClick(11);
        playerMock.simulateInventoryClick(15);

        assertSame(inventory, playerMock.getOpenInventory().getTopInventory());
    }

    private Inventory createInventory() {
        return new BlockValuesTypeSelectorGUI<>("", null, TestPlugin.getInstance()).getInventory();
    }

    private PlayerMock openForTeam(TestTeam testTeam) {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(new TeamBuilder().build()).build();
        playerMock.openInventory(new BlockValuesTypeSelectorGUI<>(testTeam.getName(), playerMock, TestPlugin.getInstance()).getInventory());
        return playerMock;
    }

    private void assertLayout(Map<Integer, Material> expectedItems, Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            Material background = i >= 9 && i < 18 ? Material.LIGHT_GRAY_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE;
            assertEquals(expectedItems.getOrDefault(i, background), inventory.getItem(i).getType(), "Item on slot " + i + " not as expected");
        }
    }

}
