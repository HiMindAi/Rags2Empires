package com.ragsempire;
import java.util.*;
public class InfilTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static World.Poi find(Game g,int skip){ for(int r=0;r<12;r++) for(int i=-r;i<=r;i++) for(int j=-r;j<=r;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p==null||p.id==null) continue; if((p.type==World.T_CAMP||p.type==World.T_FORT)&&!World.isLair(p)&&skip--<=0) return p; } return null; }
 static World.Poi setup(Game g,int skip){ World.Poi p=find(g,skip); g.active.x=p.x+9; g.active.z=p.z; g.active.y=g.world.terrainHeight(g.active.x,g.active.z); g.active.sneak=true; g.sneakIn=true; for(int i=0;i<10;i++) g.update(0.05f); return p; }
 static void calm(Game g,World.Poi p){ for(Game.Unit u:g.garrisons.get(p.id)){ u.target=null; u.alert=0; } }
 static void run(Game g,float t){ for(float x=0;x<t;x+=0.1f){ g.active.sneak=true; g.infilTick(0.1f); } }
 public static void main(String[] x){
  Game g=Game.newGame(8); g.gold=0;
  World.Poi p=setup(g,0); chk(p!=null&&g.garrisons.get(p.id)!=null,"garrison spawned"); 
  ArrayList<Game.Unit> gl=g.garrisons.get(p.id); calm(g,p);
  g.active.sneak=false; chk(g.infilSite()==null,"needs sneaking"); g.active.sneak=true; chk(g.infilSite()==p,"site found when sneaking");
  // poison
  float hp0=0; for(Game.Unit u:gl) if(!u.boss) hp0+=u.hp; chk(g.infilStart(0),"poison starts"); run(g,g.infilTime()+0.5f); float hp1=0; for(Game.Unit u:gl) if(!u.boss) hp1+=u.hp; chk(g.infilKind<0&&hp1<hp0*0.8f,"wells poisoned "+hp0+"->"+hp1); chk(g.infilUsed(p,0),"poison marked");
  calm(g,p); chk(!g.infilStart(0),"once only"); chk(g.infilKind<0,"no channel after refuse");
  // loot
  calm(g,p); int gd=g.gold; long xp0=g.active.xp; chk(g.infilStart(1),"loot starts"); run(g,g.infilTime()+0.5f); chk(g.gold>gd,"gold gained"); chk(g.active.xp>xp0||g.active.level>1,"xp gained");
  // moving cancels
  calm(g,p); chk(g.infilStart(2),"slay starts"); g.active.x+=4; run(g,0.2f); chk(g.infilKind<0&&!g.infilUsed(p,2),"moving abandons, bit not spent"); g.active.x-=4;
  // seen fails
  calm(g,p); g.infilStart(2); Game.Unit w=gl.get(0); g.active.x=g.active.x; w.x=g.active.x+3; w.z=g.active.z; w.target=g.active; run(g,0.2f); chk(g.infilKind<0&&!g.infilUsed(p,2),"seen fails"); chk(w.alert>=1f,"alerted");
  chk(!g.infilStart(2),"cannot start while alert");
  // slay
  calm(g,p); g.active.sneak=true; w.target=null; Game.Unit best=null; for(Game.Unit u:gl) if(!u.dead&&(best==null||u.maxhp>best.maxhp)) best=u; chk(g.infilStart(2),"slay again"); run(g,g.infilTime()+0.5f); chk(best.dead||best.hp<=0,"commander dead"); chk(g.infilUsed(p,2),"slay marked");
  // save/load
  Game l=Game.load(g.save()); chk(l!=null&&l.sabotaged.get(p.id)!=null&&l.sabotaged.get(p.id)==7,"sabotage persists "+(l==null?null:l.sabotaged));
  // owned / cleared refuse

  System.out.println("FAILS="+f); }
}
