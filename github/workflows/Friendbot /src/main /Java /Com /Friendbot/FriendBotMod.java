package com.friendbot;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = FriendBotMod.MODID, name = "Friend Bot", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
public class FriendBotMod {
    public static final String MODID = "friendbot";

    @Mod.Instance(MODID)
    public static FriendBotMod instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "friend"),
                EntityFriendBot.class, "friend", 0, this, 64, 1, true, 0xE8A0B8, 0x222222);
        MinecraftForge.EVENT_BUS.register(new ChatHandler());
        if (e.getSide() == Side.CLIENT) {
            ClientInit.init();
        }
    }

    @Mod.EventHandler
    public void serverStart(FMLServerStartingEvent e) {
        e.registerServerCommand(new CommandFriend());
    }
}
