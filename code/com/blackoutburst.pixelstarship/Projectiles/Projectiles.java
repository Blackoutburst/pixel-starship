package com.blackoutburst.pixelstarship.Projectiles;

import com.blackoutburst.pixelstarship.Game.Texture;
import com.blackoutburst.pixelstarship.Game.Vector2f;
import com.blackoutburst.pixelstarship.Graphics.Colors;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public abstract class Projectiles {
    protected Colors color;
    protected Vector2f direction;
    protected float height;
    protected boolean remove;
    protected float rotation;
    protected Texture texture;
    protected float width;
    protected float x;
    protected int xa;
    protected float y;
    protected int ya;

    protected abstract void render(GL10 gl10);

    protected abstract void update();

    public Projectiles(Texture texture, float f, float f2, float f3, float f4, boolean z, Colors colors, float f5, Vector2f vector2f) {
        this.texture = texture;
        this.x = f;
        this.y = f2;
        this.width = f3;
        this.height = f4;
        this.remove = z;
        this.color = colors;
        this.rotation = f5;
        this.direction = vector2f;
    }

    public Projectiles(Texture texture, float f, float f2, float f3, float f4, boolean z, Colors colors, float f5, Vector2f vector2f, int i, int i2) {
        this.texture = texture;
        this.x = f;
        this.y = f2;
        this.width = f3;
        this.height = f4;
        this.remove = z;
        this.color = colors;
        this.rotation = f5;
        this.direction = vector2f;
        this.xa = i;
        this.ya = i2;
    }

    public float getX() {
        return this.x;
    }

    public void setX(float f) {
        this.x = f;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float f) {
        this.y = f;
    }

    public float getWidth() {
        return this.width;
    }

    public void setWidth(float f) {
        this.width = f;
    }

    public float getHeight() {
        return this.height;
    }

    public void setHeight(float f) {
        this.height = f;
    }

    public boolean isRemove() {
        return this.remove;
    }

    public void setRemove(boolean z) {
        this.remove = z;
    }

    public Colors getColor() {
        return this.color;
    }

    public void setColor(Colors colors) {
        this.color = colors;
    }

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float f) {
        this.rotation = f;
    }

    public Vector2f getDirection() {
        return this.direction;
    }

    public void setDirection(Vector2f vector2f) {
        this.direction = vector2f;
    }
}
