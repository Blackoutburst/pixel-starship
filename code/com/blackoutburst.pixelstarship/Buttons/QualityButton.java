package com.blackoutburst.pixelstarship.Buttons;

import android.view.MotionEvent;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import com.blackoutburst.pixelstarship.Graphics.TextureLoader;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class QualityButton extends Button {
    public static int quality = 2;

    public QualityButton(Texture texture, Texture texture2, float f, float f2, float f3, float f4, Colors colors, int i, boolean z, int i2) {
        super(texture, texture2, f, f2, f3, f4, colors, i, z, i2);
    }

    @Override // com.blackoutburst.pixelstarship.Buttons.Button
    public void update(MotionEvent motionEvent) {
        if (isHold(motionEvent)) {
            this.switchColor = true;
        } else {
            this.switchColor = false;
        }
        if (this.timer <= 5 || !isClicked(motionEvent)) {
            return;
        }
        this.timer = 0;
        int i = quality;
        if (i == 0) {
            quality = 1;
        } else if (i == 1) {
            quality = 2;
        } else if (i == 2) {
            quality = 0;
        }
        GameCore.writeConfig(String.valueOf(quality));
    }

    @Override // com.blackoutburst.pixelstarship.Buttons.Button
    protected void render(GL10 gl10) {
        this.timer++;
        Render.quadS(gl10, this.texture, this.x, ((GameCore.screenH / 2) - (((GameCore.screenW / 3) / 4) / 2)) - ((GameCore.screenW / 3) / 2), this.width, this.height, Colors.WHITE, 0);
        int i = quality;
        if (i == 0) {
            if (this.switchColor) {
                TextureLoader textureLoader = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.low1, this.x, this.y, this.width, this.height, Colors.WHITE, 0);
                return;
            } else {
                TextureLoader textureLoader2 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.low, this.x, this.y, this.width, this.height, Colors.WHITE, 0);
                return;
            }
        }
        if (i == 1) {
            if (this.switchColor) {
                TextureLoader textureLoader3 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.medium1, this.x, this.y, this.width, this.height, Colors.WHITE, 0);
                return;
            } else {
                TextureLoader textureLoader4 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.medium, this.x, this.y, this.width, this.height, Colors.WHITE, 0);
                return;
            }
        }
        if (i == 2) {
            if (this.switchColor) {
                TextureLoader textureLoader5 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.high1, this.x, this.y, this.width, this.height, Colors.WHITE, 0);
            } else {
                TextureLoader textureLoader6 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.high, this.x, this.y, this.width, this.height, Colors.WHITE, 0);
            }
        }
    }
}
