package com.iridium.iridiumteams.commands;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.iridium.iridiumcore.utils.StringUtils;
import com.iridium.iridiumteams.TeamBuilder;
import com.iridium.iridiumteams.UserBuilder;
import com.iridium.iridiumteams.configs.TeamLogs;
import com.iridium.iridiumteams.database.TeamLog;
import com.iridium.testplugin.TestPlugin;
import com.iridium.testplugin.TestTeam;
import com.iridium.testplugin.managers.TeamManager;
import net.md_5.bungee.api.chat.TextComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.format.DateTimeFormatter;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogsCommandTest {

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
    public void executeLogsCommand__NoTeam() {
        PlayerMock playerMock = new UserBuilder(serverMock).build();

        serverMock.dispatchCommand(playerMock, "test logs");

        playerMock.assertSaid(StringUtils.color(TestPlugin.getInstance().getMessages().dontHaveTeam
                .replace("%prefix%", TestPlugin.getInstance().getConfiguration().prefix)
        ));
        playerMock.assertNoMoreSaid();
    }

    @Test
    public void executeLogsCommand__NoLogs() {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(new TeamBuilder().build()).build();

        runLogsCommand(playerMock, "test logs");

        assertLogsSaid(playerMock, 1, 1);
    }

    @Test
    public void executeLogsCommand__ReplacesUserNames() {
        PlayerMock inviter = new UserBuilder(serverMock, "Inviter").build();
        PlayerMock invited = new UserBuilder(serverMock, "Invited").build();
        TestTeam testTeam = new TeamBuilder().withLog("%user% invited %otherUser%", inviter.getUniqueId(), invited.getUniqueId()).build();
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(testTeam).build();

        runLogsCommand(playerMock, "test logs");

        assertLogsSaid(playerMock, 1, 1, "Inviter invited Invited");
    }

    @Test
    public void executeLogsCommand__OnlyShowsOwnTeam() {
        new TeamBuilder().withLog("Other team", null, null).build();
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(teamWithLogs(1)).build();

        runLogsCommand(playerMock, "test logs");

        assertLogsSaid(playerMock, 1, 1, "Log 1");
    }

    @Test
    public void executeLogsCommand__FirstPageByDefault() {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(teamWithLogs(10)).build();

        runLogsCommand(playerMock, "test logs");

        assertLogsSaid(playerMock, 1, 2, "Log 1", "Log 2", "Log 3", "Log 4", "Log 5", "Log 6", "Log 7", "Log 8");
    }

    @Test
    public void executeLogsCommand__SpecificPage() {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(teamWithLogs(10)).build();

        runLogsCommand(playerMock, "test logs 2");

        assertLogsSaid(playerMock, 2, 2, "Log 9", "Log 10");
    }

    @Test
    public void executeLogsCommand__PageTooHigh__ShowsLastPage() {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(teamWithLogs(10)).build();

        runLogsCommand(playerMock, "test logs 50");

        assertLogsSaid(playerMock, 2, 2, "Log 9", "Log 10");
    }

    @Test
    public void executeLogsCommand__PageTooLow__ShowsFirstPage() {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(teamWithLogs(1)).build();

        runLogsCommand(playerMock, "test logs 0");

        assertLogsSaid(playerMock, 1, 1, "Log 1");
    }

    @Test
    public void executeLogsCommand__InvalidPage__ShowsFirstPage() {
        PlayerMock playerMock = new UserBuilder(serverMock).withTeam(teamWithLogs(1)).build();

        runLogsCommand(playerMock, "test logs abc");

        assertLogsSaid(playerMock, 1, 1, "Log 1");
    }

    @Test
    public void tabCompleteLogsCommand() {
        PlayerMock playerMock = new UserBuilder(serverMock).build();

        assertEquals(Collections.emptyList(), serverMock.getCommandTabComplete(playerMock, "test logs "));
    }

    private TestTeam teamWithLogs(int amount) {
        TeamBuilder teamBuilder = new TeamBuilder();
        for (int i = 1; i <= amount; i++) {
            teamBuilder.withLog("Log " + i, null, null);
        }
        return teamBuilder.build();
    }

    private void runLogsCommand(PlayerMock playerMock, String command) {
        serverMock.dispatchCommand(playerMock, command);
        serverMock.getScheduler().performTicks(2);
    }

    private void assertLogsSaid(PlayerMock playerMock, int page, int maxPage, String... descriptions) {
        TeamLogs teamLogs = TestPlugin.getInstance().getTeamLogs();
        String date = TeamManager.teamLogs.stream().findFirst().map(TeamLog::getTime)
                .map(time -> time.format(DateTimeFormatter.ofPattern(teamLogs.teamLogDateTimeFormat))).orElse("");

        playerMock.assertSaid(StringUtils.color(StringUtils.getCenteredMessage(teamLogs.teamLogHeader, teamLogs.teamLogFiller)));
        for (String description : descriptions) {
            playerMock.assertSaid(StringUtils.color(teamLogs.teamLogMessage
                    .replace("%date%", date)
                    .replace("%description%", description)
            ));
        }
        assertComponentSaid(playerMock, teamLogs.teamLogPreviousPage);
        assertComponentSaid(playerMock, teamLogs.teamLogFooter
                .replace("%page%", String.valueOf(page))
                .replace("%max_page%", String.valueOf(maxPage))
        );
        assertComponentSaid(playerMock, teamLogs.teamLogNextPage);
        playerMock.assertNoMoreSaid();
    }

    // MockBukkit sends every component as its own message
    private void assertComponentSaid(PlayerMock playerMock, String text) {
        playerMock.assertSaid(new TextComponent(StringUtils.color(text)).toLegacyText());
    }

}
