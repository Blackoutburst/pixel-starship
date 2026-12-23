package com.blackoutburst.pixelstarship.Buttons;

import android.view.MotionEvent;
import com.blackoutburst.pixelstarship.Entity.EntityManager;
import com.blackoutburst.pixelstarship.Entity.EntityPlayer;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.TextManager;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class RestartButton extends Button {
    public RestartButton(Texture texture, Texture texture2, float f, float f2, float f3, float f4, Colors colors, int i, boolean z, int i2) {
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
        ButtonManager.game();
        EntityPlayer.gamecrystal = 0;
        EntityPlayer.gamecoin = 0;
        EntityManager.initGame();
    }

    @Override // com.blackoutburst.pixelstarship.Buttons.Button
    protected void render(GL10 gl10) {
        this.timer++;
        TextManager.drawScoreDead(gl10);
        TextManager.drawCoinDead(gl10);
        TextManager.drawPowerCrystalDead(gl10);
        if (this.switchColor) {
            Render.quadS(gl10, this.textureSwitch, GameCore.xCamera + this.x, this.y, this.width, this.height, Colors.WHITE, 0);
        } else {
            Render.quadS(gl10, this.texture, GameCore.xCamera + this.x, this.y, this.width, this.height, Colors.WHITE, 0);
        }
    }
}
