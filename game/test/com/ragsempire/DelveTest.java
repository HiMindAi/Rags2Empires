package com.ragsempire;
import java.util.*;
public class DelveTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static void keepAlive(Game g){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } }
 static World.Poi ruin(Game g){ World.Poi b=null; for(int rx=-12;rx<=12;rx++)for(int rz=-12;rz<=12;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.type==World.T_RUIN&&(b==null||p.level<b.level)) b=p; } return b; }
 public static void main(String[] x){ Game g=Game.newGame(55); g.update(0.05f); World.Poi r=ruin(g); chk(r!=null,"ruin"); if(r==null){ System.out.println("FAILS="+f); return; }
  g.active.x=r.x+5; g.active.z=r.z; g.active.team.x=g.active.x; g.active.team.z=g.active.z; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  chk(g.delveBlock(r)==null,"open: "+g.delveBlock(r)); chk(g.startDelve(r)&&g.delveFloor==1,"start"); chk(!g.startDelve(r),"no double"); chk(g.arenaBlock(r)!=null,"arena blocked while delving");
  int g0=g.gold; int maxF=1; boolean foes=false; for(int i=0;i<12000&&g.delveFloor>0;i++){ for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2&&!g.delveFoes.contains(u)) u.dead=true; keepAlive(g); g.update(0.05f); maxF=Math.max(maxF,g.delveFloor); if(!g.delveFoes.isEmpty()) foes=true; for(Game.Unit u:g.delveFoes) u.dead=true; }
  chk(foes,"foes spawned"); chk(g.delveFloor==0&&g.delves==1,"completed floor="+g.delveFloor+" delves="+g.delves); chk(maxF==5,"reached floor 5: "+maxF); chk(g.gold>g0,"paid"); chk(g.delveBlock(r)!=null,"cooldown");
  Game l=Game.load(g.save()); chk(l.delves==1,"saved");
  // flee path
  Game h=Game.newGame(56); h.update(0.05f); World.Poi q=ruin(h); h.active.x=q.x+5; h.active.z=q.z; h.active.team.x=h.active.x; h.active.team.z=h.active.z; for(Game.Unit u:new ArrayList<>(h.units)) if(u.kind==2) u.dead=true; h.startDelve(q); for(int i=0;i<80;i++){ keepAlive(h); h.update(0.05f); } h.active.x+=400; h.update(0.05f); chk(h.delveFloor==0&&h.delveCd>0&&h.delves==0,"flee");
  System.out.println("FAILS="+f); } }
