package com.blackoutburst.pixelstarship.Buttons;

import android.view.MotionEvent;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.MainActivity;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import com.blackoutburst.pixelstarship.Graphics.TextureLoader;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class AdButton extends Button {
    public static boolean enabled = true;

    public AdButton(Texture texture, Texture texture2, float f, float f2, float f3, float f4, Colors colors, int i, boolean z, int i2) {
        super(texture, texture2, f, f2, f3, f4, colors, i, z, i2);
    }

    @Override // com.blackoutburst.pixelstarship.Buttons.Button
    public void update(MotionEvent motionEvent) {
        if (isHold(motionEvent)) {
            this.switchColor = true;
        } else {
            this.switchColor = false;
        }
        if (this.timer > 5 && isClicked(motionEvent) && enabled) {
            MainActivity.adrequested = true;
            enabled = false;
            Button button = ButtonManager.buttons.get(0);
            button.setX(button.getX() - ((GameCore.screenW / 3) / 2));
            Button button2 = ButtonManager.buttons.get(1);
            button2.setX(button2.getX() - ((GameCore.screenW / 3) / 2));
        }
    }

    @Override // com.blackoutburst.pixelstarship.Buttons.Button
    protected void render(GL10 gl10) {
        this.timer++;
        TextureLoader textureLoader = GameCore.textureLoader;
        Render.quadS(gl10, TextureLoader.game_over, GameCore.xCamera + this.x + ((GameCore.screenW / 3) / 2), ((GameCore.screenH / 2) - (((GameCore.screenW / 3) / 4) / 2)) - ((GameCore.screenW / 3) / 2), this.width, this.height / 4.0f, Colors.WHITE, 0);
        if (enabled) {
            if (this.switchColor) {
                Render.quadS(gl10, this.textureSwitch, GameCore.xCamera + this.x, this.y, this.width, this.width, Colors.WHITE, 0);
            } else {
                Render.quadS(gl10, this.texture, GameCore.xCamera + this.x, this.y, this.width, this.width, Colors.WHITE, 0);
            }
        }
    }
}
