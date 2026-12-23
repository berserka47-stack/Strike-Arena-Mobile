package com.strikearena.mobile;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class VillageRenderer implements GLSurfaceView.Renderer {
    private final float[] projection=new float[16], view=new float[16], model=new float[16], mvp=new float[16], vp=new float[16];
    private int program, posHandle, colorHandle, mvpHandle;
    private FloatBuffer cube;
    private volatile float moveX, moveZ, yaw=0, px=0, pz=0;
    private long lastFrame;
    private final float[] vertices = {
      -1,-1,1, 1,-1,1, 1,1,1, -1,-1,1, 1,1,1, -1,1,1,
      1,-1,-1, -1,-1,-1, -1,1,-1, 1,-1,-1, -1,1,-1, 1,1,-1,
      -1,-1,-1, -1,-1,1, -1,1,1, -1,-1,-1, -1,1,1, -1,1,-1,
      1,-1,1, 1,-1,-1, 1,1,-1, 1,-1,1, 1,1,-1, 1,1,1,
      -1,1,1, 1,1,1, 1,1,-1, -1,1,1, 1,1,-1, -1,1,-1,
      -1,-1,-1, 1,-1,-1, 1,-1,1, -1,-1,-1, 1,-1,1, -1,-1,1
    };
    public void setMove(float x,float z){moveX=x;moveZ=z;}
    public void turn(float amount){yaw+=amount;}
    @Override public void onSurfaceCreated(GL10 gl,EGLConfig config){
      GLES20.glClearColor(0.48f,0.72f,0.91f,1); GLES20.glEnable(GLES20.GL_DEPTH_TEST);
      String vs="attribute vec4 aPosition; uniform mat4 uMVP; void main(){gl_Position=uMVP*aPosition;}";
      String fs="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
      int v=shader(GLES20.GL_VERTEX_SHADER,vs), f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
      program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,v); GLES20.glAttachShader(program,f); GLES20.glLinkProgram(program);
      posHandle=GLES20.glGetAttribLocation(program,"aPosition"); colorHandle=GLES20.glGetUniformLocation(program,"uColor"); mvpHandle=GLES20.glGetUniformLocation(program,"uMVP");
      ByteBuffer bb=ByteBuffer.allocateDirect(vertices.length*4).order(ByteOrder.nativeOrder()); cube=bb.asFloatBuffer(); cube.put(vertices).position(0);
      lastFrame=System.nanoTime();
    }
    private int shader(int type,String src){int s=GLES20.glCreateShader(type); GLES20.glShaderSource(s,src); GLES20.glCompileShader(s); return s;}
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h); Matrix.perspectiveM(projection,0,68,(float)w/h,0.1f,150f);}
    @Override public void onDrawFrame(GL10 gl){
      GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
      long now=System.nanoTime(); float dt=Math.min(0.05f,(now-lastFrame)/1000000000f); lastFrame=now;
      float a=(float)Math.toRadians(yaw);
      px += (float)(Math.sin(a)*moveZ + Math.cos(a)*moveX)*3.0f*dt;
      pz += (float)(Math.cos(a)*moveZ - Math.sin(a)*moveX)*3.0f*dt;
      px=Math.max(-22,Math.min(22,px)); pz=Math.max(-22,Math.min(22,pz));
      float eyeX=px, eyeZ=pz;
      Matrix.setLookAtM(view,0,eyeX,1.72f,eyeZ, eyeX+(float)Math.sin(a),1.52f,eyeZ+(float)Math.cos(a),0,1,0);
      Matrix.multiplyMM(vp,0,projection,0,view,0);
      // Rolling green terrain and a village square
      draw(0,-1.15f,0,48,0.15f,48,0.25f,0.49f,0.27f);
      draw(0,-0.96f,0,3.2f,0.035f,46,0.60f,0.53f,0.42f);
      draw(0,-0.94f,0,46,0.025f,2.2f,0.60f,0.53f,0.42f);
      // Distant hills
      for(int i=-3;i<=3;i++) draw(i*13f,1.1f,-31,8,3.2f,5,0.29f,0.48f,0.30f);
      // Main houses with roofs, doors, windows and porches
      for(int i=-2;i<=2;i++){
        float x=i*8.0f;
        house(x,-8,0.84f,0.72f,0.49f);
        house(x,8,0.78f,0.67f,0.43f);
      }
      // Trees lining the village and small garden clusters
      for(int i=-3;i<=3;i++){
        tree(-13+i*4.0f,-2+(i%2)*3);
        tree(13+i*4.0f,3-(i%2)*3);
      }
      // Street lamps and wooden fences
      for(int i=-2;i<=2;i++){
        lamp(-5+i*5.0f,-1.0f);
        fence(-10+i*5.0f,4.5f);
      }
      // Fountain in the central square
      draw(0,-0.65f,0,1.45f,0.22f,1.45f,0.67f,0.68f,0.64f);
      draw(0,-0.28f,0,0.9f,0.16f,0.9f,0.25f,0.65f,0.78f);
      draw(0,0.12f,0,0.16f,0.28f,0.16f,0.35f,0.73f,0.88f);
      // Stone details along the paths
      for(int i=-5;i<=5;i++){
        draw(i*2.4f,-0.82f,2.0f,0.20f,0.045f,0.20f,0.70f,0.68f,0.59f);
      }
    }
    private void house(float x,float z,float wall,float roof,float tone){
      draw(x,0.0f,z,2.0f,1.45f,2.0f,tone,0.57f,0.39f);
      draw(x,1.62f,z,2.28f,0.48f,2.28f,0.48f,0.20f,0.16f);
      draw(x,1.8f,z-2.04f,0.42f,0.86f,0.07f,0.28f,0.17f,0.12f);
      draw(x-1.0f,0.28f,z-2.05f,0.42f,0.42f,0.08f,0.32f,0.67f,0.78f);
      draw(x+1.0f,0.28f,z-2.05f,0.42f,0.42f,0.08f,0.32f,0.67f,0.78f);
      draw(x, -0.48f,z-2.22f,0.72f,0.08f,0.55f,0.49f,0.34f,0.23f);
      draw(x-1.45f,-0.64f,z-2.0f,0.12f,0.42f,0.12f,0.35f,0.25f,0.17f);
      draw(x+1.45f,-0.64f,z-2.0f,0.12f,0.42f,0.12f,0.35f,0.25f,0.17f);
    }
    private void tree(float x,float z){
      draw(x,0.35f,z,0.22f,1.0f,0.22f,0.34f,0.23f,0.13f);
      draw(x,1.55f,z,1.0f,1.15f,1.0f,0.13f,0.39f,0.18f);
      draw(x+0.22f,2.05f,z-0.1f,0.62f,0.72f,0.62f,0.18f,0.48f,0.21f);
    }
    private void lamp(float x,float z){
      draw(x,0.15f,z,0.07f,1.25f,0.07f,0.18f,0.19f,0.20f);
      draw(x,1.42f,z,0.28f,0.20f,0.28f,0.96f,0.79f,0.43f);
      draw(x,1.72f,z,0.36f,0.06f,0.36f,0.20f,0.21f,0.22f);
    }
    private void fence(float x,float z){
      draw(x, -0.18f,z,2.2f,0.08f,0.08f,0.43f,0.27f,0.15f);
      draw(x, -0.58f,z,2.2f,0.08f,0.08f,0.43f,0.27f,0.15f);
      for(int i=-2;i<=2;i++) draw(x+i*0.85f,-0.35f,z,0.07f,0.42f,0.07f,0.48f,0.31f,0.17f);
    }
    private void draw(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b){
      Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz); Matrix.multiplyMM(mvp,0,vp,0,model,0);
      GLES20.glUseProgram(program); GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0); GLES20.glUniform4f(colorHandle,r,g,b,1);
      GLES20.glEnableVertexAttribArray(posHandle); GLES20.glVertexAttribPointer(posHandle,3,GLES20.GL_FLOAT,false,0,cube);
      GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36); GLES20.glDisableVertexAttribArray(posHandle);
    }
}
