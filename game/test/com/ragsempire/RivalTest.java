package com.ragsempire;
import java.util.*;
public class RivalTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static void clearFoes(Game g){ for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&(u.home==null||!u.home.startsWith("march:rival"))) u.dead=true; }
  public static void main(String[] a){
    Game g=Game.newGame(21); Game.Unit h=g.active; h.level=10; h.x=0; h.z=0; clearFoes(g);
    chk(g.trySpawnRival(),"no spawn"); chk(g.rivalActive(),"event missing");
    Game.Ev ev=null; for(Game.Ev e:g.events) if(e.type==Game.EV_RIVAL) ev=e; chk(ev!=null&&ev.guards.size()==3,"guards");
    Game.Unit r=ev.guards.get(0); chk(r.boss&&r.aug[0]>=0&&r.name.contains("Augmented"),"rival setup");
    int a0=r.aug[0],a1=r.aug[1]; chk(g.augCarrier[a0]==r&&(a1<0||(a1!=a0&&g.augCarrier[a1]==r)),"carriers");
    chk(!g.trySpawnRival(),"second rival");
    // hunts hero
    float d0=(float)Math.hypot(r.x-h.x,r.z-h.z); h.maxhp=h.hp=1e6f; for(int i=0;i<700;i++){ g.update(0.05f); clearFoes(g); } float d1=(float)Math.hypot(r.x-h.x,r.z-h.z); chk(d1<d0-5||d1<8,"rival not hunting "+d0+"->"+d1);
    // fixed bearer does not spawn while rival lives
    float[] p=g.augPos(a0); h.x=p[0]; h.z=p[1]; for(int i=0;i<80;i++){ g.update(0.05f); } int bearers=0; for(Game.Unit u:g.units) if(!u.dead&&u.name!=null&&u.name.startsWith("Bearer of "+Aug.NAME[a0])) bearers++; chk(bearers==0,"bearer spawned");
    // kill -> runes
    r.hp=r.maxhp=1e9f; for(int q=0;q<4&&!r.dead;q++){ g.hurt(h,r,2e9f,0xffffff,false); if(!r.dead){ r.hp=r.maxhp=1e9f; g.update(0.05f); } } chk(r.dead,"rival survives"); chk(g.runes.contains(a0)&&g.augClaimed[a0],"rune0"); if(a1>=0) chk(g.runes.contains(a1)&&g.augClaimed[a1],"rune1");
    g.update(0.05f); chk(!g.rivalActive(),"event not removed");
    // no free augments -> no spawn
    Game g2=Game.newGame(22); g2.active.level=10; Arrays.fill(g2.augClaimed,true); chk(!g2.trySpawnRival(),"spawned with none free");
    // low level -> no spawn
    Game g3=Game.newGame(23); chk(!g3.trySpawnRival(),"spawned at lv1");
    // expiry frees carriers
    Game g4=Game.newGame(24); g4.active.level=10; g4.trySpawnRival(); Game.Ev e4=null; for(Game.Ev e:g4.events) if(e.type==Game.EV_RIVAL) e4=e; Game.Unit r4=e4.guards.get(0); int k4=r4.aug[0]; e4.ttl=0.01f; g4.active.maxhp=g4.active.hp=1e6f; g4.update(0.05f); g4.update(0.05f); chk(r4.dead&&!g4.rivalActive()&&!g4.carrierAlive(k4)&&!g4.augClaimed[k4],"expiry");
    // save/load
    Game g5=Game.newGame(25); g5.active.level=10; g5.trySpawnRival(); String js=g5.save(); Game g6=Game.load(js); chk(g6!=null,"load"); for(int i=0;i<40;i++) g6.update(0.05f);
    System.out.println("FAILS="+fails); }
}
