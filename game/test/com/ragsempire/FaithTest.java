package com.ragsempire;
import java.util.*;
public class FaithTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(){ Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.level=10; g.gold=100000; return g; }
 public static void main(String[] x){
  { Game g=fresh(); Faith fa=g.faith; chk(fa.god<0&&fa.sum("dealt")==0f,"no patron");
   chk(fa.follow(1)&&fa.god==1&&fa.favor>=5f,"follow Karnor"); chk(fa.followBlock(1)!=null,"cannot follow same");
   fa.favor=25f; chk(fa.myTier()==1&&Math.abs(fa.sum("dealt")-0.03f)<1e-4f,"tier1 boon "+fa.sum("dealt"));
   fa.favor=85f; chk(fa.myTier()==3&&fa.sum("dealt")>0.089f&&fa.sum("troop")<-0.09f,"tier3 boon "+fa.sum("dealt")+" "+fa.sum("troop"));
   chk(Math.abs(g.folk.legacy.sum("dealt")-g.folk.legacy.sum("dealt"))<1e-6f&&g.folk.legacy.sum("dealt")>=0.089f,"flows through Legacy");
   float gb=g.gold; chk(fa.prayBlock()==null&&fa.pray()&&g.gold<gb&&fa.blessT>0f,"pray"); chk(Math.abs(fa.sum("dealt")-0.135f)<1e-3f,"blessing x1.5 "+fa.sum("dealt")); chk(!fa.pray()&&fa.prayBlock()!=null,"prayer cooldown");
   for(int i=0;i<16;i++) fa.tick(60f); chk(fa.blessT<=0f&&fa.prayCd<=0f,"timers expire");
   float fv=fa.favor; gb=g.gold; chk(fa.donate()&&fa.favor>fv&&g.gold<gb,"donate"); fa.favor=100f; chk(!fa.donate(),"max favor");
   fa.favor=60f; gb=g.gold; chk(fa.follow(0)&&fa.god==0&&Math.abs(fa.favor-15f)<0.01f&&g.gold<gb,"switching costs and keeps 25% "+fa.favor);
   g.gold=0; chk(!fa.follow(2)&&fa.god==0,"cannot afford switch");
   float f0=fa.favor; for(int i=0;i<10;i++) fa.tick(60f); chk(fa.favor<f0,"decay");
   Game ld=Game.load(g.save()); chk(ld!=null&&ld.faith.god==0&&Math.abs(ld.faith.favor-fa.favor)<0.01f,"persist"); fa.forsake(); chk(fa.god<0&&fa.sum("regen")==0f,"forsake"); }
  { Game g=fresh(); Faith fa=g.faith; fa.follow(0); fa.favor=40f; g.deed(5f,"kind"); chk(fa.favor>40f,"Solara likes kindness"); float a=fa.favor; g.deed(-5f,"cruel"); chk(fa.favor<a,"Solara hates cruelty"); }
  { Game g=fresh(); Faith fa=g.faith; fa.follow(1); fa.favor=40f; Game.Unit w=g.makeFoe(Defs.WOLF,3,g.active.x+2,g.active.z); fa.onKill(g.active,w); chk(fa.favor>=40f,"kill ok"); Game.Unit b=g.makeFoe(Defs.TROLL,5,g.active.x+2,g.active.z); b.boss=true; float a=fa.favor; fa.onKill(g.active,b); chk(fa.favor>a+1f,"Karnor likes boss kills"); a=fa.favor; g.creed.onDishonour("x"); fa.onOathbreak(); chk(fa.favor<a,"Karnor hates oathbreaking"); }
  { Game g=fresh(); Faith fa=g.faith; fa.follow(2); fa.favor=40f; float a=fa.favor; fa.onSneak(); chk(fa.favor>a,"Veyra likes sneak"); a=fa.favor; fa.onCrime(10f); chk(fa.favor>a,"Veyra likes crime"); fa.forsake(); fa.follow(4); fa.favor=10f; fa.onShip(); chk(fa.favor>10f,"Orun likes sunk ships"); fa.onSneak(); }
  { Game g=fresh(); Faith fa=g.faith; fa.follow(3); fa.favor=40f; g.deed(4f,"kind"); chk(fa.favor>40f,"Thessa likes kindness"); fa.favor=40f; chk(fa.donate()&&fa.favor>=46.9f,"Thessa donation worth more "+fa.favor); }
  for(int i=0;i<Faith.G.length;i++){ chk(Faith.G[i].length==7,"god shape "+i); for(int t=4;t<7;t++) for(String kv:Faith.G[i][t].split(",")) chk(Float.parseFloat(kv.split(":")[1])!=0f,"boon value"); }
  System.out.println("FAILS="+f); } }
