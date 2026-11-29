package com.friendbot;

import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderFriendBot extends RenderLiving<EntityFriendBot> {
    private static final ResourceLocation TEX = new ResourceLocation("friendbot", "textures/entity/friend.png");

    // ikinci parametre: true = ince kollu (Alex), false = klasik (Steve)
    public RenderFriendBot(RenderManager manager) {
        super(manager, new ModelPlayer(0.0F, false), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityFriendBot entity) {
        return TEX;
    }
}
