package com.ragsempire;
import android.opengl.GLES20; import java.util.*;
public class GlFuzz { static int fishDraws;
  static int errs=0; static Set<String> seen=new TreeSet<>();
  static void err(String ctx,Throwable t){ errs++; String k=t.toString()+(t.getStackTrace().length>0?t.getStackTrace()[0]:""); if(seen.add(k)){ System.out.println("GL ERROR ["+ctx+"] "+t); for(int i=0;i<Math.min(6,t.getStackTrace().length);i++) System.out.println("    at "+t.getStackTrace()[i]); } }
  public static void main(String[] a) throws Exception {
    Renderer r=new Renderer(); r.onSurfaceCreated(null,null); r.onSurfaceChanged(null,1280,640);
    long frames=0; Random rnd=new Random(3);
    // title / preview world
    r.titleMode=true; r.game=null; for(int i=0;i<200;i++){ try{ r.onDrawFrame(null); frames++; }catch(Throwable t){ err("title",t); } }
    for(int round=0;round<4;round++){
      Game g=UiFuzz.richGame(40+round); r.game=g; r.titleMode=false; g.time=round*120f;
      for(int f=0;f<2500;f++){
        if(f%400==0) g.spawnMerchant();
        if(f%50==0){ World.Feature fb=new World.Feature(); fb.kind=Game.FISH; fb.x=g.active.x+3; fb.z=g.active.z; fb.y=0; g.gatherTarget=fb; g.gathering=(f/50)%2==0; g.gatherProg=(f%100)/100f; fishDraws++; }
        try{
          r.commandView=g.command=(f/400)%3==1; r.atlasOpen=(f/400)%3==2; if(r.atlasOpen) g.command=true;
          g.inX=(float)Math.sin(f*0.02); g.inZ=(float)Math.cos(f*0.013); g.attackHeld=(f/50)%3==0; g.camYaw+=0.01f*(float)Math.sin(f*0.05); r.camPitch=0.2f+0.9f*Math.abs((float)Math.sin(f*0.003)); r.panX=r.commandView?(float)Math.sin(f*0.01)*40:0; r.panZ=0;
          if(f%97==0) g.castSkill(g.active,rnd.nextInt(2)); if(f%301==0) g.switchHero(1); if(f%500==250&&!g.owned.isEmpty()){ World.Poi p=g.findPoi(g.owned.keySet().iterator().next()); g.orderMove(g.teams.get(rnd.nextInt(g.teams.size())),p.x+rnd.nextInt(400)-200,p.z+rnd.nextInt(400)-200); }
          if(f%700==5) g.time+=100; if(f%450==0) g.simSpeed=1+rnd.nextInt(4);
          r.onDrawFrame(null); frames++;
          if(GLES20.problem!=null){ err("gl state",new RuntimeException(GLES20.problem)); GLES20.problem=null; }
          // project a screen point to ground (command tap path)
          if(f%200==0){ float[] gp=r.screenToGround(640,320,g.active.y); if(r.commandView&&gp!=null&&(Float.isNaN(gp[0])||Float.isNaN(gp[1]))) err("screenToGround",new RuntimeException("NaN")); }
        }catch(Throwable t){ err("round "+round+" frame "+f,t); }
      }
      Renderer.HudData h=r.hud; System.out.println("round "+round+" ok: hud bars="+(h==null?-1:h.bars.size())+" marks="+(h==null?-1:h.marks.size())+" units="+g.units.size()+" teams="+g.teams.size());
    }
    System.out.println("frames="+frames+" gl draws="+GLES20.draws+" verts="+GLES20.verts+" buffers alive="+GLES20.buffersAlive+" fishForced="+fishDraws+" errors="+errs);
  }
}
