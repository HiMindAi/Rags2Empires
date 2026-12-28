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
    Game l=Game.load(g.save()); chk(l!=null&&l.world.terraAt(p.x,p.z)==World.B_GRASS&&l.chronicle.size()==g.chronicle.size()&&g.chronicle.size()>=1,"terraform survives save"); }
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
  for(String n:new String[]{"rurik","thessaly","nan","dunmar"}) chk(Folk.NBY.containsKey(n),"npc "+n);
  { Game g=fresh(31); World.Poi p=g.folk.home(Folk.NBY.get("rurik")); int c0=g.cleared.size(); chk(finish(g,"rurik2",0),"rurik2 raze"); chk(g.cleared.size()==c0+1,"a hostile site was cleared for good"); String id=null; for(String c:g.cleared) if(g.findPoi(c)!=null&&g.findPoi(c).type!=World.T_TOWN&&g.findPoi(c).type!=World.T_VILLAGE) id=c; chk(id!=null,"cleared site is hostile type");
    Game l=Game.load(g.save()); chk(l!=null&&l.cleared.containsAll(g.cleared),"cleared survives save"); }
  { Game g=fresh(32); World.Poi p=g.folk.home(Folk.NBY.get("nan")); int c0=g.cleared.size(); chk(finish(g,"nan2",0),"nan2 burn"); chk(g.cleared.size()==c0+1,"nest destroyed"); }
  { Game g=fresh(33); World.Poi p=g.folk.home(Folk.NBY.get("nan")); g.owned.put(p.id,new Game.Own()); float i0=g.incomeOf(p,g.owned.get(p.id)); chk(finish(g,"nan2",1),"nan2 honey"); chk(g.boonOf(p)==5&&g.incomeOf(p,g.owned.get(p.id))>i0*1.15f,"apiary"); }
  { Game g=fresh(34); World.Poi p=g.folk.home(Folk.NBY.get("dunmar")); g.owned.put(p.id,new Game.Own()); float i0=g.incomeOf(p,g.owned.get(p.id)); chk(finish(g,"dunmar2",1),"dunmar2 toll"); chk(g.boonOf(p)==7&&g.incomeOf(p,g.owned.get(p.id))>i0*1.25f,"toll income"); }
  { Game g=fresh(35); World.Poi p=g.folk.home(Folk.NBY.get("dunmar")); chk(finish(g,"dunmar2",0),"dunmar2 free"); chk(g.boonOf(p)==6,"free bridge"); }
  { Game g=fresh(36); World.Poi p=g.folk.home(Folk.NBY.get("thessaly")); int cur=g.realmOf(p); g.initRelations(); int best=-1,worst=-1; for(int r=0;r<Defs.REALM.length;r++){ if(r==cur) continue; if(best<0||g.rel[r]>g.rel[best]) best=r; if(worst<0||g.rel[r]<g.rel[worst]) worst=r; }
    chk(finish(g,"thessaly2",0),"thessaly2 friend"); chk(g.realmOf(p)==best,"town joined best-relations realm "+g.realmOf(p)+" vs "+best); Game l=Game.load(g.save()); chk(l!=null&&l.realmOf(p)==best,"realm flip survives save"); }
  { Game g=fresh(37); World.Poi p=g.folk.home(Folk.NBY.get("thessaly")); int cur=g.realmOf(p); g.initRelations(); int worst=-1; for(int r=0;r<Defs.REALM.length;r++){ if(r==cur) continue; if(worst<0||g.rel[r]<g.rel[worst]) worst=r; } chk(finish(g,"thessaly2",1),"thessaly2 enemy"); chk(g.realmOf(p)==worst,"town given to worst-relations realm"); }
  System.out.println("SagaTest FAILS="+f); } }
