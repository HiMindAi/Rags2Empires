package com.ragsempire;
import java.util.*;
public class ShoreTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  int tested=0;
  for(int seed:new int[]{55,8,31}){ if(tested>=2) break;
   Game g=Game.newGame(seed); g.gold=100000; Sea sea=g.sea; World.Poi poi=null; float[] w=null;
   for(int rx=-14;rx<=14&&poi==null;rx++)for(int rz=-14;rz<=14&&poi==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p==null||p.name==null||p.type!=World.T_FORT&&p.type!=World.T_CAMP) continue; if(!sea.coastal(p)) continue; float[] ws=sea.waterSpot(p.x,p.z,72f); if(ws==null) continue; if(Math.hypot(ws[0]-p.x,ws[1]-p.z)>60f) continue; poi=p; w=ws; }
   if(poi==null){ System.out.println("seed "+seed+": no coastal fort/camp within reach, skipped"); continue; } tested++;
   sea.hasFlagship=true; sea.qStage=3; Sea.Ship fl=sea.newShip(Sea.FLAG,0,w[0],w[1],0); fl.flag=true; fl.maxhp=sea.maxHpOf(fl)*10f; fl.hp=fl.maxhp; sea.flagship=fl; sea.sailing=true; g.active.x=w[0]; g.active.z=w[1]; g.active.team.x=w[0]; g.active.team.z=w[1]; for(Game.Unit u:sea.riders()){ u.x=w[0]; u.z=w[1]; }
   for(int i=0;i<10;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } g.update(0.05f); sea.tick(0.05f); }
   ArrayList<Game.Unit> gar=g.garrisons.get(poi.id); chk(gar!=null&&!gar.isEmpty(),"garrison spawns when the ship is near: "+poi.name); if(gar==null) continue;
   // batteries fire on a ship in range
   float lostHp=0; for(int i=0;i<400;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } float b4=fl.hp; g.update(0.05f); sea.tick(0.05f); fl.sp=0; lostHp+=Math.max(0f,b4-fl.hp); fl.hp=fl.maxhp; } System.out.println("battery damage over 20s at "+poi.name+": "+lostHp+" of "+fl.maxhp); chk(lostHp>0f,"shore batteries hit the ship ("+poi.name+")"); chk(lostHp<fl.maxhp*0.8f,"batteries are survivable");
   // shells break the garrison: stage fighters on the shore in range and fire
   float dx=poi.x-w[0],dz=poi.z-w[1],dl=(float)Math.hypot(dx,dz); float sx=0,sz=0; boolean found=false; for(float t=4f;t<dl+10f;t+=1f){ float px=w[0]+dx/dl*t,pz=w[1]+dz/dl*t; if(g.world.terrainHeight(px,pz)>0.8f){ sx=px+dx/dl*3f; sz=pz+dz/dl*3f; found=true; break; } }
   chk(found,"found shore"); if(!found) continue; int i0=0; for(Game.Unit u:gar){ u.x=sx+(i0%3)*1.5f; u.z=sz+(i0/3)*1.5f; u.y=g.world.height(u.x,u.z); u.hp=u.maxhp; i0++; }
   fl.hd=(float)Math.atan2(dx,dz)+1.5708f; fl.cdL=0; fl.cdR=0; float hpGar=0; for(Game.Unit u:gar) hpGar+=u.hp; Game.Unit lt=sea.landTarget(fl,54f); chk(lt!=null,"landTarget finds the garrison");
   boolean fb=sea.fireBroadside(); if(!fb) System.out.println("DBG hp="+fl.hp+"/"+fl.maxhp+" sink="+fl.sink+" sailing="+sea.sailing+" boarding="+sea.boarding+" alive="+fl.alive()+" lt="+(lt==null?null:lt.x+","+lt.z)+" fl="+fl.x+","+fl.z+" hd="+fl.hd+" bearing="+Math.atan2(lt.x-fl.x,lt.z-fl.z)+" cd="+fl.cdL+"/"+fl.cdR); chk(fb,"broadside fires at the shore"); float hpAfter=0,minHp=1e9f; int lost=0; for(int i=0;i<240;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } fl.hp=fl.maxhp; fl.sp=0; if(i%20==0) sea.fireBroadside(); g.update(0.05f); sea.tick(0.05f); { float cur=0; for(Game.Unit u:gar) cur+=Math.max(0,u.dead?0:u.hp); if(i==0||cur<minHp) minHp=cur; } } hpAfter=minHp; chk(hpAfter<hpGar||sea.shoreKills>0,"shells hurt the garrison "+hpGar+"->"+hpAfter);
   // a fleet ship in formation also shells the shore
   { Sea.Ship fs=sea.newShip(Sea.BRIG,0,w[0]+6f,w[1]+6f,0); sea.fleet.add(fs); fs.hd=(float)Math.atan2(dx,dz)+1.5708f; fs.cdL=0; fs.cdR=0; sea.sailing=true; for(int q=0;q<4;q++){ Game.Unit fu=g.makeFoe(Defs.BANDIT,5,sx+q,sz); fu.home=poi.id; g.units.add(fu); gar.add(fu); } int v0=sea.fleetVolleys; for(int i=0;i<60;i++){ fs.x=w[0]+6f; fs.hd=(float)Math.atan2(sx-fs.x,sz-(w[1]+6f))+1.5708f; fs.z=w[1]+6f; fl.hp=fl.maxhp; for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } sea.tick(0.05f); } if(sea.fleetVolleys<=v0) System.out.println("DBG lt="+(sea.landTarget(fs,50f)!=null)+" sailing="+sea.sailing+" cd="+fs.cdL+"/"+fs.cdR+" alive="+fs.alive()+" anch="+(sea.sailing)+" hd="+fs.hd+" ships="+sea.ships.contains(fs)); chk(sea.fleetVolleys>v0,"fleet ships shell the shore"); sea.fleet.remove(fs); sea.ships.remove(fs); }
   // owned or cleared places do not fire
   g.owned.put(poi.id,new Game.Own()); for(Game.Unit u:gar) u.hp=u.maxhp; sea.batT.clear(); fl.hp=fl.maxhp; float hp1=fl.hp; fl.sp=0; for(int i=0;i<300;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } sea.tick(0.05f); } chk(fl.hp>=hp1-0.01f,"owned places do not shell you"); g.owned.remove(poi.id);
   Game l=Game.load(g.save()); chk(l!=null&&l.sea.shoreKills==sea.shoreKills,"shore kills persist");
  }
  chk(tested>0,"at least one seed had a coastal stronghold");
  System.out.println("FAILS="+f); } }
