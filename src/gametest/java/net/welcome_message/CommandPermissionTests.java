package net.welcome_message;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;

public final class CommandPermissionTests {
    @GameTest
    public void restrictedCommands(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        var server = helper.getLevel().getServer();
        helper.runBeforeTestEnd(() -> server.getPlayerList().remove(player));
        CommandSourceStack playerSource = player.createCommandSourceStack();
        CommandSourceStack noPermissions = playerSource.withPermission(PermissionSet.NO_PERMISSIONS);
        CommandSourceStack moderator = playerSource.withPermission(LevelBasedPermissionSet.MODERATOR);
        CommandSourceStack gamemaster = playerSource.withPermission(LevelBasedPermissionSet.GAMEMASTER);
        for (String subcommand : List.of("reload", "preview")) {
            String command = "welcomemessage " + subcommand;
            helper.assertFalse(execute(noPermissions, command), "No permission: " + command);
            helper.assertFalse(execute(moderator, command), "Moderator is below the threshold: " + command);
            helper.assertTrue(execute(gamemaster, command), "Gamemaster can run: " + command);
        }
        helper.assertTrue(execute(server.createCommandSourceStack(), "welcomemessage reload"),
                "Server console can reload the configuration");
        helper.succeed();
    }

    private static boolean execute(CommandSourceStack source, String command) {
        boolean[] success = {false};
        source.getServer().getCommands().performPrefixedCommand(
                source.withCallback((ok, result) -> success[0] = ok && result == 1), command);
        return success[0];
    }
}
