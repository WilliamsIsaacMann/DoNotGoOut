package com.donotgoout.command;

import com.donotgoout.GloomManager;
import com.donotgoout.LightEvaluator;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

/** /dngo - development and testing helpers (soul, gloom, light). */
public final class CommandDngo extends CommandBase {

    @Override
    public String getName() {
        return "dngo";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/dngo <soul|gloom [seconds]|light>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayer player = getCommandSenderAsPlayer(sender);
        if (args.length == 0) {
            throw new CommandException(getUsage(sender));
        }
        String sub = args[0].toLowerCase();
        if ("soul".equals(sub)) {
            if (GloomManager.spawnSoulFor(player) == null) {
                throw new CommandException("Could not spawn the Soul here.");
            }
            sender.sendMessage(new TextComponentString("The Soul has been summoned."));
        } else if ("gloom".equals(sub)) {
            int seconds = 60;
            if (args.length > 1) {
                try {
                    seconds = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    throw new CommandException("Not a number: " + args[1]);
                }
            }
            GloomManager.forceGloom(player, seconds);
            sender.sendMessage(new TextComponentString("Gloom clock set to " + seconds + "s."));
        } else if ("light".equals(sub)) {
            BlockPos eyes = new BlockPos(player.getPositionEyes(1.0F));
            int visual = LightEvaluator.visualLight(player.world, eyes);
            int safe = LightEvaluator.safeLight(player.world, eyes).level;
            sender.sendMessage(new TextComponentString("light: visual=" + visual + " safe=" + safe));
        } else {
            throw new CommandException(getUsage(sender));
        }
    }
}
