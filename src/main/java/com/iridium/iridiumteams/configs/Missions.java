package com.iridium.iridiumteams.configs;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XSound;
import com.cryptomorin.xseries.reflection.XReflection;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.ImmutableMap;
import com.iridium.iridiumcore.Item;
import com.iridium.iridiumteams.Reward;
import com.iridium.iridiumteams.missions.Mission;
import com.iridium.iridiumteams.missions.MissionData;
import com.iridium.iridiumteams.missions.MissionType;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Missions {
    private static final String[] ONCE_LEVEL_NAMES = {"I", "II", "III"};
    private static final int[] ONCE_MONEY = {1000, 5000, 25000};
    private static final int[] ONCE_EXPERIENCE = {10, 25, 50};

    public Map<String, Mission> missions;

    public List<Integer> dailySlots = Arrays.asList(10, 12, 14, 16);
    public Map<String, List<String>> customMaterialLists = ImmutableMap.<String, List<String>>builder()
            .put("LOGS", Arrays.asList(
                    "OAK_LOG",
                    "BIRCH_LOG",
                    "SPRUCE_LOG",
                    "DARK_OAK_LOG",
                    "ACACIA_LOG",
                    "JUNGLE_LOG",
                    "MANGROVE_LOG",
                    "CHERRY_LOG",
                    "PALE_OAK_LOG",
                    "CRIMSON_STEM",
                    "WARPED_STEM"
            ))
            .put("STONES", Arrays.asList("STONE", "COBBLESTONE"))
            .put("COAL_ORES", Arrays.asList("COAL_ORE", "DEEPSLATE_COAL_ORE"))
            .put("IRON_ORES", Arrays.asList("IRON_ORE", "DEEPSLATE_IRON_ORE"))
            .put("GOLD_ORES", Arrays.asList("GOLD_ORE", "DEEPSLATE_GOLD_ORE", "NETHER_GOLD_ORE"))
            .put("DIAMOND_ORES", Arrays.asList("DIAMOND_ORE", "DEEPSLATE_DIAMOND_ORE"))
            .build();

    public Missions() {
        this("&c");
    }

    public Missions(String color) {
        missions = ImmutableMap.<String, Mission>builder()

                .put("farmer", new Mission(ImmutableMap.<Integer, MissionData>builder()
                        .put(1, withCompletedItem(new MissionData(new Item(XMaterial.SUGAR_CANE, 1, color + "&lFarmer",
                                Arrays.asList(
                                        "&7Complete Island Missions to gain rewards",
                                        "&7Which can be used to purchase Island Upgrades",
                                        "",
                                        color + "[!] &7Must be level 1 to complete this mission",
                                        "",
                                        color + "&lObjectives:",
                                        color + "&l* &7Grow 10 Sugarcane: %progress_1%/10",
                                        color + "&l* &7Grow 10 Wheat: %progress_2%/10",
                                        color + "&l* &7Grow 10 Carrots: %progress_3%/10",
                                        "",
                                        color + "&lRewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000",
                                        "",
                                        color + "&l * &7Time Remaining: " + color + "%timeremaining_hours% hours %timeremaining_minutes% minutes and %timeremaining_seconds% seconds"
                                )
                        ), Arrays.asList("GROW:SUGAR_CANE:10", "GROW:WHEAT:10", "GROW:CARROTS:10"), 1, new Reward(new Item(XMaterial.DIAMOND, 1, color + "&lFarmer Reward",
                                Arrays.asList(
                                        color + "&l Rewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000"
                                )), Collections.emptyList(), 1000, new HashMap<>(), 0, 10, XSound.ENTITY_PLAYER_LEVELUP),
                                "%prefix% &7Farmer mission Completed!\n" +
                                        color + "&l* &7+3 Island Experience\n" +
                                        color + "&l* &7+5 Island Crystals\n" +
                                        color + "&l* &7+1000 Money\n" +
                                        "&7/is rewards to redeem rewards"
                        ))).build(), MissionType.DAILY))

                .put("hunter", new Mission(ImmutableMap.<Integer, MissionData>builder()
                        .put(1, withCompletedItem(new MissionData(new Item(XMaterial.BONE, 1, color + "&lHunter",
                                Arrays.asList(
                                        "&7Complete Island Missions to gain rewards",
                                        "&7Which can be used to purchase Island Upgrades",
                                        "",
                                        color + "[!] &7Must be level 1 to complete this mission",
                                        "",
                                        color + "&lObjectives:",
                                        color + "&l* &7Kill 10 Zombies: %progress_1%/10",
                                        color + "&l* &7Kill 10 Skeletons: %progress_2%/10",
                                        color + "&l* &7Kill 10 Creepers: %progress_3%/10",
                                        "",
                                        color + "&lRewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000",
                                        "",
                                        color + "&l * &7Time Remaining: " + color + "%timeremaining_hours% hours %timeremaining_minutes% minutes and %timeremaining_seconds% seconds"
                                )
                        ), Arrays.asList("KILL:ZOMBIE:10", "KILL:SKELETON:10", "KILL:CREEPER:10"), 1, new Reward(new Item(XMaterial.DIAMOND, 1, color + "&lHunter Reward",
                                Arrays.asList(
                                        color + "&l Rewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000"
                                )), Collections.emptyList(), 1000, new HashMap<>(), 0, 10, XSound.ENTITY_PLAYER_LEVELUP),
                                "%prefix% &7Hunter mission Completed!\n" +
                                        color + "&l* &7+3 Island Experience\n" +
                                        color + "&l* &7+5 Island Crystals\n" +
                                        color + "&l* &7+1000 Money\n" +
                                        "&7/is rewards to redeem rewards"
                        ))).build(), MissionType.DAILY))

                .put("baker", new Mission(ImmutableMap.<Integer, MissionData>builder()
                        .put(1, withCompletedItem(new MissionData(new Item(XMaterial.BREAD, 1, color + "&lBaker",
                                Arrays.asList(
                                        "&7Complete Island Missions to gain rewards",
                                        "&7Which can be used to purchase Island Upgrades",
                                        "",
                                        color + "[!] &7Must be level 1 to complete this mission",
                                        "",
                                        color + "&lObjectives:",
                                        color + "&l* &7Bake 64 Bread: %progress_1%/64",
                                        "",
                                        color + "&lRewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000",
                                        "",
                                        color + "&l * &7Time Remaining: " + color + "%timeremaining_hours% hours %timeremaining_minutes% minutes and %timeremaining_seconds% seconds"
                                )
                        ), Collections.singletonList("CRAFT:BREAD:64"), 1, new Reward(new Item(XMaterial.DIAMOND, 1, color + "&lBaker Reward",
                                Arrays.asList(
                                        color + "&l Rewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000"
                                )), Collections.emptyList(), 1000, new HashMap<>(), 0, 10, XSound.ENTITY_PLAYER_LEVELUP),
                                "%prefix% &7Baker mission Completed!\n" +
                                        color + "&l* &7+3 Island Experience\n" +
                                        color + "&l* &7+5 Island Crystals\n" +
                                        color + "&l* &7+1000 Money\n" +
                                        "&7/is rewards to redeem rewards"
                        ))).build(), MissionType.DAILY))

                .put("miner", new Mission(ImmutableMap.<Integer, MissionData>builder()
                        .put(1, withCompletedItem(new MissionData(new Item(XMaterial.GOLD_ORE, 1, color + "&lMiner",
                                Arrays.asList(
                                        "&7Complete Island Missions to gain rewards",
                                        "&7Which can be used to purchase Island Upgrades",
                                        "",
                                        color + "[!] &7Must be level 1 to complete this mission",
                                        "",
                                        color + "&lObjectives:",
                                        color + "&l* &7Mine 15 Iron Ores: %progress_1%/15",
                                        color + "&l* &7Mine 30 Coal Ores: %progress_2%/30",
                                        color + "&l* &7Mine 1 Diamond Ore: %progress_3%/1",
                                        "",
                                        color + "&lRewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000",
                                        "",
                                        color + "&l * &7Time Remaining: " + color + "%timeremaining_hours% hours %timeremaining_minutes% minutes and %timeremaining_seconds% seconds"
                                )
                        ), Arrays.asList("MINE:IRON_ORE:15", "MINE:COAL_ORE:30", "MINE:DIAMOND_ORE:1"), 1, new Reward(new Item(XMaterial.DIAMOND, 1, color + "&lMiner Reward",
                                Arrays.asList(
                                        color + "&l Rewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000"
                                )), Collections.emptyList(), 1000, new HashMap<>(), 0, 10, XSound.ENTITY_PLAYER_LEVELUP),
                                "%prefix% &7Miner mission Completed!\n" +
                                        color + "&l* &7+3 Island Experience\n" +
                                        color + "&l* &7+5 Island Crystals\n" +
                                        color + "&l* &7+1000 Money\n" +
                                        "&7/is rewards to redeem rewards"
                        ))).build(), MissionType.DAILY))

                .put("fisherman", new Mission(ImmutableMap.<Integer, MissionData>builder()
                        .put(1, withCompletedItem(new MissionData(new Item(XMaterial.FISHING_ROD, 1, color + "&lFisherman",
                                Arrays.asList(
                                        "&7Complete Island Missions to gain rewards",
                                        "&7Which can be used to purchase Island Upgrades",
                                        "",
                                        color + "[!] &7Must be level 1 to complete this mission",
                                        "",
                                        color + "&lObjectives:",
                                        color + "&l* &7Catch 10 Fish: %progress_1%/10",
                                        "",
                                        color + "&lRewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000",
                                        "",
                                        color + "&l * &7Time Remaining: " + color + "%timeremaining_hours% hours %timeremaining_minutes% minutes and %timeremaining_seconds% seconds"
                                )
                        ), Collections.singletonList("FISH:ANY:10"), 1, new Reward(new Item(XMaterial.DIAMOND, 1, color + "&lFisherman Reward",
                                Arrays.asList(
                                        color + "&l Rewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000"
                                )), Collections.emptyList(), 1000, new HashMap<>(), 0, 10, XSound.ENTITY_PLAYER_LEVELUP),
                                "%prefix% &7Fisherman mission Completed!\n" +
                                        color + "&l* &7+3 Island Experience\n" +
                                        color + "&l* &7+5 Island Crystals\n" +
                                        color + "&l* &7+1000 Money\n" +
                                        "&7/is rewards to redeem rewards"
                        ))).build(), MissionType.DAILY))

                .put("blacksmith", new Mission(ImmutableMap.<Integer, MissionData>builder()
                        .put(1, withCompletedItem(new MissionData(new Item(XMaterial.IRON_INGOT, 1, color + "&lBlacksmith",
                                Arrays.asList(
                                        "&7Complete Island Missions to gain rewards",
                                        "&7Which can be used to purchase Island Upgrades",
                                        "",
                                        color + "[!] &7Must be level 1 to complete this mission",
                                        "",
                                        color + "&lObjectives:",
                                        color + "&l* &7Smelt 30 Iron Ores: %progress_1%/30",
                                        color + "&l* &7Smelt 15 Gold Ores: %progress_2%/15",
                                        "",
                                        color + "&lRewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000",
                                        "",
                                        color + "&l * &7Time Remaining: " + color + "%timeremaining_hours% hours %timeremaining_minutes% minutes and %timeremaining_seconds% seconds"
                                )), Arrays.asList("SMELT:" + (XReflection.supports(1, 17) ? XMaterial.RAW_IRON.name() : XMaterial.IRON_ORE.name()) + ":30", "SMELT:" + (XReflection.supports(1, 17) ? XMaterial.RAW_GOLD.name() : XMaterial.GOLD_ORE.name()) + ":15"), 1, new Reward(new Item(XMaterial.DIAMOND, 1, color + "&lBlacksmith Reward",
                                Arrays.asList(
                                        color + "&l Rewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000"
                                )), Collections.emptyList(), 1000, new HashMap<>(), 0, 10, XSound.ENTITY_PLAYER_LEVELUP),
                                "%prefix% &7Blacksmith mission Completed!\n" +
                                        color + "&l* &7+3 Island Experience\n" +
                                        color + "&l* &7+5 Island Crystals\n" +
                                        color + "&l* &7+1000 Money\n" +
                                        "&7/is rewards to redeem rewards"
                        ))).build(), MissionType.DAILY))

                .put("brewer", new Mission(ImmutableMap.<Integer, MissionData>builder()
                        .put(1, withCompletedItem(new MissionData(new Item(XMaterial.POTION, 1, color + "&lPotion Brewer",
                                Arrays.asList(
                                        "&7Complete Island Missions to gain rewards",
                                        "&7Which can be used to purchase Island Upgrades",
                                        "",
                                        color + "[!] &7Must be level 1 to complete this mission",
                                        "",
                                        color + "&lObjectives:",
                                        color + "&l* &7Brew 3 Speed II Potions: %progress_1%/3",
                                        color + "&l* &7Brew 3 Strength II Potions: %progress_2%/3",
                                        "",
                                        color + "&lRewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000",
                                        "",
                                        color + "&l * &7Time Remaining: " + color + "%timeremaining_hours% hours %timeremaining_minutes% minutes and %timeremaining_seconds% seconds"
                                )
                        ), Arrays.asList("BREW:SPEED:2:3", "BREW:STRENGTH:2:3"), 1, new Reward(new Item(XMaterial.DIAMOND, 1, color + "&lPotionBrewer Reward",
                                Arrays.asList(
                                        color + "&l Rewards",
                                        color + "&l* &75 Island Crystals",
                                        color + "&l* &7$1000"
                                )), Collections.emptyList(), 1000, new HashMap<>(), 0, 10, XSound.ENTITY_PLAYER_LEVELUP),
                                "%prefix% &7Potion Brewer mission Completed!\n" +
                                        color + "&l* &7+3 Island Experience\n" +
                                        color + "&l* &7+5 Island Crystals\n" +
                                        color + "&l* &7+1000 Money\n" +
                                        "&7/is rewards to redeem rewards"
                        ))).build(), MissionType.DAILY))

                .put("mine_oak", createOnceMission(color, XMaterial.OAK_LOG, "Lumberjack", 1, 10, ImmutableMap.of("MINE:LOGS", "Mine %s Logs"), 10, 100, 1000))
                .put("stone_age", createOnceMission(color, XMaterial.STONE, "Stone Age", 1, 11, ImmutableMap.of("MINE:STONES", "Mine %s Stone or Cobblestone"), 100, 1000, 10000))
                .put("coal_miner", createOnceMission(color, XMaterial.COAL_ORE, "Coal Miner", 1, 12, ImmutableMap.of("MINE:COAL_ORES", "Mine %s Coal Ore"), 25, 250, 1000))
                .put("iron_miner", createOnceMission(color, XMaterial.IRON_ORE, "Iron Miner", 1, 13, ImmutableMap.of("MINE:IRON_ORES", "Mine %s Iron Ore"), 25, 250, 1000))
                .put("gold_miner", createOnceMission(color, XMaterial.GOLD_ORE, "Gold Miner", 1, 14, ImmutableMap.of("MINE:GOLD_ORES", "Mine %s Gold Ore"), 10, 100, 500))
                .put("diamond_miner", createOnceMission(color, XMaterial.DIAMOND_ORE, "Diamond Miner", 1, 15, ImmutableMap.of("MINE:DIAMOND_ORES", "Mine %s Diamond Ore"), 5, 50, 250))
                .put("obsidian_miner", createOnceMission(color, XMaterial.OBSIDIAN, "Obsidian Miner", 1, 16, ImmutableMap.of("MINE:OBSIDIAN", "Mine %s Obsidian"), 10, 100, 500))

                .put("wheat_farmer", createOnceMission(color, XMaterial.WHEAT, "Wheat Farmer", 2, 10, ImmutableMap.of("GROW:WHEAT", "Grow %s Wheat"), 50, 500, 2500))
                .put("root_vegetables", createOnceMission(color, XMaterial.CARROT, "Root Vegetables", 2, 11, ImmutableMap.of("GROW:CARROTS", "Grow %s Carrots", "GROW:POTATOES", "Grow %s Potatoes"), 50, 500, 2500))
                .put("sugar_rush", createOnceMission(color, XMaterial.SUGAR_CANE, "Sugar Rush", 2, 12, ImmutableMap.of("GROW:SUGAR_CANE", "Grow %s Sugar Cane"), 50, 500, 2500))
                .put("cactus_farmer", createOnceMission(color, XMaterial.CACTUS, "Cactus Farmer", 2, 13, ImmutableMap.of("GROW:CACTUS", "Grow %s Cactus"), 50, 500, 2500))
                .put("melon_farmer", createOnceMission(color, XMaterial.MELON, "Melon Farmer", 2, 14, ImmutableMap.of("GROW:MELON", "Grow %s Melons", "GROW:PUMPKIN", "Grow %s Pumpkins"), 25, 250, 1000))
                .put("nether_farmer", createOnceMission(color, XMaterial.NETHER_WART, "Nether Farmer", 2, 15, ImmutableMap.of("GROW:NETHER_WART", "Grow %s Nether Wart"), 25, 250, 1000))
                .put("angler", createOnceMission(color, XMaterial.FISHING_ROD, "Angler", 2, 16, ImmutableMap.of("FISH:ANY", "Fish %s Items"), 10, 100, 500))

                .put("monster_hunter", createOnceMission(color, XMaterial.IRON_SWORD, "Monster Hunter", 3, 10, ImmutableMap.of("KILL:ANY", "Kill %s Mobs"), 50, 500, 5000))
                .put("zombie_slayer", createOnceMission(color, XMaterial.ROTTEN_FLESH, "Zombie Slayer", 3, 11, ImmutableMap.of("KILL:ZOMBIE", "Kill %s Zombies"), 25, 250, 1000))
                .put("bone_collector", createOnceMission(color, XMaterial.BONE, "Bone Collector", 3, 12, ImmutableMap.of("KILL:SKELETON", "Kill %s Skeletons"), 25, 250, 1000))
                .put("arachnophobia", createOnceMission(color, XMaterial.STRING, "Arachnophobia", 3, 13, ImmutableMap.of("KILL:SPIDER", "Kill %s Spiders"), 25, 250, 1000))
                .put("creeper_hunter", createOnceMission(color, XMaterial.GUNPOWDER, "Creeper Hunter", 3, 14, ImmutableMap.of("KILL:CREEPER", "Kill %s Creepers"), 10, 100, 500))
                .put("ender_hunter", createOnceMission(color, XMaterial.ENDER_PEARL, "Ender Hunter", 3, 15, ImmutableMap.of("KILL:ENDERMAN", "Kill %s Endermen"), 10, 100, 500))
                .put("piglin_hunter", createOnceMission(color, XMaterial.GOLD_NUGGET, "Piglin Hunter", 3, 16, ImmutableMap.of("KILL:" + (XReflection.supports(1, 16) ? "ZOMBIFIED_PIGLIN" : "PIG_ZOMBIE"), "Kill %s Zombified Piglins"), 10, 100, 500))

                .put("bread_baker", createOnceMission(color, XMaterial.BREAD, "Bread Baker", 4, 10, ImmutableMap.of("CRAFT:BREAD", "Craft %s Bread"), 16, 128, 1024))
                .put("feast", createOnceMission(color, XMaterial.CAKE, "Feast", 4, 11, ImmutableMap.of("CRAFT:CAKE", "Craft %s Cakes", "CRAFT:PUMPKIN_PIE", "Craft %s Pumpkin Pies"), 1, 16, 64))
                .put("smelter", createOnceMission(color, XMaterial.FURNACE, "Smelter", 4, 12, ImmutableMap.of("SMELT:ANY", "Smelt %s Items"), 64, 640, 5000))
                .put("enchanter", createOnceMission(color, XMaterial.ENCHANTING_TABLE, "Enchanter", 4, 13, ImmutableMap.of("ENCHANT:ANY", "Enchant %s Items"), 5, 50, 250))
                .put("potion_master", createOnceMission(color, XMaterial.BREWING_STAND, "Potion Master", 4, 14, ImmutableMap.of("BREW:ANY", "Brew %s Potions"), 3, 30, 150))
                .put("golden_touch", createOnceMission(color, XMaterial.GOLDEN_APPLE, "Golden Touch", 4, 15, ImmutableMap.of("CRAFT:GOLDEN_APPLE", "Craft %s Golden Apples"), 1, 16, 64))
                .put("ender_storage", createOnceMission(color, XMaterial.ENDER_CHEST, "Ender Storage", 4, 16, ImmutableMap.of("CRAFT:ENDER_CHEST", "Craft %s Ender Chest"), 1))
                .build();
    }

    protected static MissionData withCompletedItem(MissionData missionData) {
        return new MissionData(
                missionData.getItem(), missionData.getMissions(), missionData.getMinLevel(), missionData.getReward(), missionData.getMessage(),
                missionData.getMissionDependencies(), missionData.getPage(), createCompletedItem(missionData.getItem())
        );
    }

    private static Item createCompletedItem(Item item) {
        Item completedItem = new Item(item.material, item.amount, item.displayName + " &a(Completed)", Collections.emptyList());
        completedItem.glow = true;
        return completedItem;
    }

    private static Mission createOnceMission(String color, XMaterial icon, String name, int page, int slot, Map<String, String> objectives, int... amounts) {
        ImmutableMap.Builder<Integer, MissionData> levels = ImmutableMap.builder();
        for (int i = 0; i < amounts.length; i++) {
            String displayName = amounts.length == 1 ? name : name + " " + ONCE_LEVEL_NAMES[i];
            int tier = ONCE_MONEY.length - amounts.length + i;
            MissionData level = createOnceMissionLevel(color, icon, displayName, page, slot, objectives, amounts[i], tier);
            // Earlier levels are replaced by the next level as soon as they are completed
            boolean finalLevel = i == amounts.length - 1;
            levels.put(i + 1, finalLevel ? withCompletedItem(level) : level);
        }
        return new Mission(levels.build(), MissionType.ONCE);
    }

    private static MissionData createOnceMissionLevel(String color, XMaterial icon, String displayName, int page, int slot, Map<String, String> objectives, int amount, int tier) {
        List<String> rewardLore = Arrays.asList(
                color + "&l* &7$" + formatNumber(ONCE_MONEY[tier]),
                color + "&l* &7" + ONCE_EXPERIENCE[tier] + " Island Experience"
        );

        List<String> lore = new ArrayList<>(Arrays.asList(
                "&7Complete Island Missions to gain rewards",
                "&7Which can be used to purchase Island Upgrades",
                "",
                color + "&lObjectives:"
        ));
        List<String> missions = new ArrayList<>();
        for (Map.Entry<String, String> objective : objectives.entrySet()) {
            missions.add(objective.getKey() + ":" + amount);
            lore.add(color + "&l* &7" + String.format(objective.getValue(), formatNumber(amount)) + ": %progress_" + missions.size() + "%/" + amount);
        }
        lore.add("");
        lore.add(color + "&lRewards");
        lore.addAll(rewardLore);

        Reward reward = new Reward(
                new Item(XMaterial.DIAMOND, 1, color + "&l" + displayName + " Reward", rewardLore),
                Collections.emptyList(), ONCE_MONEY[tier], new HashMap<>(), 0, ONCE_EXPERIENCE[tier], XSound.ENTITY_PLAYER_LEVELUP
        );
        String message = "%prefix% &7" + displayName + " mission Completed!\n" + String.join("\n", rewardLore) + "\n&7/is rewards to redeem rewards";
        return new MissionData(new Item(icon, slot, 1, color + "&l" + displayName, lore), missions, 1, reward, message, new ArrayList<>(), page);
    }

    private static String formatNumber(int number) {
        return String.format(Locale.US, "%,d", number);
    }
}
