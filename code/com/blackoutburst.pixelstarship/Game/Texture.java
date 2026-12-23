package com.blackoutburst.pixelstarship.Game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.opengles.GL10;

/* JADX INFO: loaded from: classes.dex */
public class Texture {
    protected int height;
    boolean mipmaps;
    int resourceId;
    private FloatBuffer tempTextureBuffer;
    protected int textureId;
    protected int width;

    Texture(int i, boolean z) {
        this.tempTextureBuffer = null;
        this.resourceId = i;
        this.textureId = -1;
        this.mipmaps = z;
    }

    public Texture(int i) {
        this(i, false);
    }

    private static final int newTextureID() {
        int[] iArr = new int[1];
        GLES10.glGenTextures(1, iArr, 0);
        return iArr[0];
    }

    public final int getWidth() {
        return this.width;
    }

    public final int getHeight() {
        return this.height;
    }

    public final void load(Context context) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(context.getResources(), this.resourceId, options);
        this.width = bitmapDecodeResource.getWidth();
        this.height = bitmapDecodeResource.getHeight();
        this.textureId = newTextureID();
        GLES10.glBindTexture(3553, this.textureId);
        GLUtils.texImage2D(3553, 0, bitmapDecodeResource, 0);
        GLES10.glTexParameterf(3553, 10240, 9729.0f);
        if (this.mipmaps) {
            GLES20.glGenerateMipmap(3553);
            GLES10.glTexParameterf(3553, 10241, 9987.0f);
        } else {
            GLES10.glTexParameterf(3553, 10241, 9729.0f);
        }
        bitmapDecodeResource.recycle();
        if (this.tempTextureBuffer == null) {
            buildTextureMapping();
        }
    }

    private void buildTextureMapping() {
        float[] fArr = {0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f};
        ByteBuffer byteBufferAllocateDirect = ByteBuffer.allocateDirect(fArr.length * 4);
        byteBufferAllocateDirect.order(ByteOrder.nativeOrder());
        this.tempTextureBuffer = byteBufferAllocateDirect.asFloatBuffer();
        this.tempTextureBuffer.put(fArr);
        this.tempTextureBuffer.position(0);
    }

    public final void destroy() {
        GLES10.glDeleteTextures(1, new int[]{this.textureId}, 0);
        this.textureId = -1;
    }

    public final boolean isLoaded() {
        return this.textureId >= 0;
    }

    public final void prepare(GL10 gl10, int i) {
        gl10.glEnable(3553);
        gl10.glBindTexture(3553, this.textureId);
        float f = i;
        gl10.glTexParameterf(3553, 10242, f);
        gl10.glTexParameterf(3553, 10243, f);
        gl10.glEnableClientState(32888);
        gl10.glTexCoordPointer(2, 5126, 0, this.tempTextureBuffer);
    }

    public final void draw(GL10 gl10, float f, float f2, float f3, float f4, float f5) {
        gl10.glPushMatrix();
        gl10.glTranslatef(f, f2, 0.0f);
        gl10.glRotatef(f5, 0.0f, 0.0f, 1.0f);
        gl10.glScalef(f3, f4, 0.0f);
        gl10.glDrawArrays(5, 0, 4);
        gl10.glPopMatrix();
    }
}
