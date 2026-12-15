package com.ragsempire;
import java.util.*;
public class ArmyTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static Game.LordArmy mk(Game g,World.Poi D,float x,float z,int from,int to){ Game.LordArmy a=new Game.LordArmy(); a.x=x;a.z=z;a.tx=D.x;a.tz=D.z;a.from=from;a.to=to;a.size=4;a.destId=D.id;a.win=true; g.lordArmies.add(a); return a; }
  public static void main(String[] x){
    Game g=Game.newGame(31); Game.Unit h=g.active; h.maxhp=h.hp=1e7f; h.level=8; World.Poi D=null; for(int i=-4;i<=4&&D==null;i++)for(int j=-4;j<=4;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.name!=null&&!World.isLair(p)&&p.id!=null&&!g.owned.containsKey(p.id)){ D=p; break; } }
    for(Game.Unit u:g.units) if(u.kind==2) u.dead=true;
    int from=(D.realm+1)%Defs.REALM.length,to=D.realm; float px=D.x+30,pz=D.z+30; h.x=px+10; h.z=pz; g.stance[from]=Game.ST_NEUTRAL; h.y=g.world.height(h.x,h.z);
    Game.LordArmy a=mk(g,D,px,pz,from,to); a.cool=0; g.update(0.05f); g.initPowers(); float p0=g.lordPower[from]; int gold0=g.gold; int relFrom=g.rel[from];
    for(int i=0;i<40&&a.units==null;i++) g.update(0.05f); chk(a.units!=null&&a.units.size()==6,"not engaged"); chk(a.units!=null&&a.units.get(0).boss&&a.units.get(0).name.startsWith("Captain"),"captain");
    // killing all -> intercepted, no town change
    if(a.units!=null){ for(Game.Unit u:new ArrayList<>(a.units)) g.hurt(h,u,1e9f,0xffffff,false); g.update(0.05f); chk(!g.lordArmies.contains(a),"army remains"); chk(g.gold>gold0&&g.lordPower[from]<p0&&g.rel[from]<relFrom,"no intercept reward/penalty g"+gold0+"->"+g.gold+" p"+p0+"->"+g.lordPower[from]+" r"+relFrom+"->"+g.rel[from]); chk(!g.lordHeld.containsKey(D.id),"town fell anyway"); }
    // leaving disperses and resumes
    Game.LordArmy b=mk(g,D,px,pz,from,to); b.cool=0; for(int i=0;i<40&&b.units==null;i++) g.update(0.05f); chk(b.units!=null,"b not engaged"); ArrayList<Game.Unit> bu=b.units==null?new ArrayList<Game.Unit>():new ArrayList<>(b.units);
    h.x+=500; h.y=g.world.height(h.x,h.z); g.update(0.05f); chk(b.units==null&&b.cool>1f,"not dispersed"); for(Game.Unit u:bu) chk(u.dead,"unit left behind");
    // allies never engaged
    Game.Unit ah=h; ah.x=px+10; ah.z=pz; g.stance[from]=Game.ST_ALLY; b.cool=0; for(int i=0;i<40;i++) g.update(0.05f); chk(b.units==null,"engaged an allied army");
    // untouched army arrives and resolves
    Game g2=Game.newGame(32); g2.active.x=5000; g2.active.z=5000; World.Poi D2=g2.world.poiOfRegion(0,0); Game.LordArmy c=mk(g2,D2,D2.x+40,D2.z,(D2.realm+1)%Defs.REALM.length,D2.realm); for(int i=0;i<200&&g2.lordArmies.contains(c);i++) g2.update(0.05f); chk(!g2.lordArmies.contains(c)&&g2.lordHeld.containsKey(D2.id),"army did not resolve");
    System.out.println("FAILS="+fails); }
}
