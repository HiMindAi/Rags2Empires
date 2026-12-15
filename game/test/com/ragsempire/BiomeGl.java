package com.ragsempire;
import android.opengl.GLES20;
public class BiomeGl { public static void main(String[] a) throws Exception {
  Renderer r=new Renderer(); r.onSurfaceCreated(null,null); r.onSurfaceChanged(null,1280,640); int errs=0;
  for(int b=World.B_SWAMP;b<=World.B_FEY;b++){ Game g=Game.newGame(5); World w=g.world; float[] at=null;
    outer: for(int i=-120;i<120;i++)for(int j=-120;j<120;j++){ float x=i*30f,z=j*30f; if(w.biome(x,z)==b&&w.biome(x+20,z)==b&&w.biome(x,z+20)==b&&w.biome(x-20,z)==b&&w.walkable(x,z)){ at=new float[]{x,z}; break outer; } }
    g.active.x=at[0]; g.active.z=at[1]; g.active.y=w.height(at[0],at[1]); r.game=g; r.titleMode=false; long v0=GLES20.draws;
    for(int f=0;f<120;f++){ try{ g.inX=(float)Math.sin(f*0.1); g.inZ=1; g.update(0.05f); r.onDrawFrame(null); if(GLES20.problem!=null){ System.out.println("GL problem "+GLES20.problem); GLES20.problem=null; errs++; } }catch(Throwable t){ errs++; t.printStackTrace(); break; } }
    System.out.println(Terrain.name(b)+": terr="+Terrain.name(g.active.terr)+" draws="+(GLES20.draws-v0)); }
  System.out.println("errors="+errs); } }
