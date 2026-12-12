package work.lclpnet.combatctl.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.AtlasIds;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

/**
 * The classic snowball impact particle (formerly {@code ParticleTypes.ITEM_SNOWBALL}, removed in 26.4).
 * Unlike the generic item particle, its random initial velocity is not damped, and it always uses the plain snowball sprite.
 */
public class ClassicSnowballParticle extends BreakingItemParticle {

    private static final ItemStackRenderState scratchRenderState = new ItemStackRenderState();

    private ClassicSnowballParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
    }

    public static void spawn(ClientLevel level, double x, double y, double z, int count) {
        Minecraft client = Minecraft.getInstance();

        // mimic ClientLevel limits for regular particles
        if (client.options.particles().get() == ParticleStatus.MINIMAL) return;
        if (client.gameRenderer.mainCamera().position().distanceToSqr(x, y, z) > 1024.0) return;

        RandomSource random = level.getRandom();

        for (int i = 0; i < count; i++) {
            client.particleEngine.add(new ClassicSnowballParticle(level, x, y, z, sprite(client, level, random)));
        }
    }

    private static TextureAtlasSprite sprite(Minecraft client, ClientLevel level, RandomSource random) {
        client.getItemModelResolver().updateForTopItem(scratchRenderState, new ItemStackTemplate(Items.SNOWBALL).create(), ItemDisplayContext.GROUND, level, null, 0);
        Material.Baked material = scratchRenderState.pickParticleMaterial(random);

        return material != null ? material.sprite() : client.getAtlasManager().getAtlasOrThrow(AtlasIds.ITEMS).missingSprite();
    }
}
