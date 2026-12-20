package com.ragsempire;
import java.util.*;
public class HarborTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  int tested=0;
  for(int seed:new int[]{55,8,31,3,12,21}){ if(tested>=2) break;
   Game g=Game.newGame(seed); g.gold=100000; Sea sea=g.sea; World.Poi poi=null; float[] w=null;
   for(int rx=-14;rx<=14&&poi==null;rx++)for(int rz=-14;rz<=14&&poi==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p==null||p.name==null||p.type!=World.T_FORT) continue; if(!sea.coastal(p)) continue; float[] ws=sea.waterSpot(p.x,p.z,60f); if(ws!=null&&sea.portWater(p)!=null){ poi=p; w=ws; } }
   if(poi==null){ System.out.println("seed "+seed+": no coastal fort, skipped"); continue; } tested++;
   sea.hasFlagship=true; sea.qStage=3; Sea.Ship fl=sea.newShip(Sea.FLAG,0,w[0],w[1],0); fl.flag=true; fl.maxhp=sea.maxHpOf(fl)*10f; fl.hp=fl.maxhp; sea.flagship=fl; sea.sailing=true; g.active.x=w[0]; g.active.z=w[1]; g.active.team.x=w[0]; g.active.team.z=w[1];
   for(int i=0;i<400;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } g.update(0.05f); sea.tick(0.05f); fl.sp=0; fl.hp=fl.maxhp; }
   int n=0; for(Sea.Ship s:sea.ships) if(poi.id.equals(s.harbor)) n++; chk(n>=1,"guard ships sortie "+poi.name+" n="+n);
   int total=sea.ships.size(); chk(sea.sortie(poi,5,3)==0,"cooldown stops a second sortie");
   int gold0=g.gold; int hb0=sea.harborsBroken; for(Sea.Ship s:new ArrayList<>(sea.ships)) if(poi.id.equals(s.harbor)){ sea.hit(s,s.hp*5f+100f,0,s.x,1f,s.z); }
   for(int q=0;q<40;q++) sea.tick(0.05f); chk(sea.harborsBroken==hb0+1,"harbour broken counted"); chk(g.gold>gold0,"bounty paid");
   // blockade: guards gone, hold position near the port
   sea.blockPulse.clear(); int g1=g.gold; float hpS=0; for(Game.Unit u:g.garrisons.get(poi.id)) if(!u.boss) hpS+=u.hp; for(int i=0;i<1300;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } sea.tick(0.05f); fl.sp=0; fl.hp=fl.maxhp; for(Sea.Ship q:new ArrayList<>(sea.ships)) if(poi.id.equals(q.harbor)) sea.ships.remove(q); }
   Integer bp=sea.blockPulse.get(poi.id); chk(bp!=null&&bp>=1&&bp<=3,"blockade pulses "+bp); chk(g.gold>g1,"blockade pays"); float hpE=0; for(Game.Unit u:g.garrisons.get(poi.id)) if(!u.boss) hpE+=u.hp; chk(hpE<hpS,"garrison weakened");
   Game l=Game.load(g.save()); chk(l!=null&&l.sea.harborsBroken==sea.harborsBroken,"persisted"); chk(l!=null&&l.sea.blockPulse.equals(sea.blockPulse),"blockade persisted");
  }
  chk(tested>0,"at least one coastal fort");
  System.out.println("FAILS="+f); } }
