package com.iridium.iridiumteams.gui;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.cryptomorin.xseries.XMaterial;
import com.google.common.collect.ImmutableMap;
import com.iridium.iridiumcore.utils.StringUtils;
import com.iridium.iridiumteams.TeamBuilder;
import com.iridium.iridiumteams.UserBuilder;
import com.iridium.iridiumteams.configs.BlockValues;
import com.iridium.testplugin.TestPlugin;
import com.iridium.testplugin.TestTeam;
import com.iridium.testplugin.User;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlockValueGUITest {

    private final Map<Integer, Material> inventoryLayout = new ImmutableMap.Builder<Integer, Material>()
            .put(10, Material.IRON_BLOCK)
            .put(11, Material.GOLD_BLOCK)
            .put(12, Material.DIAMOND_BLOCK)
            .put(13, Material.EMERALD_BLOCK)
            .put(14, Material.NETHERITE_BLOCK)
            .put(15, Material.HOPPER)
            .put(16, Material.BEACON)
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
    public void BlockValueGUI__HasItems() {
        Inventory inventory = openInventory(new TeamBuilder().build());

        assertLayout(inventoryLayout, inventory);
    }

    @Test
    public void BlockValueGUI__HasItems__WhenOpenedFromTypeSelector() {
        TestTeam testTeam = new TeamBuilder().build();
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(testTeam).build();
        serverMock.dispatchCommand(playerMock, "test blockvalues");

        playerMock.simulateInventoryClick(TestPlugin.getInstance().getInventories().blockValuesTypeSelectorGUI.blocks.item.slot);
        serverMock.getScheduler().performOneTick();

        Map<Integer, Material> layoutWithBackButton = new ImmutableMap.Builder<Integer, Material>()
                .putAll(inventoryLayout)
                .put(49, Material.NETHER_STAR)
                .build();
        assertLayout(layoutWithBackButton, playerMock.getOpenInventory().getTopInventory());
    }

    @Test
    public void BlockValueGUI__ShowsNameAndValues() {
        new TeamBuilder().withBlocks(XMaterial.DIAMOND_BLOCK, 7).build();
        TestTeam testTeam = new TeamBuilder().withBlocks(XMaterial.DIAMOND_BLOCK, 4).build();

        ItemStack itemStack = openInventory(testTeam).getItem(12);

        assertEquals(StringUtils.color("&b&lDiamond Block"), itemStack.getItemMeta().getDisplayName());
        assertEquals(StringUtils.color(Arrays.asList("&9Value: &710.0", "&9Team Value: &740.0 (4)")), itemStack.getItemMeta().getLore());
    }

    @Test
    public void BlockValueGUI__OnlyShowsItemsOnCurrentPage() {
        TestPlugin.getInstance().getBlockValues().blockValues = ImmutableMap.of(
                XMaterial.STONE, new BlockValues.ValuableBlock(1, "First Page", 1, 20),
                XMaterial.DIRT, new BlockValues.ValuableBlock(1, "Second Page", 2, 21)
        );

        Inventory inventory = openInventory(new TeamBuilder().build());

        assertLayout(Collections.singletonMap(20, Material.STONE), inventory);
    }

    private Inventory openInventory(TestTeam testTeam) {
        Inventory inventory = new BlockValueGUI<TestTeam, User>(testTeam, null, TestPlugin.getInstance()).getInventory();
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
