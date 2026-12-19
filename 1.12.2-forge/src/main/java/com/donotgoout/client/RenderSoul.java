package com.donotgoout.client;

import com.donotgoout.DoNotGoOut;
import com.donotgoout.entity.EntitySoul;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class RenderSoul extends RenderLiving<EntitySoul> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(DoNotGoOut.MODID, "textures/entity/soul.png");

    public RenderSoul(RenderManager manager) {
        super(manager, new ModelBiped(0.0F), 0.5F);
        ModelBiped model = (ModelBiped) mainModel;
        model.bipedHeadwear.showModel = false;
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySoul entity) {
        return TEXTURE;
    }
}
