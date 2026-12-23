package com.blackoutburst.pixelstarship.Buttons;

import android.view.MotionEvent;
import com.blackoutburst.pixelstarship.Entity.EntityPlayer;
import com.blackoutburst.pixelstarship.Game.GameCore;
import com.blackoutburst.pixelstarship.Game.PlayerStats;
import com.blackoutburst.pixelstarship.Game.TextManager;
import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import com.blackoutburst.pixelstarship.Graphics.Render;
import com.blackoutburst.pixelstarship.Graphics.TextureLoader;
import java.util.Iterator;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class BuyButtonVisual extends Button {
    private Colors trueColor;

    public BuyButtonVisual(Texture texture, Texture texture2, float f, float f2, float f3, float f4, Colors colors, int i, boolean z, int i2, int i3, int i4, boolean z2, int i5, int i6, Texture texture3, String str, float f5) {
        super(texture, texture2, f, f2, f3, f4, colors, i, z, i2, i3, i4, z2, i5, i6, texture3, str, f5);
    }

    @Override // com.blackoutburst.pixelstarship.Buttons.Button
    public void update(MotionEvent motionEvent) {
        if (this.timer > 5 && isClicked(motionEvent)) {
            if (EntityPlayer.coin >= this.price && !this.max) {
                EntityPlayer.coin -= this.price;
                this.level++;
                GameCore.writeScore(String.valueOf(GameCore.highscore), String.valueOf(EntityPlayer.coin), String.valueOf(EntityPlayer.power_crystal), String.valueOf(GameCore.linepos));
                this.max = true;
                if (this.tag.equals("lazer1")) {
                    PlayerStats.lazer1 = true;
                }
                if (this.tag.equals("shield1")) {
                    PlayerStats.shield1 = true;
                }
                if (this.tag.equals("body1")) {
                    PlayerStats.body1 = true;
                }
                if (this.tag.equals("body2")) {
                    PlayerStats.body2 = true;
                }
                if (this.tag.equals("color0")) {
                    PlayerStats.color0 = true;
                }
                if (this.tag.equals("color1")) {
                    PlayerStats.color1 = true;
                }
                if (this.tag.equals("color2")) {
                    PlayerStats.color2 = true;
                }
                if (this.tag.equals("color3")) {
                    PlayerStats.color3 = true;
                }
                if (this.tag.equals("color4")) {
                    PlayerStats.color4 = true;
                }
                if (this.tag.equals("color5")) {
                    PlayerStats.color5 = true;
                }
                if (this.tag.equals("color6")) {
                    PlayerStats.color6 = true;
                }
                if (this.tag.equals("color7")) {
                    PlayerStats.color7 = true;
                }
                if (this.tag.equals("lazer2")) {
                    PlayerStats.lazer2 = true;
                }
                if (this.tag.equals("body3")) {
                    PlayerStats.body3 = true;
                }
                if (this.tag.equals("body4")) {
                    PlayerStats.body4 = true;
                }
                if (this.tag.equals("shield2")) {
                    PlayerStats.shield2 = true;
                }
                if (this.tag.equals("shield3")) {
                    PlayerStats.shield3 = true;
                }
                if (this.tag.equals("shield4")) {
                    PlayerStats.shield4 = true;
                }
                GameCore.writeStat(String.valueOf(PlayerStats.power), String.valueOf(PlayerStats.shield), String.valueOf(PlayerStats.shieldloader), String.valueOf(PlayerStats.boucing), String.valueOf(PlayerStats.piercing), String.valueOf(PlayerStats.magnet), String.valueOf(PlayerStats.lazer1), String.valueOf(PlayerStats.shield1), String.valueOf(PlayerStats.body1), String.valueOf(PlayerStats.body2), String.valueOf(PlayerStats.color0), String.valueOf(PlayerStats.color1), String.valueOf(PlayerStats.color2), String.valueOf(PlayerStats.color3), String.valueOf(PlayerStats.color4), String.valueOf(PlayerStats.color5), String.valueOf(PlayerStats.color6), String.valueOf(PlayerStats.color7), String.valueOf(PlayerStats.lazer2), String.valueOf(PlayerStats.body3), String.valueOf(PlayerStats.body4), String.valueOf(PlayerStats.shield2), String.valueOf(PlayerStats.shield3), String.valueOf(PlayerStats.shield4), String.valueOf(PlayerStats.shield5), String.valueOf(PlayerStats.body5), String.valueOf(PlayerStats.body6), String.valueOf(PlayerStats.body7), String.valueOf(PlayerStats.body8));
            }
            if (this.max) {
                if (this.tag.equals("lazer0")) {
                    PlayerStats.lazer = 0;
                }
                if (this.tag.equals("shield0")) {
                    PlayerStats.shieldtype = 0;
                }
                if (this.tag.equals("body0")) {
                    PlayerStats.body = 0;
                }
                if (this.tag.equals("lazer1")) {
                    PlayerStats.lazer = 1;
                }
                if (this.tag.equals("shield1")) {
                    PlayerStats.shieldtype = 1;
                }
                if (this.tag.equals("body1")) {
                    PlayerStats.body = 1;
                }
                if (this.tag.equals("body2")) {
                    PlayerStats.body = 2;
                }
                if (this.tag.equals("color0")) {
                    PlayerStats.color = 0;
                }
                if (this.tag.equals("color1")) {
                    PlayerStats.color = 1;
                }
                if (this.tag.equals("color2")) {
                    PlayerStats.color = 2;
                }
                if (this.tag.equals("color3")) {
                    PlayerStats.color = 3;
                }
                if (this.tag.equals("color4")) {
                    PlayerStats.color = 4;
                }
                if (this.tag.equals("color5")) {
                    PlayerStats.color = 5;
                }
                if (this.tag.equals("color6")) {
                    PlayerStats.color = 6;
                }
                if (this.tag.equals("color7")) {
                    PlayerStats.color = 7;
                }
                if (this.tag.equals("lazer2")) {
                    PlayerStats.lazer = 2;
                }
                if (this.tag.equals("body3")) {
                    PlayerStats.body = 3;
                }
                if (this.tag.equals("body4")) {
                    PlayerStats.body = 4;
                }
                if (this.tag.equals("body5")) {
                    PlayerStats.body = 5;
                }
                if (this.tag.equals("body6")) {
                    PlayerStats.body = 6;
                }
                if (this.tag.equals("body7")) {
                    PlayerStats.body = 7;
                }
                if (this.tag.equals("body8")) {
                    PlayerStats.body = 8;
                }
                if (this.tag.equals("shield2")) {
                    PlayerStats.shieldtype = 2;
                }
                if (this.tag.equals("shield3")) {
                    PlayerStats.shieldtype = 3;
                }
                if (this.tag.equals("shield4")) {
                    PlayerStats.shieldtype = 4;
                }
                if (this.tag.equals("shield5")) {
                    PlayerStats.shieldtype = 5;
                }
                GameCore.writeShip(String.valueOf(PlayerStats.lazer), String.valueOf(PlayerStats.body), String.valueOf(PlayerStats.shieldtype), String.valueOf(PlayerStats.color));
            }
        }
        if (isHoldShop(motionEvent)) {
            this.switchColor = true;
            for (Button button : ButtonManager.shopbuttons) {
                button.ypos = button.y - GameCore.yTouch;
            }
        } else {
            this.switchColor = false;
        }
        if (isSlide(motionEvent)) {
            for (Button button2 : ButtonManager.shopbuttons) {
                button2.timer = -2;
                button2.y = GameCore.yTouch + button2.ypos;
            }
        }
    }

    @Override // com.blackoutburst.pixelstarship.Buttons.Button
    protected void render(GL10 gl10) {
        this.timer++;
        if (ButtonManager.shopbuttons.get(0).y + this.height > GameCore.screenH) {
            float f = (ButtonManager.shopbuttons.get(0).y + this.height) - GameCore.screenH;
            Iterator<Button> it = ButtonManager.shopbuttons.iterator();
            while (it.hasNext()) {
                it.next().y -= f;
            }
        }
        if (ButtonManager.shopbuttons.get(ButtonManager.shopbuttons.size() - 1).y < 0.0f) {
            float f2 = ButtonManager.shopbuttons.get(ButtonManager.shopbuttons.size() - 1).y;
            Iterator<Button> it2 = ButtonManager.shopbuttons.iterator();
            while (it2.hasNext()) {
                it2.next().y -= f2;
            }
        }
        TextureLoader textureLoader = GameCore.textureLoader;
        Render.quadS(gl10, TextureLoader.panel, GameCore.xCamera + this.x, this.y, this.width, this.height, this.color, this.rotation);
        if (PlayerStats.color == 0) {
            this.trueColor = new Colors(0.1f, 0.5f, 1.0f);
        }
        if (PlayerStats.color == 1) {
            this.trueColor = new Colors(1.0f, 0.1f, 0.1f);
        }
        if (PlayerStats.color == 2) {
            this.trueColor = new Colors(1.0f, 0.8f, 0.1f);
        }
        if (PlayerStats.color == 3) {
            this.trueColor = new Colors(1.0f, 1.0f, 0.1f);
        }
        if (PlayerStats.color == 4) {
            this.trueColor = new Colors(0.1f, 1.0f, 0.1f);
        }
        if (PlayerStats.color == 5) {
            this.trueColor = new Colors(1.0f, 0.1f, 1.0f);
        }
        if (PlayerStats.color == 6) {
            this.trueColor = new Colors(1.0f, 1.0f, 1.0f);
        }
        if (PlayerStats.color == 7) {
            this.trueColor = new Colors(0.0f, 0.0f, 0.0f);
        }
        if (this.tag.equals("lazer0") || this.tag.equals("lazer1") || this.tag.equals("lazer2")) {
            Render.quadS(gl10, this.icon, GameCore.xCamera + this.x + (this.height / 8.0f), (this.y + (this.height / 2.0f)) - (this.height / 16.0f), this.height / 2.0f, this.height / 8.0f, this.trueColor, this.rotation);
        } else if (!this.tag.contains("color")) {
            if (this.tag.contains("shield")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            } else {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.color, this.rotation);
            }
            if (this.tag.equals("body0")) {
                TextureLoader textureLoader2 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body1")) {
                TextureLoader textureLoader3 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player2_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body2")) {
                TextureLoader textureLoader4 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player3_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body3")) {
                TextureLoader textureLoader5 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player4_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body4")) {
                TextureLoader textureLoader6 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player5_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body5")) {
                TextureLoader textureLoader7 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player6_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body6")) {
                TextureLoader textureLoader8 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player7_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body7")) {
                TextureLoader textureLoader9 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player8_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
            if (this.tag.equals("body8")) {
                TextureLoader textureLoader10 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.player9_1, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, this.trueColor, this.rotation);
            }
        } else {
            if (this.tag.equals("color0")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(0.1f, 0.5f, 1.0f), this.rotation);
            }
            if (this.tag.equals("color1")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(1.0f, 0.1f, 0.1f), this.rotation);
            }
            if (this.tag.equals("color2")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(1.0f, 0.8f, 0.1f), this.rotation);
            }
            if (this.tag.equals("color3")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(1.0f, 1.0f, 0.1f), this.rotation);
            }
            if (this.tag.equals("color4")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(0.1f, 1.0f, 0.1f), this.rotation);
            }
            if (this.tag.equals("color5")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(1.0f, 0.1f, 1.0f), this.rotation);
            }
            if (this.tag.equals("color6")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(1.0f, 1.0f, 1.0f), this.rotation);
            }
            if (this.tag.equals("color7")) {
                Render.quadS(gl10, this.icon, ((GameCore.xCamera + this.x) + (this.height / 2.0f)) - (this.height / 3.0f), (this.y + (this.height / 2.0f)) - (this.height / 3.0f), this.height / 1.5f, this.height / 1.5f, new Colors(0.0f, 0.0f, 0.0f), this.rotation);
            }
        }
        if (this.tag.equals("lazer0") && PlayerStats.lazer == 0) {
            TextureLoader textureLoader11 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("shield0") && PlayerStats.shieldtype == 0) {
            TextureLoader textureLoader12 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body0") && PlayerStats.body == 0) {
            TextureLoader textureLoader13 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("lazer1") && PlayerStats.lazer == 1) {
            TextureLoader textureLoader14 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("shield1") && PlayerStats.shieldtype == 1) {
            TextureLoader textureLoader15 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body1") && PlayerStats.body == 1) {
            TextureLoader textureLoader16 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body2") && PlayerStats.body == 2) {
            TextureLoader textureLoader17 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color0") && PlayerStats.color == 0) {
            TextureLoader textureLoader18 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color1") && PlayerStats.color == 1) {
            TextureLoader textureLoader19 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color2") && PlayerStats.color == 2) {
            TextureLoader textureLoader20 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color3") && PlayerStats.color == 3) {
            TextureLoader textureLoader21 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color4") && PlayerStats.color == 4) {
            TextureLoader textureLoader22 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color5") && PlayerStats.color == 5) {
            TextureLoader textureLoader23 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color6") && PlayerStats.color == 6) {
            TextureLoader textureLoader24 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("color7") && PlayerStats.color == 7) {
            TextureLoader textureLoader25 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("lazer2") && PlayerStats.lazer == 2) {
            TextureLoader textureLoader26 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body3") && PlayerStats.body == 3) {
            TextureLoader textureLoader27 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body4") && PlayerStats.body == 4) {
            TextureLoader textureLoader28 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body5") && PlayerStats.body == 5) {
            TextureLoader textureLoader29 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body6") && PlayerStats.body == 6) {
            TextureLoader textureLoader30 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body7") && PlayerStats.body == 7) {
            TextureLoader textureLoader31 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("body8") && PlayerStats.body == 8) {
            TextureLoader textureLoader32 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("shield2") && PlayerStats.shieldtype == 2) {
            TextureLoader textureLoader33 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("shield3") && PlayerStats.shieldtype == 3) {
            TextureLoader textureLoader34 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("shield4") && PlayerStats.shieldtype == 4) {
            TextureLoader textureLoader35 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (this.tag.equals("shield5") && PlayerStats.shieldtype == 5) {
            TextureLoader textureLoader36 = GameCore.textureLoader;
            Render.quadS(gl10, TextureLoader.used, ((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f), (this.y + this.height) - (this.height / 3.0f), this.width / 3.0f, this.height / 3.0f, this.color, this.rotation);
        }
        if (!this.max) {
            TextManager.drawCoinBut(gl10, String.valueOf(this.price), (((GameCore.xCamera + this.x) + this.width) - (this.width / 3.0f)) + (this.width / 4.0f) + (this.width / 70.0f), this.y);
        }
        if (this.max) {
            if (this.switchColor) {
                TextureLoader textureLoader37 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.use1, ((GameCore.xCamera + this.x) + (this.width / 2.0f)) - (((this.width * 3.0f) / 4.0f) / 1.8f), (this.y + (this.height / 2.0f)) - (((this.height * 3.0f) / 4.0f) / 2.0f), (this.width * 3.0f) / 4.0f, (this.height * 3.0f) / 4.0f, this.color, this.rotation);
                return;
            } else {
                TextureLoader textureLoader38 = GameCore.textureLoader;
                Render.quadS(gl10, TextureLoader.use0, ((GameCore.xCamera + this.x) + (this.width / 2.0f)) - (((this.width * 3.0f) / 4.0f) / 1.8f), (this.y + (this.height / 2.0f)) - (((this.height * 3.0f) / 4.0f) / 2.0f), (this.width * 3.0f) / 4.0f, (this.height * 3.0f) / 4.0f, this.color, this.rotation);
                return;
            }
        }
        if (this.switchColor) {
            Render.quadS(gl10, this.textureSwitch, ((GameCore.xCamera + this.x) + (this.width / 2.0f)) - (((this.width * 3.0f) / 4.0f) / 1.8f), (this.y + (this.height / 2.0f)) - (((this.height * 3.0f) / 4.0f) / 2.0f), (this.width * 3.0f) / 4.0f, (this.height * 3.0f) / 4.0f, this.color, this.rotation);
        } else {
            Render.quadS(gl10, this.texture, ((GameCore.xCamera + this.x) + (this.width / 2.0f)) - (((this.width * 3.0f) / 4.0f) / 1.8f), (this.y + (this.height / 2.0f)) - (((this.height * 3.0f) / 4.0f) / 2.0f), (this.width * 3.0f) / 4.0f, (this.height * 3.0f) / 4.0f, this.color, this.rotation);
        }
    }
}
