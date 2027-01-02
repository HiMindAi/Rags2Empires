package com.ragsempire;
import android.opengl.GLES20; import java.util.*;
public class GlFuzz { static int fishDraws;
  static int errs=0; static Set<String> seen=new TreeSet<>();
  static void err(String ctx,Throwable t){ errs++; String k=t.toString()+(t.getStackTrace().length>0?t.getStackTrace()[0]:""); if(seen.add(k)){ System.out.println("GL ERROR ["+ctx+"] "+t); for(int i=0;i<Math.min(6,t.getStackTrace().length);i++) System.out.println("    at "+t.getStackTrace()[i]); } }
  public static void main(String[] a) throws Exception {
    if(System.getProperty("tex")!=null) Art.src=pp->new java.io.FileInputStream("/home/claude/rpg/art_out/"+pp.substring(4));
    Renderer r=new Renderer(); r.onSurfaceCreated(null,null); if(System.getProperty("tex")!=null&&!r.texturedShader) throw new RuntimeException("textured shader not active"); r.onSurfaceChanged(null,1280,640);
    long frames=0; Random rnd=new Random(3);
    // title / preview world
    r.titleMode=true; r.game=null; for(int i=0;i<200;i++){ try{ r.onDrawFrame(null); frames++; }catch(Throwable t){ err("title",t); } }
    for(int round=0;round<4;round++){
      Game g=UiFuzz.richGame(40+round); r.game=g; r.titleMode=false; { java.util.Random rr=new java.util.Random(round); for(int q=0;q<5;q++){ int idx=-1; for(int t=0;t<Relics.N;t++){ int i=(t+round*3+q*5)%Relics.N; if(Relics.slot(i)==q){ idx=i; break; } } if(idx>=0) g.active.gear[q]=Relics.make(rr,idx,20); } if(round%3==0){ Item lg=Item.gen(rr,12,0,5); lg.legend=2; g.active.gear[0]=lg; } } { g.active.sk[Trees.R_THRALL]=1; g.active.sk[Trees.K_SHIFT]=1; for(int q=0;q<3;q++) g.necro.raiseAt(g.active.team,q%2==0?Defs.WOLF:-1,1+q%3,3,g.active.x+q,g.active.z,null); { Necro.Shape sp=new Necro.Shape(); sp.cls=round%Defs.LEG0; if(!Necro.raisable(sp.cls)) sp.cls=Defs.WOLF; sp.level=3; g.necro.shapesOf(g.active).add(sp); if(round%2==0) g.necro.shift(g.active); }  g.active.sk[Trees.B_BOND]=3; g.active.sk[Trees.B_TAME]=1; for(int q=0;q<Beasts.TAMEABLE.length&&q<3;q++){ Beasts.Rec br=new Beasts.Rec(); br.id=800+q+round*5; br.cls=Beasts.TAMEABLE[(q+round*3)%Beasts.TAMEABLE.length]; br.level=4; br.name="GlBeast"+q; br.owner=g.active.name; g.beasts.list.add(br); } g.beasts.nextId=2000; g.beasts.tick(1f); } g.time=round*120f; { Sea.Ship fl=g.sea.newShip(Sea.FLAG,0,g.active.x+8,g.active.z,0.5f); fl.flag=true; g.sea.flagship=fl; g.sea.hasFlagship=true; for(int t=0;t<Sea.NT;t++){ Sea.Ship s=g.sea.newShip(t,t%3==0?1:0,g.active.x+10+t*6,g.active.z+10,t*0.6f); s.ghost=t==3; s.lvl=4; if(t==8) s.sink=1.5f; } for(int k=0;k<5;k++){ Bases.Camp cc=new Bases.Camp(); cc.id=k+1; cc.type=k; cc.lv=1+k%3; cc.x=g.active.x+25+k*4; cc.z=g.active.z-20; cc.name="C"+k; g.bases.camps.add(cc); } { Sea.Ship lg=g.sea.newShip(Sea.HULK,1,g.active.x-14,g.active.z+12,1f); lg.legend=2; lg.name="The Leviathan"; lg.lvl=10; Sea.Ship ga=g.sea.newShip(Sea.MOWAR,1,g.active.x-30,g.active.z+22,2f); ga.legend=1; ga.ghost=true; Sea.Ship el=g.sea.newShip(Sea.GALLEON,0,g.active.x+20,g.active.z+14,0.5f); el.elite=2; } g.sea.fireBroadside(); Sea.Ball bl=new Sea.Ball(); bl.x=g.active.x; bl.y=2; bl.z=g.active.z; bl.life=2; g.sea.balls.add(bl); g.sea.boarding=null; for(int rx=-8;rx<=8&&g.arenaPoi==null;rx++)for(int rz=-8;rz<=8&&g.arenaPoi==null;rz++){ World.Poi pp=g.world.poiOfRegion(rx,rz); if(pp!=null&&pp.name!=null) g.arenaPoi=pp; } g.arenaWave=2; g.arenaNaval=true; g.arenaFloor=1.2f; g.world.basin=new float[]{g.active.x,g.active.z,Game.ARENA_R,1.2f,1f}; g.arenaCx=g.active.x; g.arenaCz=g.active.z; g.arenaCheer=2f; }
      for(int f=0;f<2500;f++){
        if(f%400==0) g.spawnMerchant();
        if(f%50==0){ World.Feature fb=new World.Feature(); fb.kind=Game.FISH; fb.x=g.active.x+3; fb.z=g.active.z; fb.y=0; g.gatherTarget=fb; g.gathering=(f/50)%2==0; g.gatherProg=(f%100)/100f; fishDraws++; }
        try{
          r.commandView=g.command=(f/400)%3==1; r.atlasOpen=(f/400)%3==2; if(r.atlasOpen) g.command=true;
          g.inX=(float)Math.sin(f*0.02); g.inZ=(float)Math.cos(f*0.013); g.attackHeld=(f/50)%3==0; g.camYaw+=0.01f*(float)Math.sin(f*0.05); r.camPitch=0.2f+0.9f*Math.abs((float)Math.sin(f*0.003)); r.panX=r.commandView?(float)Math.sin(f*0.01)*40:0; r.panZ=0;
          if(f==1){ for(Game.Unit hh:g.roster){ hh.arc=6; hh.eng=6; Lore L0=g.lore; int[] rt={0,8,9,1,2,11,3,10,4,6}; for(int q:rt) L0.equip(hh,L0.give(0,q,4),-1); for(int q=0;q<8;q++) L0.equip(hh,L0.give(1,q,4),-1); } }
          if(f%400==200){ int rx=World.floorDiv(g.active.x,World.REG),rz=World.floorDiv(g.active.z,World.REG); g.world.setTerra(rx,rz,((f/400)%5==4)?-1:Wonders.BIOMES[(f/400)%Wonders.BIOMES.length]); g.wonders.dirtyRegion(rx,rz); g.weather.setRegion(Game.regionKey(g.active.x,g.active.z),(f/400)%5,60f); }
          if(f%300==100){ for(String sf:Legacy.LM) g.folk.done.add("flag:"+sf.split("\\|")[0]); ArrayList<float[]> lms=g.folk.legacy.landmarks(10f); if(!lms.isEmpty()){ float[] lm0=lms.get((f/300)%lms.size()); g.active.x=lm0[0]+6f; g.active.z=lm0[2]+6f; g.active.y=g.world.height(g.active.x,g.active.z); } }
          if(f%150==0){ g.weather.set(Weather.RAIN+((f/150)%3),999f); g.weather.level=0.9f; if((f/150)%4==3) g.weather.set(Weather.CLEAR,999f); }
          if(f%23==0){ for(int id:g.lore.abilities(g.active)){ g.active.mana=200f; g.active.heat=0f; g.lore.cast(g.active,id); } }
          if(f%97==0) g.castSkill(g.active,rnd.nextInt(2)); if(f%301==0) g.switchHero(1); if(f%500==250&&!g.owned.isEmpty()){ World.Poi p=g.findPoi(g.owned.keySet().iterator().next()); g.orderMove(g.teams.get(rnd.nextInt(g.teams.size())),p.x+rnd.nextInt(400)-200,p.z+rnd.nextInt(400)-200); }
          if(f%700==5) g.time+=100; if(f%450==0) g.simSpeed=1+rnd.nextInt(4);
          if(f%5==0){ for(Game.Unit au:g.units){ if(au.kind==2&&rnd.nextInt(6)!=0) continue; au.cstep=rnd.nextInt(3); if(rnd.nextInt(3)==0) au.attackAnim=Game.ATK_ANIM*rnd.nextFloat(); int m=rnd.nextInt(11); if(m>=9){ au.drinkT=0.6f; if(m==10){ au.riding=true; au.attackAnim=0.3f; } continue; } if(m==0) au.celT=1f; else if(m==1) au.stun=0.8f; else if(m==2) au.blockHeld=true; else if(m==3){ au.actT=0.3f; au.actKind=rnd.nextInt(7); } else if(m==4) au.sneak=!au.sneak; else if(m==5) au.exitT=0.5f; else if(m==6){ au.enterT=0.4f; au.swim=true; } else if(m==7) au.recT=0.2f; else { au.swim=false; au.windT=0.5f; } } }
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
