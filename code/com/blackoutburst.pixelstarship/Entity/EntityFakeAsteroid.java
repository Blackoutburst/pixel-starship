package com.blackoutburst.pixelstarship.Entity;

import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class EntityFakeAsteroid extends Entity {
    public EntityFakeAsteroid(Texture texture, float f, float f2, float f3, float f4, Colors colors, int i, int i2, int i3, int i4) {
        super(texture, f, f2, f3, f4, colors, i, i2, i3, i4);
    }

    @Override // com.blackoutburst.pixelstarship.Entity.Entity
    protected void update() {
        this.x += this.xa;
        this.y += this.ya;
        this.rotation += this.randomRotation;
        if (this.x + this.width < 0.0f) {
            this.x = GameCore.screenW;
        }
        if (this.x > GameCore.screenW) {
            this.x = 0.0f - this.width;
        }
        if (this.y + this.height < 0.0f) {
            this.y = GameCore.screenH;
        }
        if (this.y > GameCore.screenH) {
            this.y = 0.0f - this.height;
        }
    }

    @Override // com.blackoutburst.pixelstarship.Entity.Entity
    protected void render(GL10 gl10) {
        Render.quadS(gl10, this.texture, this.x, this.y, this.width, this.height, this.color, this.rotation);
    }
}
