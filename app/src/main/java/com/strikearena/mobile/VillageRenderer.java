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
      GLES20.glClearColor(0.47f,0.72f,0.86f,1); GLES20.glEnable(GLES20.GL_DEPTH_TEST);
      String vs="attribute vec4 aPosition; uniform mat4 uMVP; void main(){gl_Position=uMVP*aPosition;}";
      String fs="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
      int v=shader(GLES20.GL_VERTEX_SHADER,vs), f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
      program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,v); GLES20.glAttachShader(program,f); GLES20.glLinkProgram(program);
      posHandle=GLES20.glGetAttribLocation(program,"aPosition"); colorHandle=GLES20.glGetUniformLocation(program,"uColor"); mvpHandle=GLES20.glGetUniformLocation(program,"uMVP");
      ByteBuffer bb=ByteBuffer.allocateDirect(vertices.length*4).order(ByteOrder.nativeOrder()); cube=bb.asFloatBuffer(); cube.put(vertices).position(0);
    }
    private int shader(int type,String src){int s=GLES20.glCreateShader(type); GLES20.glShaderSource(s,src); GLES20.glCompileShader(s); return s;}
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h); Matrix.perspectiveM(projection,0,65,(float)w/h,0.1f,100f);}
    @Override public void onDrawFrame(GL10 gl){
      GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
      float a=(float)Math.toRadians(yaw); px += (float)(Math.sin(a)*moveZ + Math.cos(a)*moveX)*0.045f; pz += (float)(Math.cos(a)*moveZ - Math.sin(a)*moveX)*0.045f;
      float eyeX=px, eyeZ=pz;
      Matrix.setLookAtM(view,0,eyeX,1.7f,eyeZ, eyeX+(float)Math.sin(a),1.5f,eyeZ+(float)Math.cos(a),0,1,0);
      Matrix.multiplyMM(vp,0,projection,0,view,0);
      draw(0,-1,0,30,0.15f,30,0.24f,0.48f,0.27f);
      // Village lane and small houses
      draw(0,-0.91f,0,3,0.035f,28,0.48f,0.43f,0.34f);
      for(int i=-4;i<=4;i+=2){
        draw(i*2f,0.0f,-7,2.2f,1.7f,2.2f,0.82f,0.68f,0.48f);
        draw(i*2f,1.9f,-7,2.35f,0.65f,2.35f,0.55f,0.20f,0.16f);
        draw(i*2f,0.0f,7,2.2f,1.7f,2.2f,0.78f,0.73f,0.58f);
        draw(i*2f,1.9f,7,2.35f,0.65f,2.35f,0.42f,0.17f,0.15f);
      }
      draw(-8,0.5f,-1,0.35f,2.4f,0.35f,0.25f,0.48f,0.22f);
      draw(-8,2.8f,-1,1.1f,0.7f,1.1f,0.16f,0.38f,0.18f);
      draw(8,0.5f,2,0.35f,2.4f,0.35f,0.25f,0.48f,0.22f);
      draw(8,2.8f,2,1.1f,0.7f,1.1f,0.16f,0.38f,0.18f);
    }
    private void draw(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b){
      Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz); Matrix.multiplyMM(mvp,0,vp,0,model,0);
      GLES20.glUseProgram(program); GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0); GLES20.glUniform4f(colorHandle,r,g,b,1);
      GLES20.glEnableVertexAttribArray(posHandle); GLES20.glVertexAttribPointer(posHandle,3,GLES20.GL_FLOAT,false,0,cube);
      GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36); GLES20.glDisableVertexAttribArray(posHandle);
    }
}
