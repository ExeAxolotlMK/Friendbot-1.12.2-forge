package com.friendbot;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientInit {
    public static void init() {
        RenderingRegistry.registerEntityRenderingHandler(EntityFriendBot.class, new IRenderFactory<EntityFriendBot>() {
            @Override
            public Render<? super EntityFriendBot> createRenderFor(RenderManager manager) {
                return new RenderFriendBot(manager);
            }
        });
    }
}
