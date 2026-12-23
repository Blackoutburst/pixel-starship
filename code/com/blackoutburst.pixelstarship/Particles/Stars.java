package com.blackoutburst.pixelstarship.Particles;

import com.blackoutburst.pixelstarship.Buttons.QualityButton;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Game.Vector2f;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import com.blackoutburst.pixelstarship.Graphics.TextureLoader;
import java.util.Random;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class Stars extends Particles {
    Random rand;

    public Stars(Texture texture, float f, float f2, int i, int i2, Colors colors, boolean z, int i3, float f3, int i4, boolean z2, Vector2f vector2f) {
        super(texture, f, f2, i, i2, colors, z, i3, f3, i4, z2, vector2f);
        this.rand = new Random();
    }

    @Override // com.blackoutburst.pixelstarship.Particles.Particles
    protected void update() {
        this.rotation += this.randomRotation;
        if (!this.fade) {
            this.alpha -= 0.01f;
        } else {
            this.alpha += 0.01f;
        }
        if (this.alpha >= 1.0f) {
            this.fade = false;
        }
        if (this.alpha <= 0.0f) {
            this.fade = true;
            this.x = this.rand.nextInt(GameCore.screenW * 2) + GameCore.xCamera;
            this.y = this.rand.nextInt(GameCore.screenH);
        }
    }

    @Override // com.blackoutburst.pixelstarship.Particles.Particles
    protected void render(GL10 gl10) {
        if (QualityButton.quality > 0) {
            gl10.glBlendFunc(770, 1);
            Render.quadS(gl10, this.texture, this.x - (this.width / 2), this.y - (this.height / 2), this.width, this.height, new Colors(this.color.red, this.color.green, this.color.blue, this.alpha), this.rotation);
            if (QualityButton.quality == 2) {
                TextureLoader textureLoader = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.light, this.x - this.width, this.y - this.height, this.width * 2, this.height * 2, new Colors(this.color.red, this.color.green, this.color.blue, this.alpha / 2.0f), this.rotation);
            }
            gl10.glBlendFunc(770, 771);
        }
    }
}
