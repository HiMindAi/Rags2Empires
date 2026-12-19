package com.ragsempire;
import java.util.*;
public class Duel { public static void main(String[] a){ Game g=Game.newGame(31); Sea s=g.sea; g.update(0.05f); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; Game.Unit h=g.active;
  float[] c=null; for(int r=0;r<900&&c==null;r+=12) for(int i=0;i<40&&c==null;i++){ double an=i*0.157+r*0.01; float x=(float)Math.cos(an)*r,z=(float)Math.sin(an)*r; if(g.world.terrainHeight(x,z)>0.4f){ float[] ws=s.waterSpot(x,z,40f); if(ws!=null&&Math.hypot(ws[0]-x,ws[1]-z)<26) c=new float[]{x,z,ws[0],ws[1]}; } }
  s.hasFlagship=true; s.qStage=3; h.x=h.team.x=c[0]; h.z=h.team.z=c[1]; g.update(0.05f); s.summon(); Sea.Ship f=s.flagship; h.x=f.x+2; h.z=f.z; s.takeHelm();
  // open water east/west? find pirate spot ~70 m away in deep water
  Sea.Ship e=null; for(int i=0;i<40&&e==null;i++){ double an=i*0.157; float x=f.x+(float)Math.cos(an)*70,z=f.z+(float)Math.sin(an)*70; if(s.deep(x,z)&&s.deep(x+8,z)&&s.deep(x,z+8)) { e=s.newShip(Sea.BRIG,1,x,z,0); e.lvl=3; e.maxhp=e.hp=420; } }
  System.out.println("pirate at "+(e==null?"none":Math.hypot(e.x-f.x,e.z-f.z)+" m"));
  for(int i=0;i<3600;i++){ // player keeps the helm still but fires when able
    if(i%20==0) s.fireBroadside(); g.update(0.05f); if(i%300==0) System.out.printf("t=%ds dist=%.0f pirate hp=%.0f hd=%.2f sp=%.1f | flag hp=%.0f balls=%d%n",i/20,Math.hypot(e.x-f.x,e.z-f.z),e.hp,e.hd,e.sp,f.hp,s.balls.size()); if(e.hp<=0) break; } } }
