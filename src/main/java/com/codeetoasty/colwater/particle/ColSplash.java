package com.codeetoasty.colwater.particle;


import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

@Environment(EnvType.CLIENT)
public class ColSplash extends WaterDropParticle {
    protected ColSplash(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ,float red, float green, float blue, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
        this.gravity = 0.04F;
        super.rCol = red;
        super.gCol = green;
        super.bCol = blue;
        if (velocityY == 0.0D && (velocityX != 0.0D || velocityZ != 0.0D)) {
            this.xd = velocityX;
            this.yd = 0.1D;
            this.zd = velocityZ;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SplashFactory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteProvider;
        private final float red;
        private final float green;
        private final float blue;

        public SplashFactory(SpriteSet spriteProvider, float red, float green, float blue) {
            this.spriteProvider = spriteProvider;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }


        public Particle createParticle(SimpleParticleType defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
            ColSplash testSplash = new ColSplash(clientWorld, d, e, f, g, h, i, red, green, blue, spriteProvider.get(random));
            return testSplash;
        }
    }
}


