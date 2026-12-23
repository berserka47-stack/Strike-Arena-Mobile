package com.strikearena.mobile;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class VillageView extends GLSurfaceView {
    private final VillageRenderer renderer;
    private float lastX, lastY;
    public VillageView(Context context) {
        super(context);
        setEGLContextClientVersion(2);
        renderer = new VillageRenderer();
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }
    public void setMove(float x, float z) { renderer.setMove(x, z); }
    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) { lastX=e.getX(); lastY=e.getY(); return true; }
        if (e.getAction() == MotionEvent.ACTION_MOVE) {
            float dx=e.getX()-lastX; renderer.turn(dx * 0.25f); lastX=e.getX(); lastY=e.getY(); return true;
        }
        return true;
    }
}
