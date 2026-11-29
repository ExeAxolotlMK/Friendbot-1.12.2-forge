package com.friendbot;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

import java.util.ArrayList;

public class CommandFriend extends CommandBase {
    @Override
    public String getName() { return "friend"; }

    @Override
    public String getUsage(ICommandSender sender) { return "/friend spawn | remove | name <ad>"; }

    @Override
    public int getRequiredPermissionLevel() { return 0; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            sender.sendMessage(new TextComponentString(getUsage(sender)));
            return;
        }
        Entity s = sender.getCommandSenderEntity();
        if (args[0].equalsIgnoreCase("spawn") && s != null) {
            EntityFriendBot bot = new EntityFriendBot(s.world);
            bot.setLocationAndAngles(s.posX, s.posY, s.posZ, s.rotationYaw, 0.0F);
            s.world.spawnEntity(bot);
        } else if (args[0].equalsIgnoreCase("remove") && s != null) {
            for (Entity en : new ArrayList<Entity>(s.world.loadedEntityList)) {
                if (en instanceof EntityFriendBot) en.setDead();
            }
        } else if (args[0].equalsIgnoreCase("name") && args.length > 1 && s != null) {
            for (Entity en : new ArrayList<Entity>(s.world.loadedEntityList)) {
                if (en instanceof EntityFriendBot) en.setCustomNameTag(args[1]);
            }
        } else {
            sender.sendMessage(new TextComponentString(getUsage(sender)));
        }
    }
}
