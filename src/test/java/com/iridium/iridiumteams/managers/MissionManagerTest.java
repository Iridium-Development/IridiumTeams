package com.iridium.iridiumteams.managers;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.cryptomorin.xseries.XMaterial;
import com.google.common.collect.ImmutableMap;
import com.iridium.iridiumcore.Item;
import com.iridium.iridiumcore.Persist;
import com.iridium.iridiumcore.utils.StringUtils;
import com.iridium.iridiumteams.TeamBuilder;
import com.iridium.iridiumteams.UserBuilder;
import com.iridium.iridiumteams.database.TeamMission;
import com.iridium.iridiumteams.missions.Mission;
import com.iridium.iridiumteams.missions.MissionData;
import com.iridium.iridiumteams.missions.MissionType;
import com.iridium.testplugin.TestPlugin;
import com.iridium.testplugin.TestTeam;
import com.iridium.testplugin.managers.TeamManager;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MissionManagerTest {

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
    public void handleMissionUpdate__DoesntIncrementsValue__DependencyNotComplete() {
        TestTeam testTeam = new TeamBuilder().build();
        TestPlugin.getInstance().getMissions().missions.get("mine_oak").getMissionData().get(1).getMissionDependencies().add(new MissionData.MissionDependency("test", 1));
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "mine_oak");
        World world = serverMock.createWorld(new WorldCreator("world"));
        TestPlugin.getInstance().getConfiguration().whitelistedWorlds = List.of("world");
        assertEquals(0, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());

        TestPlugin.getInstance().getMissionManager().handleMissionUpdate(testTeam, world, "MINE", "OAK_LOG", 1);

        assertEquals(0, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
    }

    @Test
    public void handleMissionUpdate__IncrementsValues() {
        TestTeam testTeam = new TeamBuilder().build();
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "mine_oak");
        World world = serverMock.createWorld(new WorldCreator("world"));
        TestPlugin.getInstance().getConfiguration().whitelistedWorlds = List.of("world");
        assertEquals(0, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
        TestPlugin.getInstance().getMissionManager().handleMissionUpdate(testTeam, world, "MINE", "OAK_LOG", 1);
        assertEquals(1, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
    }

    @Test
    public void handleMissionUpdate__CompletesMission() {
        TestTeam testTeam = new TeamBuilder().build();
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(testTeam).build();
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "mine_oak");
        World world = serverMock.createWorld(new WorldCreator("world"));
        TestPlugin.getInstance().getConfiguration().whitelistedWorlds = List.of("world");
        assertEquals(0, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
        TestPlugin.getInstance().getMissionManager().handleMissionUpdate(testTeam, world, "MINE", "OAK_LOG", 100);
        assertEquals(0, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
        assertEquals(2, teamMission.getMissionLevel());
        playerMock.assertSoundHeard(Sound.ENTITY_PLAYER_LEVELUP);
        playerMock.assertSaid(StringUtils.color(
                """
                        %prefix% &7Mission Completed!
                        &c&l* &7+3 Island Experience
                        &c&l* &7+5 Island Crystals
                        &c&l* &7+1000 Money
                        &7/is rewards to redeem rewards"""
                        .replace("%prefix%", TestPlugin.getInstance().getConfiguration().prefix)
        ));
        playerMock.assertNoMoreSaid();
        assertEquals(1, TestPlugin.getInstance().getTeamManager().getTeamRewards(testTeam).size());
    }

    @Test
    public void handleMissionUpdate__MissionAlreadyCompleted() {
        TestTeam testTeam = new TeamBuilder().build();
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(testTeam).build();
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "mine_oak");
        World world = serverMock.createWorld(new WorldCreator("world"));
        TestPlugin.getInstance().getConfiguration().whitelistedWorlds = List.of("world");
        TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).setProgress(10);
        TestPlugin.getInstance().getMissionManager().handleMissionUpdate(testTeam, world, "MINE", "OAK_LOG", 100);
        assertEquals(10, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
        playerMock.assertNoMoreSaid();
    }

    @Test
    public void handleMissionUpdate_ShouldNotIncrementValue_WhenMissionIsNotInWhitelistedWorld() {
        TestTeam testTeam = new TeamBuilder().build();
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "mine_oak");
        World world = serverMock.createWorld(new WorldCreator("world"));
        TestPlugin.getInstance().getConfiguration().whitelistedWorlds = List.of("differentWorld");
        TestPlugin.getInstance().getMissionManager().handleMissionUpdate(testTeam, world, "MINE", "OAK_LOG", 1);
        assertEquals(0, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
    }

    @Test
    public void handleMissionUpdate_ShouldIncrementValue_WhenWhitelistedWorldIsEmpty() {
        TestTeam testTeam = new TeamBuilder().build();
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "mine_oak");
        World world = serverMock.createWorld(new WorldCreator("world"));
        TestPlugin.getInstance().getConfiguration().whitelistedWorlds = Collections.emptyList();
        TestPlugin.getInstance().getMissionManager().handleMissionUpdate(testTeam, world, "MINE", "OAK_LOG", 1);
        assertEquals(1, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
    }

    @Test
    public void handleMissionUpdate_ShouldIncrementValue_WhenMissionIsInWhitelistedWorld() {
        TestTeam testTeam = new TeamBuilder().build();
        TeamMission teamMission = TestPlugin.getInstance().getTeamManager().getTeamMission(testTeam, "mine_oak");
        World world = serverMock.createWorld(new WorldCreator("world"));
        TestPlugin.getInstance().getConfiguration().whitelistedWorlds = List.of("world");
        TestPlugin.getInstance().getMissionManager().handleMissionUpdate(testTeam, world, "MINE", "OAK_LOG", 1);
        assertEquals(1, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMission, 0).getProgress());
    }

    @Test
    public void generateMissionData__CreatesEveryTypeAndPage() {
        TestTeam testTeam = new TeamBuilder().build();
        TestPlugin.getInstance().getMissions().missions = ImmutableMap.of(
                "once", mission(MissionType.ONCE, 0, 1),
                "secondPage", mission(MissionType.ONCE, 0, 2),
                "daily", mission(MissionType.DAILY, null, 1),
                "weekly", mission(MissionType.WEEKLY, null, 1),
                "infinite", mission(MissionType.INFINITE, 0, 1)
        );

        TestPlugin.getInstance().getMissionManager().generateMissionData(testTeam);

        assertEquals(Set.of("once", "secondPage", "daily", "weekly", "infinite"), getMissionNames(testTeam));
    }

    @Test
    public void generateMissionData__OnlyFillsDailySlots() {
        TestTeam testTeam = new TeamBuilder().build();

        TestPlugin.getInstance().getMissionManager().generateMissionData(testTeam, MissionType.DAILY);
        Set<String> missions = getMissionNames(testTeam);
        TestPlugin.getInstance().getMissionManager().generateMissionData(testTeam, MissionType.DAILY);

        assertEquals(TestPlugin.getInstance().getMissions().dailySlots.size(), missions.size());
        assertEquals(missions, getMissionNames(testTeam));
    }

    @Test
    public void generateMissionData__ReplacesExpiredMissions() {
        TestTeam testTeam = new TeamBuilder().build();
        TestPlugin.getInstance().getMissions().missions = ImmutableMap.of("daily", mission(MissionType.DAILY, 0, 1));
        TeamMission expiredMission = new TeamMission(testTeam, "daily", LocalDateTime.now().minusHours(1));
        TeamManager.teamMissions.add(expiredMission);
        TestPlugin.getInstance().getTeamManager().getTeamMissionData(expiredMission, 0).setProgress(5);

        TestPlugin.getInstance().getMissionManager().generateMissionData(testTeam, MissionType.DAILY);

        List<TeamMission> teamMissions = TestPlugin.getInstance().getTeamManager().getTeamMissions(testTeam);
        assertEquals(1, teamMissions.size());
        assertFalse(teamMissions.get(0).hasExpired());
        assertEquals(0, TestPlugin.getInstance().getTeamManager().getTeamMissionData(teamMissions.get(0), 0).getProgress());
    }

    @Test
    public void missionData__PageDefaultsToFirst__WhenMissingFromConfig() {
        Persist persist = new Persist(Persist.PersistType.YAML, TestPlugin.getInstance());

        assertEquals(1, persist.load(MissionData.class, "minLevel: 1").getPage());
        assertEquals(2, persist.load(MissionData.class, "page: 2").getPage());
    }

    private Set<String> getMissionNames(TestTeam testTeam) {
        return TestPlugin.getInstance().getTeamManager().getTeamMissions(testTeam).stream()
                .map(TeamMission::getMissionName)
                .collect(Collectors.toSet());
    }

    private Mission mission(MissionType missionType, Integer slot, int page) {
        Item item = new Item(XMaterial.STONE, 1, "Mission", Collections.emptyList());
        item.slot = slot;
        MissionData missionData = new MissionData(item, Collections.singletonList("MINE:STONE:10"), 1, null, "", Collections.emptyList(), page);
        return new Mission(ImmutableMap.of(1, missionData), missionType);
    }
}
