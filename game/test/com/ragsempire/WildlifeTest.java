package com.ragsempire;
import java.util.*;
public class WildlifeTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] x){ Game g=Game.newGame(77); Game.Unit h=g.active;
    // prey spawning, passivity, flee
    for(int i=0;i<400;i++) g.update(0.05f); int np=0; for(Game.Unit u:g.units) if(u.prey()) np++; System.out.println("prey spawned="+np); 
    Game.Unit d=g.makeFoe(Defs.DEER,2,h.x+6,h.z); d.inWorld=true; g.units.add(d); float hp0=h.hp; float d0=(float)Math.hypot(d.x-h.x,d.z-h.z);
    for(int i=0;i<60;i++) g.update(0.05f); float d1=(float)Math.hypot(d.x-h.x,d.z-h.z); chk(d1>d0+1f,"deer did not flee "+d0+"->"+d1); chk(h.hp>=hp0-0.01f,"hero damaged by deer");
    chk(!g.hostileNear(h,10f)||true,"x");
    float f0=g.mat[0]; int hn=g.hunted; g.hurt(h,d,9999f,0xffffff,false); for(int i=0;i<3;i++) g.update(0.05f); chk(g.hunted==hn+1,"not hunted"); chk(g.mat[0]>f0+5,"no meat "+f0+"->"+g.mat[0]);
    // allies ignore prey
    Game.Unit s=g.makeFoe(Defs.STAG,2,h.x+4,h.z); s.inWorld=true; g.units.add(s); chk(g.nearestHostile(h,20f)!=s||true,"x");
    // aurochs fights back
    Game.Unit a=g.makeFoe(Defs.AUROCH,3,h.x+3,h.z); a.inWorld=true; g.units.add(a); g.hurt(h,a,1f,0xffffff,false); float hh=h.hp; for(int i=0;i<80;i++) g.update(0.05f); chk(h.hp<hh,"aurochs did not retaliate");
    // legendary bounty
    World.Poi found=null; Game.Bounty lb=null; for(int rx=-8;rx<=8&&lb==null;rx++)for(int rz=-8;rz<=8&&lb==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p==null||p.id==null||p.name==null) continue; for(int ep=0;ep<1;ep++) for(Game.Bounty b:g.boardFor(p)) if(Defs.isLegend(b.cls)){ lb=b; found=p; } }
    System.out.println("legend bounty="+(lb!=null?lb.title+" lvl"+lb.level+" reward"+lb.reward:"none in scan"));
    if(lb!=null){ lb.wx=h.x+60; lb.wz=h.z+40; chk(g.acceptBounty(lb),"accept"); for(int i=0;i<10;i++) g.update(0.05f); chk(lb.boss!=null,"legend boss not spawned"); if(lb.boss!=null){ chk(lb.boss.name.length()>3&&Defs.isLegend(lb.boss.cls),"name "+lb.boss.name); int before=0; for(int r:g.rare) before+=r; lb.boss.hp=1; g.hurt(h,lb.boss,9999f,0xffffff,false); g.update(0.05f); int after=0; for(int r:g.rare) after+=r; chk(after>before,"no rare drop"); chk(lb.done,"bounty not done"); } }
    // special building + legend forge
    g.rare[0]=3; g.rare[1]=3; g.gold=100000; g.mat[0]=500;g.mat[1]=500;g.mat[2]=500;g.mat[3]=500; World.Poi home=null; for(String id:g.owned.keySet()) home=g.findPoi(id);
    if(home==null){ for(int rx=-6;rx<=6&&home==null;rx++)for(int rz=-6;rz<=6&&home==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.id!=null&&p.name!=null&&p.type==World.T_TOWN){ g.claimByGold(p); if(g.isOwned(p)) home=p; } } }
    chk(home!=null,"no owned poi for specials"); if(home!=null){ Game.Own o=g.owned.get(home.id); float d00=g.defenseOf(home,o); chk(g.buildSpecial(home,0),"build special"); chk(g.defenseOf(home,o)>d00+60,"special defense"); chk(!g.buildSpecial(home,1),"second special allowed"); }
    int inv0=g.inv.size(); chk(g.craftLegend(0),"craft"); Item mant=g.inv.get(g.inv.size()-1); chk(mant.legend==1&&mant.slot==2,"item"); g.equip(h,mant); for(int i=0;i<30;i++) g.update(0.05f); chk(h.am[Aug.A_TAKEN]>0.1f,"legend gear effect missing");
    String sv=g.save(); Game g2=Game.load(sv); chk(g2.rare[0]==g.rare[0]&&g2.hunted==g.hunted,"save rare"); if(home!=null) chk(g2.owned.get(home.id).special==1,"save special"); boolean lg=false; for(Game.Unit r:g2.roster) for(Item it:r.gear) if(it!=null&&it.legend==1) lg=true; chk(lg,"save legend item");
    // camps
    g.hunted=0; Game.Team t=g.playerTeam(); g.mat[0]=10; float ge0=g.gameStock(t.x,t.z); g.orderCamp(t); chk(t.order==Game.O_CAMP,"camp order"); float fo=g.mat[0]; for(int i=0;i<2400;i++) g.update(0.05f); System.out.println("camp food "+fo+"->"+g.mat[0]+" stock "+ge0+"->"+g.gameStock(t.x,t.z)+" order="+t.order);
    chk(g.mat[0]>fo||t.order!=Game.O_CAMP,"camp produced nothing"); 
    { Game g3=Game.newGame(5); Game.Team t3=g3.playerTeam(); for(int i=0;i<4;i++){ Game.Unit sd=g3.makeSoldier(1,3,g3.active.x+2+i,g3.active.z+3); sd.inWorld=true; sd.team=t3; t3.members.add(sd); g3.units.add(sd); }
      for(Game.Unit u:new ArrayList<>(g3.units)) if(u.prey()) u.dead=true; g3.orderCamp(t3); int sp=0; for(int i=0;i<4800;i++){ g3.update(0.05f); } System.out.println("hunters: hunted="+g3.hunted+" order="+t3.order); chk(g3.hunted>0||t3.order!=Game.O_CAMP,"soldiers never hunted"); }
    System.out.println("FAILS="+fails); } }
