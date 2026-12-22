package com.rickdomasco.hidehelditemtooltip;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;

/** Makes {@link HHITCommand} known to the game. */
final class ClientCommand extends CommandBase {
	private final HHITCommand command;

	ClientCommand(HHITCommand command) {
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

	/** By default only operators may use a command. */
	@Override
	public boolean canCommandSenderUseCommand(ICommandSender sender) {
		return true;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] words) {
		command.run(words);
	}

	@Override
	public List<String> addTabCompletionOptions(ICommandSender sender, String[] words) {
		return command.complete(words);
	}
}
