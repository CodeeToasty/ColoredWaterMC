package com.codeetoasty.colwater.particle;


import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import java.util.Random;

@Environment(EnvType.CLIENT)
public class ColSusp extends SingleQuadParticle {

    private ColSusp(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ,float red,float green,float blue, TextureAtlasSprite sprite) {
        super(world, x, y, z, velocityX, velocityY, velocityZ, sprite);
        super.rCol = red;
        super.gCol = green;
        super.bCol = blue;
        this.setSize(0.02F, 0.02F);
        this.quadSize *= this.random.nextFloat() * 0.6F + 0.5F;
        this.xd *= 0.019999999552965164D;
        this.yd *= 0.099999999552965164D;
        this.zd *= 0.019999999552965164D;

        if((world.getDefaultClockTime() % 24000L)>13000)
            this.lifetime = (int)(100.0D / (Math.random() * 0.8D + 0.2D));
        else
            this.lifetime = (int)(10.0D / (Math.random() * 0.8D + 0.2D));

    }

    @Override
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.OPAQUE;
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime || ((level.getDefaultClockTime() % 24000L) > 1000 && (level.getDefaultClockTime() % 24000L)<13000)) {
            this.remove();
        }else {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;

            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.99D;
            this.yd *= 0.99D;
            this.zd *= 0.99D;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteProvider;
        private final float red;
        private final float green;
        private final float blue;

        public Factory(SpriteSet spriteProvider, float red, float green, float blue) {
            this.spriteProvider = spriteProvider;

            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        @Override
        public Particle createParticle(SimpleParticleType defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
            com.codeetoasty.colwater.particle.ColSusp ColSusp = new com.codeetoasty.colwater.particle.ColSusp(clientWorld, d, e, f, g, h, i,red,green,blue, spriteProvider.get(random));
            return ColSusp;
        }
    }
}

