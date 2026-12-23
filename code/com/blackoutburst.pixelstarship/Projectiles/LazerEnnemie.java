package com.blackoutburst.pixelstarship.Projectiles;

import com.blackoutburst.pixelstarship.Buttons.QualityButton;
import com.blackoutburst.pixelstarship.Entity.Entity;
import com.blackoutburst.pixelstarship.Entity.EntityManager;
import com.blackoutburst.pixelstarship.Entity.EntityPlayer;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Game.Vector2f;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import com.blackoutburst.pixelstarship.Graphics.TextureLoader;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class LazerEnnemie extends Projectiles {
    public LazerEnnemie(Texture texture, float f, float f2, float f3, float f4, boolean z, Colors colors, float f5, Vector2f vector2f, int i, int i2) {
        super(texture, f, f2, f3, f4, z, colors, f5, vector2f, i, i2);
    }

    @Override // com.blackoutburst.pixelstarship.Projectiles.Projectiles
    protected void update() {
        this.x += this.direction.x * ((GameCore.screenW / 150) + 2);
        this.y += this.direction.y * ((GameCore.screenW / 150) + 2);
        for (Entity entity : EntityManager.player) {
            if (entity.getX() + ((entity.getWidth() / 4.0f) * 3.0f) > this.x && entity.getX() + (entity.getHeight() / 4.0f) < this.x + this.width && entity.getY() + ((entity.getWidth() / 4.0f) * 3.0f) > this.y && entity.getY() + (entity.getHeight() / 4.0f) < this.y + this.height) {
                if (entity.getShield() == 0) {
                    entity.setDead(true);
                    this.remove = true;
                } else {
                    EntityPlayer.hit = true;
                    this.remove = true;
                    entity.setShield(entity.getShield() - 1);
                }
            }
        }
        if (this.x + this.width < GameCore.xCamera) {
            this.remove = true;
        }
        if (this.x > GameCore.xCamera + GameCore.screenW) {
            this.remove = true;
        }
        if (this.y + this.height < 0.0f) {
            this.remove = true;
        }
        if (this.y > GameCore.screenH) {
            this.remove = true;
        }
    }

    @Override // com.blackoutburst.pixelstarship.Projectiles.Projectiles
    protected void render(GL10 gl10) {
        if (QualityButton.quality > 0) {
            gl10.glBlendFunc(770, 1);
            Render.quadS(gl10, this.texture, this.x, this.y, this.width, this.height, this.color, (int) this.rotation);
            if (QualityButton.quality == 2) {
                TextureLoader textureLoader = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.light, this.x - (this.width / 2.0f), this.y - (this.height / 2.0f), this.width * 2.0f, this.height * 2.0f, this.color, (int) this.rotation);
                TextureLoader textureLoader2 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.light, this.x - ((this.width * 6.0f) / 4.0f), this.y - ((this.height * 6.0f) / 4.0f), this.width * 4.0f, this.height * 4.0f, this.color, (int) this.rotation);
            }
            gl10.glBlendFunc(770, 771);
            return;
        }
        Render.quadS(gl10, this.texture, this.x, this.y, this.width, this.height, this.color, (int) this.rotation);
    }
}
