package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITCommand;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;

/** {@code /hhit}, run on the client and never sent to the server. */
final class ChatCommand extends CommandBase {
	private final HHITCommand command;

	ChatCommand(HHITCommand command) {
		this.command = command;
	}

	@Override
	public String getCommandName() {
		return "hhit";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/hhit";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 0;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] words) {
		command.run(words);
	}

	@Override
	public List<String> addTabCompletionOptions(ICommandSender sender, String[] words, BlockPos target) {
		return command.complete(words);
	}
}
