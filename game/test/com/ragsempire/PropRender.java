package com.ragsempire;
import android.opengl.GLES20; import java.util.*;
public class PropRender { public static void main(String[] a) throws Exception {
  Renderer r=new Renderer(); r.onSurfaceCreated(null,null); r.onSurfaceChanged(null,1280,640); int errs=0;
  Game g=Game.newGame(66); g.gold=100000; g.active.maxhp=g.active.hp=1e7f; World.Poi[] pr=RouteTest.pair(g); g.capture(pr[0],false); g.capture(pr[1],false); g.openRoute(pr[0],pr[1]);
  g.active.x=pr[0].x+8; g.active.z=pr[0].z; g.active.y=g.world.height(g.active.x,g.active.z); for(int i=0;i<400;i++) g.update(0.05f);
  for(int k=0;k<3;k++){ Game.LordArmy la=new Game.LordArmy(); la.x=g.active.x+10+k*6; la.z=g.active.z+12; la.tx=la.x+60; la.tz=la.z; la.from=k; la.to=3; la.size=10+k; la.destId=pr[1].id; g.lordArmies.add(la); }
  for(int lk=0;lk<18;lk++) g.lootPop(g.active.x,g.active.y+1,g.active.z,lk,lk);
  for(int ci=0;ci<Defs.FOE.length;ci++){ Game.Unit w=g.makeFoe(ci,3,g.active.x+5+ci,g.active.z+5); w.inWorld=true; g.units.add(w); }
  r.game=g; r.titleMode=false; int carts=g.cartCount(g.routes.get(0)); long d0=GLES20.draws;
  for(int f=0;f<600;f++){ try{ g.update(0.05f); g.active.hp=g.active.maxhp; r.onDrawFrame(null); if(GLES20.problem!=null){ errs++; System.out.println("GL "+GLES20.problem); GLES20.problem=null; } }catch(Throwable t){ errs++; t.printStackTrace(); break; } }
  System.out.println("carts="+carts+" armies="+g.lordArmies.size()+" draws="+(GLES20.draws-d0)+" errors="+errs); } }
