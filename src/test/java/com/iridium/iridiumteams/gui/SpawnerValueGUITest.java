package com.iridium.iridiumteams.gui;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.google.common.collect.ImmutableMap;
import com.iridium.iridiumcore.utils.StringUtils;
import com.iridium.iridiumteams.TeamBuilder;
import com.iridium.iridiumteams.UserBuilder;
import com.iridium.iridiumteams.configs.BlockValues;
import com.iridium.testplugin.TestPlugin;
import com.iridium.testplugin.TestTeam;
import com.iridium.testplugin.User;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpawnerValueGUITest {

    private final Map<Integer, Material> inventoryLayout = new ImmutableMap.Builder<Integer, Material>()
            .put(10, Material.PIG_SPAWN_EGG)
            .build();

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
    public void SpawnerValueGUI__HasItems() {
        Inventory inventory = openInventory(new TeamBuilder().build());

        assertLayout(inventoryLayout, inventory);
    }

    @Test
    public void SpawnerValueGUI__HasItems__WhenOpenedFromTypeSelector() {
        TestTeam testTeam = new TeamBuilder().build();
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(testTeam).build();
        serverMock.dispatchCommand(playerMock, "test blockvalues");

        playerMock.simulateInventoryClick(TestPlugin.getInstance().getInventories().blockValuesTypeSelectorGUI.spawners.item.slot);
        serverMock.getScheduler().performOneTick();

        Map<Integer, Material> layoutWithBackButton = new ImmutableMap.Builder<Integer, Material>()
                .putAll(inventoryLayout)
                .put(49, Material.NETHER_STAR)
                .build();
        assertLayout(layoutWithBackButton, playerMock.getOpenInventory().getTopInventory());
    }

    @Test
    public void SpawnerValueGUI__ShowsNameAndValues() {
        new TeamBuilder().withSpawners(EntityType.PIG, 7).build();
        TestTeam testTeam = new TeamBuilder().withSpawners(EntityType.PIG, 4).build();

        ItemStack itemStack = openInventory(testTeam).getItem(10);

        assertEquals(StringUtils.color("&b&lPig Spawner"), itemStack.getItemMeta().getDisplayName());
        assertEquals(StringUtils.color(Arrays.asList("&9Value: &7100.0", "&9Team Value: &7400.0 (4)")), itemStack.getItemMeta().getLore());
    }

    @Test
    public void SpawnerValueGUI__OnlyShowsItemsOnCurrentPage() {
        TestPlugin.getInstance().getBlockValues().spawnerValues = ImmutableMap.of(
                EntityType.COW, new BlockValues.ValuableBlock(1, "First Page", 1, 20),
                EntityType.ZOMBIE, new BlockValues.ValuableBlock(1, "Second Page", 2, 21)
        );

        Inventory inventory = openInventory(new TeamBuilder().build());

        assertLayout(Collections.singletonMap(20, Material.COW_SPAWN_EGG), inventory);
    }

    @Test
    public void SpawnerValueGUI__ShowsSpawner__WhenEntityHasNoSpawnEgg() {
        TestPlugin.getInstance().getBlockValues().spawnerValues = ImmutableMap.of(
                EntityType.GIANT, new BlockValues.ValuableBlock(1, "Giant Spawner", 1, 20)
        );

        Inventory inventory = openInventory(new TeamBuilder().build());

        assertLayout(Collections.singletonMap(20, Material.SPAWNER), inventory);
    }

    private Inventory openInventory(TestTeam testTeam) {
        Inventory inventory = new SpawnerValueGUI<TestTeam, User>(testTeam, null, TestPlugin.getInstance()).getInventory();
        serverMock.getScheduler().performOneTick();
        return inventory;
    }

    private void assertLayout(Map<Integer, Material> expectedLayout, Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack itemStack = inventory.getItem(i);
            assertEquals(expectedLayout.getOrDefault(i, Material.BLACK_STAINED_GLASS_PANE), itemStack == null ? null : itemStack.getType(), "Item on slot " + i + " not as expected");
        }
    }

}
