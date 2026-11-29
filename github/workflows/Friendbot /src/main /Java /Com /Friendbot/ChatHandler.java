package com.friendbot;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ChatHandler {
    private static class Pending {
        int ticks;
        String text;
        Pending(int t, String s) { ticks = t; text = s; }
    }

    private final List<Pending> queue = new ArrayList<Pending>();
    private final Random r = new Random();
    private int ambient = 3600 + r.nextInt(3600);

    @SubscribeEvent
    public void onChat(ServerChatEvent e) {
        EntityPlayerMP p = e.getPlayer();
        EntityFriendBot bot = null;
        double best = Double.MAX_VALUE;
        for (Entity en : new ArrayList<Entity>(p.world.loadedEntityList)) {
            if (en instanceof EntityFriendBot && !en.isDead) {
                double d = en.getDistanceSq(p);
                if (d < best) { best = d; bot = (EntityFriendBot) en; }
            }
        }
        if (bot == null) return;
        String msg = e.getMessage();
        boolean mentioned = ChatBrain.norm(msg).contains(ChatBrain.norm(bot.getName()));
        double dist = Math.sqrt(best);
        if (!mentioned) {
            if (dist > 48) return;
            if (dist > 16 && r.nextInt(100) >= 30) return;
        }
        String rep = ChatBrain.reply(p.getName(), msg, bot.getName());
        if (rep != null) schedule(bot.getName(), rep);
    }

    private void schedule(String name, String text) {
        int delay = 25 + text.length() * 2 + r.nextInt(25);
        if (delay > 140) delay = 140;
        queue.add(new Pending(delay, "<" + name + "> " + text));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (s == null) return;
        Iterator<Pending> it = queue.iterator();
        while (it.hasNext()) {
            Pending pd = it.next();
            if (--pd.ticks <= 0) {
                s.getPlayerList().sendMessage(new TextComponentString(pd.text));
                it.remove();
            }
        }
        if (--ambient <= 0) {
            ambient = 3600 + r.nextInt(4800);
            for (WorldServer w : s.worlds) {
                if (w.playerEntities.isEmpty()) continue;
                for (Entity en : new ArrayList<Entity>(w.loadedEntityList)) {
                    if (en instanceof EntityFriendBot) {
                        schedule(en.getName(), ChatBrain.ambient());
                        break;
                    }
                }
            }
        }
    }
}
