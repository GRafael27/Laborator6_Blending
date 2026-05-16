package cg.bouncysquare;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.opengles.GL10;

public class Square {

    private FloatBuffer mFVertexBuffer;
    private FloatBuffer mTextureBuffer;
    private FloatBuffer mColorBuffer;

    private float[] textureCoords = {
            0.0f, 0.0f,
            1.0f, 0.0f,
            0.0f, 1.0f,
            1.0f, 1.0f
    };

    // -------------------------------------------------------
    // Culori per vertex – YMCA (galben, cyan, negru, magenta)
    // -------------------------------------------------------
    public static float[] squareColorsYMCA = {
            1.0f, 1.0f, 0.0f, 1.0f,
            0.0f, 1.0f, 1.0f, 1.0f,
            0.0f, 0.0f, 0.0f, 1.0f,
            1.0f, 0.0f, 1.0f, 1.0f
    };

    // -------------------------------------------------------
    // Culori per vertex – RGBA (rosu, verde, albastru, alb)
    // -------------------------------------------------------
    public static float[] squareColorsRGBA = {
            1.0f, 0.0f, 0.0f, 1.0f,
            0.0f, 1.0f, 0.0f, 1.0f,
            0.0f, 0.0f, 1.0f, 1.0f,
            1.0f, 1.0f, 1.0f, 1.0f
    };

    public Square() {
        float vertices[] = {
                -1.0f,  1.0f,
                1.0f,  1.0f,
                -1.0f, -1.0f,
                1.0f, -1.0f
        };

        ByteBuffer vbb = ByteBuffer.allocateDirect(vertices.length * 4);
        vbb.order(ByteOrder.nativeOrder());
        mFVertexBuffer = vbb.asFloatBuffer();
        mFVertexBuffer.put(vertices);
        mFVertexBuffer.position(0);

        ByteBuffer tbb = ByteBuffer.allocateDirect(textureCoords.length * 4);
        tbb.order(ByteOrder.nativeOrder());
        mTextureBuffer = tbb.asFloatBuffer();
        mTextureBuffer.put(textureCoords);
        mTextureBuffer.position(0);
    }

    // Seteaza culorile per vertex
    public void setColors(float[] colors) {
        ByteBuffer cbb = ByteBuffer.allocateDirect(colors.length * 4);
        cbb.order(ByteOrder.nativeOrder());
        mColorBuffer = cbb.asFloatBuffer();
        mColorBuffer.put(colors);
        mColorBuffer.position(0);
    }

    public int createTexture(GL10 gl, Context context, int resource) {
        int[] textures = new int[1];
        Bitmap image = BitmapFactory.decodeResource(context.getResources(), resource);
        gl.glGenTextures(1, textures, 0);
        gl.glBindTexture(GL10.GL_TEXTURE_2D, textures[0]);
        GLUtils.texImage2D(GL10.GL_TEXTURE_2D, 0, image, 0);
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MIN_FILTER, GL10.GL_LINEAR);
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MAG_FILTER, GL10.GL_LINEAR);
        image.recycle();
        return textures[0];
    }

    // -------------------------------------------------------
    // Draw normal cu o textura
    // -------------------------------------------------------
    public void draw(GL10 gl, int textureId) {
        gl.glVertexPointer(2, GL10.GL_FLOAT, 0, mFVertexBuffer);
        gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);

        // Culori per vertex (daca sunt setate)
        if (mColorBuffer != null) {
            gl.glColorPointer(4, GL10.GL_FLOAT, 0, mColorBuffer);
            gl.glEnableClientState(GL10.GL_COLOR_ARRAY);
        }

        gl.glEnable(GL10.GL_TEXTURE_2D);
        gl.glBindTexture(GL10.GL_TEXTURE_2D, textureId);
        gl.glTexCoordPointer(2, GL10.GL_FLOAT, 0, mTextureBuffer);
        gl.glEnableClientState(GL10.GL_TEXTURE_COORD_ARRAY);

        gl.glDrawArrays(GL10.GL_TRIANGLE_STRIP, 0, 4);

        gl.glDisable(GL10.GL_TEXTURE_2D);
        gl.glDisableClientState(GL10.GL_TEXTURE_COORD_ARRAY);
        if (mColorBuffer != null) {
            gl.glDisableClientState(GL10.GL_COLOR_ARRAY);
        }
        gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
    }

    // -------------------------------------------------------
    // Draw cu multitexturing (doua texturi combinate)
    // -------------------------------------------------------
    public void drawMultiTexture(GL10 gl, int tex0, int tex1, float combineMode) {
        gl.glVertexPointer(2, GL10.GL_FLOAT, 0, mFVertexBuffer);
        gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);

        // Unitate textura 0
        gl.glActiveTexture(GL10.GL_TEXTURE0);
        gl.glEnable(GL10.GL_TEXTURE_2D);
        gl.glBindTexture(GL10.GL_TEXTURE_2D, tex0);
        gl.glTexEnvf(GL10.GL_TEXTURE_ENV, GL10.GL_TEXTURE_ENV_MODE, GL10.GL_MODULATE);
        gl.glClientActiveTexture(GL10.GL_TEXTURE0);
        gl.glTexCoordPointer(2, GL10.GL_FLOAT, 0, mTextureBuffer);
        gl.glEnableClientState(GL10.GL_TEXTURE_COORD_ARRAY);

        // Unitate textura 1
        gl.glActiveTexture(GL10.GL_TEXTURE1);
        gl.glEnable(GL10.GL_TEXTURE_2D);
        gl.glBindTexture(GL10.GL_TEXTURE_2D, tex1);
        gl.glTexEnvf(GL10.GL_TEXTURE_ENV, GL10.GL_TEXTURE_ENV_MODE, combineMode);
        gl.glClientActiveTexture(GL10.GL_TEXTURE1);
        gl.glTexCoordPointer(2, GL10.GL_FLOAT, 0, mTextureBuffer);
        gl.glEnableClientState(GL10.GL_TEXTURE_COORD_ARRAY);

        gl.glDrawArrays(GL10.GL_TRIANGLE_STRIP, 0, 4);

        // Curata TEXTURE1
        gl.glActiveTexture(GL10.GL_TEXTURE1);
        gl.glDisable(GL10.GL_TEXTURE_2D);
        gl.glClientActiveTexture(GL10.GL_TEXTURE1);
        gl.glDisableClientState(GL10.GL_TEXTURE_COORD_ARRAY);

        // Curata TEXTURE0
        gl.glActiveTexture(GL10.GL_TEXTURE0);
        gl.glDisable(GL10.GL_TEXTURE_2D);
        gl.glClientActiveTexture(GL10.GL_TEXTURE0);
        gl.glDisableClientState(GL10.GL_TEXTURE_COORD_ARRAY);

        gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
    }
}