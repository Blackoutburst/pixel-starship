package Graphics;

import org.lwjgl.opengl.*;

public class Quads
{
    public static void QuadS(final float x, final float y, final float w, final float h, final float[] color, final float rotation) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x + w / 2.0f, y + h / 2.0f, 0.0f);
        GL11.glRotatef(rotation, 0.0f, 0.0f, 1.0f);
        GL11.glTranslatef(-x - w / 2.0f, -y - h / 2.0f, 0.0f);
        GL11.glBegin(7);
        GL11.glColor4f(color[0], color[1], color[2], color[3]);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(x + w, y);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(x + w, y + h);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(x, y + h);
        GL11.glEnd();
        GL11.glPopMatrix();
    }
    
    public static void QuadM(final float x, final float y, final float w, final float h, final float[] color, final float rows, final int xo, final int yo, final float rotation) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x + w / 2.0f, y + h / 2.0f, 0.0f);
        GL11.glRotatef(rotation, 0.0f, 0.0f, 1.0f);
        GL11.glTranslatef(-x - w / 2.0f, -y - h / 2.0f, 0.0f);
        GL11.glBegin(7);
        GL11.glColor4f(color[0], color[1], color[2], color[3]);
        GL11.glTexCoord2f((0 + xo) / rows, (0 + yo) / rows);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f((1 + xo) / rows, (0 + yo) / rows);
        GL11.glVertex2f(x + w, y);
        GL11.glTexCoord2f((1 + xo) / rows, (1 + yo) / rows);
        GL11.glVertex2f(x + w, y + h);
        GL11.glTexCoord2f((0 + xo) / rows, (1 + yo) / rows);
        GL11.glVertex2f(x, y + h);
        GL11.glEnd();
        GL11.glPopMatrix();
    }
}
