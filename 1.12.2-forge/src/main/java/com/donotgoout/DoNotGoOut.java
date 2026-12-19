package com.donotgoout;

import com.donotgoout.client.ClientEvents;
import com.donotgoout.client.RenderSoul;
import com.donotgoout.command.CommandDngo;
import com.donotgoout.entity.EntitySoul;
import com.donotgoout.event.CommonEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Do not go out. - 1.12.2 Forge.
 *
 * <p>Night and unlit places are truly dark. Light is a protected zone: hostile
 * mobs avoid it, burn inside it and die instantly at full brightness. Staying
 * in the dark builds "gloom" until the Soul manifests.</p>
 */
@Mod(modid = DoNotGoOut.MODID, name = DoNotGoOut.NAME, version = DoNotGoOut.VERSION,
        acceptableRemoteVersions = "*")
public final class DoNotGoOut {
    public static final String MODID = "donotgoout";
    public static final String NAME = "Do not go out.";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        DngoConfig.load(event.getSuggestedConfigurationFile().getParentFile().toPath()
                .resolve(MODID + ".json"));
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "soul"), EntitySoul.class,
                "soul", 0, this, 80, 3, true);
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
        if (event.getSide() == Side.CLIENT) {
            registerClient();
        }
    }

    @SideOnly(Side.CLIENT)
    private void registerClient() {
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        RenderingRegistry.registerEntityRenderingHandler(EntitySoul.class, RenderSoul::new);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandDngo());
    }
}
