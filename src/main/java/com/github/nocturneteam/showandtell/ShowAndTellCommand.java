package com.github.nocturneteam.showandtell;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

// /showandtell reload
public final class ShowAndTellCommand {
	private ShowAndTellCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal(ShowAndTellCommon.MOD_ID)
			// 26.4 only takes serializable permission checks here, so the node check moves into executes
			//? if >26.3 {
			/*.requires(net.minecraft.server.permissions.PermissionProviderCheck.ALWAYS_PASS.cast())
			*///?} else {
			.requires(ShowAndTellCommand::canReload)
			//?}
			.then(Commands.literal("reload").executes(context -> {
				CommandSourceStack source = context.getSource();
				if (!canReload(source)) {
					source.sendFailure(Component.translatableWithFallback("showandtell.command.reload.denied",
						"You don't have permission to reload Show and Tell"));
					return 0;
				}
				if (!ShowAndTellConfig.load(ModLoaderAccess.INSTANCE.configDir())) {
					source.sendFailure(Component.translatableWithFallback("showandtell.command.reload.failed",
						"Couldn't read config/showandtell.json, kept the previous settings (see the server log)"));
					return 0;
				}
				// Enabled tags may have changed
				source.getServer().getPlayerList().getPlayers().forEach(TagCompletions::resend);
				source.sendSuccess(() -> Component.translatableWithFallback("showandtell.command.reload.done", "Show and Tell config reloaded"), true);
				return 1;
			})));
	}

	private static boolean canReload(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		// Console and command blocks go by their own permission level
		if (player == null) return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
		return ModLoaderAccess.INSTANCE.hasPermission(player, TagPermissions.RELOAD, true);
	}
}
