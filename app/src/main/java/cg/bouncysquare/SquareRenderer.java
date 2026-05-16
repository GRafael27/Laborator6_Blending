package cg.bouncysquare;

import android.content.Context;
import android.opengl.GLSurfaceView;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class SquareRenderer implements GLSurfaceView.Renderer {

    private Square mSquare;
    private Context context;
    private float mTransY = 0.0f;

    private int mTexture0; // hedly.png = jerry
    private int mTexture1; // splash.png = tom

    public SquareRenderer(Context context) {
        this.context = context;
        this.mSquare = new Square();
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        gl.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        mTexture0 = mSquare.createTexture(gl, context, R.drawable.hedly);
        mTexture1 = mSquare.createTexture(gl, context, R.drawable.splash);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        gl.glViewport(0, 0, width, height);
        gl.glMatrixMode(GL10.GL_PROJECTION);
        gl.glLoadIdentity();
        gl.glOrthof(-1.0f, 1.0f, -1.0f, 1.0f, -1.0f, 1.0f);
        gl.glMatrixMode(GL10.GL_MODELVIEW);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();

        // ================================================================
        // ALEGE EXPERIMENTUL – decomenteaza sectiunea dorita si
        // comenteaza celelalte
        // ================================================================

        // EXPERIMENT 1 – Alpha Blending standard (SRC_ALPHA)
        experiment1_alphaBlending(gl);

        // EXPERIMENT 2 – GL_ONE / GL_ONE (intensitate maxima)
        // experiment2_blendOne(gl);

        // EXPERIMENT 3 – Ambele pătrate cu alpha=0.5
        // experiment3_halfAlpha(gl);

        // EXPERIMENT 4 – glColorMask (blocheaza canalul verde)
        // experiment4_colorMask(gl);

        // EXPERIMENT 5 – Multitexturing GL_MODULATE
        // experiment5_multiTexture(gl, GL10.GL_MODULATE);

        // EXPERIMENT 5b – Multitexturing GL_ADD
        // experiment5_multiTexture(gl, GL10.GL_ADD);

        // EXPERIMENT 5c – Multitexturing GL_DECAL
        // experiment5_multiTexture(gl, GL10.GL_DECAL);

        mTransY += 0.03f;
    }

    // ================================================================
    // Implementari experimente
    // ================================================================

    private void experiment1_alphaBlending(GL10 gl) {
        gl.glEnable(GL10.GL_BLEND);
        gl.glBlendFunc(GL10.GL_SRC_ALPHA, GL10.GL_ONE_MINUS_SRC_ALPHA);

        // Jerry – complet opac, miscare sus-jos
        gl.glLoadIdentity();
        gl.glTranslatef(0.0f, (float) Math.sin(mTransY) * 0.4f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        mSquare.draw(gl, mTexture0);

        // Tom – 75% opac, miscare stanga-dreapta
        gl.glLoadIdentity();
        gl.glTranslatef((float) Math.sin(mTransY) * 0.4f, 0.0f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 0.75f);
        mSquare.draw(gl, mTexture1);

        gl.glDisable(GL10.GL_BLEND);
    }

    private void experiment2_blendOne(GL10 gl) {
        gl.glEnable(GL10.GL_BLEND);
        gl.glBlendFunc(GL10.GL_ONE, GL10.GL_ONE);

        gl.glLoadIdentity();
        gl.glTranslatef(0.0f, (float) Math.sin(mTransY) * 0.4f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        mSquare.draw(gl, mTexture0);

        gl.glLoadIdentity();
        gl.glTranslatef((float) Math.sin(mTransY) * 0.4f, 0.0f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        mSquare.draw(gl, mTexture1);

        gl.glDisable(GL10.GL_BLEND);
    }

    private void experiment3_halfAlpha(GL10 gl) {
        gl.glEnable(GL10.GL_BLEND);
        gl.glBlendFunc(GL10.GL_SRC_ALPHA, GL10.GL_ONE_MINUS_SRC_ALPHA);

        gl.glLoadIdentity();
        gl.glTranslatef(0.0f, (float) Math.sin(mTransY) * 0.4f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 0.5f);
        mSquare.draw(gl, mTexture0);

        gl.glLoadIdentity();
        gl.glTranslatef((float) Math.sin(mTransY) * 0.4f, 0.0f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 0.5f);
        mSquare.draw(gl, mTexture1);

        gl.glDisable(GL10.GL_BLEND);
    }

    private void experiment4_colorMask(GL10 gl) {
        gl.glEnable(GL10.GL_BLEND);
        gl.glBlendFunc(GL10.GL_ONE, GL10.GL_ONE);

        gl.glLoadIdentity();
        gl.glTranslatef(0.0f, (float) Math.sin(mTransY) * 0.4f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 0.0f, 1.0f); // galben
        mSquare.draw(gl, mTexture0);

        // Blocheaza canalul verde
        gl.glColorMask(true, false, true, true);

        gl.glLoadIdentity();
        gl.glTranslatef((float) Math.sin(mTransY) * 0.4f, 0.0f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        mSquare.draw(gl, mTexture1);

        // Reseteaza color mask
        gl.glColorMask(true, true, true, true);
        gl.glDisable(GL10.GL_BLEND);
    }

    private void experiment5_multiTexture(GL10 gl, float combineMode) {
        gl.glLoadIdentity();
        gl.glTranslatef(0.0f, (float) Math.sin(mTransY) * 0.4f, 0.0f);
        gl.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);

        // Combina jerry (tex0) cu tom (tex1)
        mSquare.drawMultiTexture(gl, mTexture0, mTexture1, combineMode);
    }
}