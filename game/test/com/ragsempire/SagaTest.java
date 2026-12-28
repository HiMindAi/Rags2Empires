package com.ragsempire;
import java.util.*;
public class SagaTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(long seed){ Game g=Game.newGame(seed); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.gold=100000; for(int i=0;i<4;i++) g.mat[i]=900; g.active.level=15; return g; }
 static boolean finish(Game g,String id,int choice){ Folk fk=g.folk; Folk.Q q=Folk.QBY.get(id); if(q==null){ chk(false,"quest "+id); return false; } if(q.prev!=null) fk.done.add(q.prev); if(!fk.accept(q)){ chk(false,"accept "+id+": "+fk.acceptBlock(q)); return false; }
  Folk.Active a=fk.act.get(id); for(int i=0;i<q.objs.length;i++) a.prog[i]=q.objs[i].n; if(!fk.complete(a)){ chk(false,"complete "+id); return false; } return fk.turnIn(id,choice); }
 public static void main(String[] x){
  for(String n:new String[]{"marn","hakon","ilvane","veyra","grettir","tamsin"}){ chk(Folk.NBY.containsKey(n),"npc "+n); }
  // terraform: marsh drained -> grass in the NPC's region
  { Game g=fresh(21); Folk fk=g.folk; World.Poi p=fk.home(Folk.NBY.get("marn")); chk(p!=null,"marn has a home"); int rx=Wonders.rx(p),rz=Wonders.rz(p); chk(finish(g,"marn2",0),"marn2 drain"); chk(g.world.terraAt(p.x,p.z)==World.B_GRASS,"region is grass now"); chk(!g.chronicle.isEmpty(),"chronicled");
    Game l=Game.load(g.save()); chk(l!=null&&l.world.terraAt(p.x,p.z)==World.B_GRASS&&l.chronicle.size()==1,"terraform survives save"); }
  // other terraform choices
  { Game g=fresh(22); World.Poi p=g.folk.home(Folk.NBY.get("hakon")); chk(finish(g,"hakon2",1),"hakon2"); chk(g.world.terraAt(p.x,p.z)==World.B_VOLCANIC,"ridge burns"); }
  { Game g=fresh(23); World.Poi p=g.folk.home(Folk.NBY.get("ilvane")); chk(finish(g,"ilvane2",1),"ilvane2"); chk(g.world.terraAt(p.x,p.z)==World.B_SNOW,"deeper winter"); }
  // lord succession
  { Game g=fresh(24); World.Poi p=g.folk.home(Folk.NBY.get("veyra")); int r=g.realmOf(p); String old=g.lordName(r); g.initRelations(); g.stance[r]=Game.ST_WAR; int r0=g.rel[r]; chk(finish(g,"veyra2",0),"veyra2"); chk(!old.equals(g.lordName(r)),"new lord name "+old+" -> "+g.lordName(r)); chk(g.stance[r]==Game.ST_NEUTRAL&&g.rel[r]>r0,"friendly heir ends war");
    Game l=Game.load(g.save()); chk(l!=null&&l.lordName(r).equals(g.lordName(r)),"lord survives save"); }
  { Game g=fresh(25); World.Poi p=g.folk.home(Folk.NBY.get("veyra")); int r=g.realmOf(p); g.initRelations(); int r0=g.rel[r]; chk(finish(g,"veyra2",1),"veyra2 burn"); chk(g.rel[r]<r0&&g.lordPower[r]<0.8f,"hostile successor"); }
  // boons
  { Game g=fresh(26); World.Poi p=g.folk.home(Folk.NBY.get("tamsin")); g.owned.put(p.id,new Game.Own()); float i0=g.incomeOf(p,g.owned.get(p.id)); chk(finish(g,"tamsin2",0),"tamsin2"); chk(g.boonOf(p)==2,"mill boon"); chk(g.incomeOf(p,g.owned.get(p.id))>i0*1.2f,"mill raises income");
    Game l=Game.load(g.save()); chk(l!=null&&l.boonOf(p)==2,"boon survives save"); }
  { Game g=fresh(27); World.Poi p=g.folk.home(Folk.NBY.get("grettir")); g.owned.put(p.id,new Game.Own()); float d0=g.defenseOf(p,g.owned.get(p.id)); chk(finish(g,"grettir2",1),"grettir2 iron"); chk(g.boonOf(p)==4&&g.defenseOf(p,g.owned.get(p.id))>d0*1.2f,"iron seal defence"); }
  { Game g=fresh(28); World.Poi p=g.folk.home(Folk.NBY.get("marn")); chk(finish(g,"marn2",1),"marn2 bless"); chk(g.boonOf(p)==1,"spring boon"); }
  { Game g=fresh(29); World.Poi p=g.folk.home(Folk.NBY.get("grettir")); chk(finish(g,"grettir2",0),"grettir2 rites"); chk(g.boonOf(p)==3,"hallowed ground"); }
  System.out.println("SagaTest FAILS="+f); } }
