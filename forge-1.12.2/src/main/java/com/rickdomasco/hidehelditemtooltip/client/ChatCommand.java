package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITCommand;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.IClientCommand;

/** {@code /hhit}, run on the client and never sent to the server. */
final class ChatCommand extends CommandBase implements IClientCommand {
	private final HHITCommand command;

	ChatCommand(HHITCommand command) {
		this.command = command;
	}

	@Override
	public String getName() {
		return "hhit";
	}

	@Override
	public String getUsage(ICommandSender sender) {
		return "/hhit";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 0;
	}

	@Override
	public boolean allowUsageWithoutPrefix(ICommandSender sender, String message) {
		return false;
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] words) {
		// Item IDs are always lower case in this version.
		for (int i = 0; i < words.length; i++)
			words[i] = words[i].toLowerCase(Locale.ROOT);
		command.run(words);
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] words,
			@Nullable BlockPos target) {
		return command.complete(words);
	}
}
