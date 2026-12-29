package com.ragsempire;
import java.util.*;
public class NemesisTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(){ Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.level=10; g.gold=100000; g.active.x=800; g.active.z=800; return g; }
 static Game.Unit foe(Game g,int t,int lv,float dx){ Game.Unit u=g.makeFoe(t,lv,g.active.x+dx,g.active.z); g.addUnit(u); return u; }
 public static void main(String[] x){
  // ---- ranks
  { Game g=fresh(); Game.Unit s=g.makeSoldier(1,4,g.active.x,g.active.z); g.addToTeam(g.active.team,s); g.addUnit(s); float hp0=s.maxhp,d0=g.atkDamage(s);
   Game.Unit w=foe(g,Defs.WOLF,3,3f); w.hp=1; g.hurt(s,w,50f,0xffffff,false); chk(w.dead&&s.vk>=2,"soldier kill gives points "+s.vk);
   s.vk=0; g.nemesis.rankGain(s,4); chk(s.rank==1&&s.maxhp>hp0*1.1f&&g.atkDamage(s)>d0*1.09f,"regular stats "+s.maxhp+" "+hp0); g.nemesis.rankGain(s,60); chk(s.rank==4&&s.maxhp>hp0*1.45f,"champion"); chk(Nemesis.rankFor(11)==1&&Nemesis.rankFor(12)==2&&Nemesis.rankFor(55)==4,"thresholds");
   Game ld=Game.load(g.save()); boolean ok=false; if(ld!=null) for(Game.Team t:ld.teams) for(Game.Unit m:t.members) if(m.kind==1&&m.rank==4) ok=true; chk(ok,"rank persists"); }
  // ---- nemesis creation
  { Game g=fresh(); Game.Unit h=g.roster.get(0); Game.Unit o=foe(g,Defs.ORC,4,3f); o.hp=o.maxhp; h.hp=1; g.hurt(o,h,999f,0xffffff,false); chk(h.down,"hero down"); Nemesis.Nem n=g.nemesis.of(o); chk(n!=null&&n.state==Nemesis.ALIVE&&n.kills==1&&n.level>=6&&o.level==n.level,"orc becomes a nemesis "+n);
   if(n!=null){ chk(o.name.equals(n.full())&&n.traits.size()==3&&Nemesis.isWeak(n.traits.get(2))&&!Nemesis.isWeak(n.traits.get(0)),"identity "+o.name); chk(o.maxhp>g.makeFoe(Defs.ORC,n.level,0,0).maxhp*1.15f,"nemesis is tougher");
    int lv=n.level; g.nemesis.onHeroDown(o,h); chk(n.level==lv+1&&g.nemesis.list.size()==1,"same foe levels up not duplicate"); chk(g.gold>=0&&g.nemesis.intelCost(n)>0&&g.nemesis.buyIntel(n)&&n.known,"intel");
    // weaknesses
    n.victim=null; n.traits.clear(); n.traits.add("armor"); n.traits.add("brute"); n.traits.add("ffire"); o.hp=o.maxhp=1000; o.burnT=0f; float a=g.nemesis.adjust(h,o,100f); o.burnT=3f; float b=g.nemesis.adjust(h,o,100f); chk(Math.abs(a-75f)<0.1f&&Math.abs(b-120f)<0.5f,"armor and fire weakness "+a+" "+b); float sd=g.nemesis.adjust(o,h,100f); chk(Math.abs(sd-125f)<0.1f,"brutal "+sd);
    n.traits.clear(); n.traits.add("fire"); n.traits.add("fear"); n.traits.add("arrow"); o.burnT=5f; g.nemesis.adjust(h,o,10f); chk(o.burnT==0f,"fireproof");
    // escape
    n.traits.clear(); n.traits.add("brute"); n.traits.add("rage"); n.traits.add("frail"); int esc=0; for(int i=0;i<60;i++){ Game.Unit q=foe(g,Defs.ORC,4,6f); Nemesis.Nem nn=g.nemesis.promote(q,0,null); nn.escapes=0; q.hp=1; float r=g.nemesis.adjust(h,q,50f); if(r==0f&&q.dead&&nn.scarred) esc++; } chk(esc>5&&esc<40,"some escape "+esc);
    // kill
    Game.Unit k=foe(g,Defs.ORC,4,3f); Nemesis.Nem kn=g.nemesis.promote(k,0,"Edda"); kn.escapes=3; k.hp=1; int gb=g.gold,ib=g.inv.size(); g.hurt(h,k,500f,0xffffff,false); chk(k.dead&&kn.state==Nemesis.SLAIN&&g.gold>gb&&g.inv.size()>ib&&g.nemesis.slain==1,"slaying pays out"); } }
  // ---- soldier deaths promote sometimes
  { Game g=fresh(); int made=0; for(int i=0;i<200;i++){ Game.Unit s=g.makeSoldier(1,3,g.active.x,g.active.z); Game.Unit o=foe(g,Defs.GOBLIN,2,3f); g.addToTeam(g.active.team,s); g.addUnit(s); s.hp=1; g.hurt(o,s,99f,0xffffff,false); if(o.nem>0) made++; o.dead=true; } chk(made>8&&made<45,"about 10% of soldier kills promote "+made); }
  // ---- non-eligible
  { Game g=fresh(); Game.Unit b=foe(g,Defs.TROLL,5,3f); b.boss=true; chk(!Nemesis.eligible(b),"boss not eligible"); Game.Unit d=foe(g,Defs.DEER,2,3f); chk(!Nemesis.eligible(d),"prey not eligible"); }
  // ---- hunting ambush
  { Game g=fresh(); Game.Unit h=g.roster.get(0); Game.Unit o=foe(g,Defs.ORC,4,3f); g.nemesis.promote(o,2,h.name); Nemesis.Nem n=g.nemesis.list.get(0); o.dead=true; g.units.remove(o); n.u=null; n.revT=5f; boolean safe=g.world.nearestPoi(g.active.x,g.active.z,60)==null; if(safe){ for(int i=0;i<60&&n.u==null;i++) g.nemesis.tick(1.1f); Game.Unit hu=n.u; chk(hu!=null&&hu.nem==1&&!hu.dead&&hu.target==g.active,"nemesis ambushes you"); int near=0; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&Game.dist2xz(u.x,u.z,g.active.x,g.active.z)<40*40) near++; chk(near>=3,"with minions "+near); } else System.out.println("skip ambush (near poi)"); }
  // ---- reverse nemesis
  { Game g=fresh(); Game.Unit s=g.makeSoldier(1,5,g.active.x,g.active.z); g.addToTeam(g.active.team,s); g.addUnit(s); Game.Unit b=foe(g,Defs.TROLL,6,2f); b.boss=true; b.hp=1; int rs=g.roster.size(); g.hurt(s,b,500f,0xffffff,false); g.nemesis.tick(0.1f);
   chk(s.dead&&g.roster.size()==rs+1&&g.nemesis.ascended==1,"soldier becomes hero "+g.roster.size()); Game.Unit nh=g.roster.get(g.roster.size()-1); chk(nh.kind==0&&nh.team==g.active.team&&nh.level>=9&&nh.gear[0]!=null&&nh.hp>0&&nh.uniq>0&&nh.name.contains(" "),"hero stats "+nh.name+" "+nh.level); chk(!g.active.team.members.contains(s),"soldier removed");
   Game ld=Game.load(g.save()); chk(ld!=null&&ld.nemesis.legends.size()==1&&ld.nemesis.ascended==1,"legend persists");
   // roster full
   Game g2=fresh(); while(g2.roster.size()<8) g2.roster.add(g2.makeHero("Filler"+g2.roster.size(),1,3)); Game.Unit s2=g2.makeSoldier(2,5,g2.active.x,g2.active.z); g2.addToTeam(g2.active.team,s2); g2.addUnit(s2); Game.Unit b2=foe(g2,Defs.WARLORD,6,2f); b2.boss=true; b2.hp=1; int gb=g2.gold; g2.hurt(s2,b2,500f,0xffffff,false); g2.nemesis.tick(0.1f); chk(!s2.dead&&s2.rank==4&&g2.gold>gb&&g2.roster.size()==8,"full roster gives champion"); }
  // ---- persistence of nemeses
  { Game g=fresh(); Game.Unit o=foe(g,Defs.WOLF,4,3f); g.nemesis.promote(o,2,"Aldric"); Nemesis.Nem n=g.nemesis.list.get(0); n.known=true; n.scarred=true; n.escapes=2; String nm=n.full(); Game ld=Game.load(g.save()); chk(ld!=null&&ld.nemesis.list.size()==1&&ld.nemesis.list.get(0).full().equals(nm)&&ld.nemesis.list.get(0).known&&ld.nemesis.list.get(0).escapes==2&&ld.nemesis.list.get(0).traits.size()==3,"nemesis persists"); }
  // ---- avengers
  { Game g=fresh(); Game.Unit h=g.roster.get(0); int av=0,N=24; for(int i=0;i<N;i++){ Game.Unit o=foe(g,Defs.ORC,4,3f); Nemesis.Nem n=g.nemesis.promote(o,0,null); n.escapes=3; o.hp=1; int sz=g.nemesis.list.size(); g.hurt(h,o,500f,0xffffff,false); if(g.nemesis.list.size()>sz){ av++; Nemesis.Nem a2=g.nemesis.list.get(g.nemesis.list.size()-1); chk(a2.sworn!=null&&a2.level>=n.level+2-0&&a2.state==Nemesis.ALIVE&&a2.u==null,"avenger shape"); } } chk(av>2&&av<18,"about 40% avengers "+av); }
  // ---- grudge
  { Game g=fresh(); Game.Unit h=g.roster.get(0); Game.Unit o=foe(g,Defs.ORC,4,3f); Nemesis.Nem n=g.nemesis.promote(o,2,h.name); n.traits.clear(); n.traits.add("regen"); n.traits.add("vamp"); n.traits.add("frail"); o.hp=o.maxhp=900; float sd=g.nemesis.adjust(o,h,100f),hd=g.nemesis.adjust(h,o,100f); chk(Math.abs(sd-120f)<0.1f&&Math.abs(hd-115f)<0.1f,"grudge both ways "+sd+" "+hd); }
  // ---- parley, turncoat, betrayal
  { Game g=fresh(); Game.Unit h=g.roster.get(0); Game.Unit o=foe(g,Defs.ORC,4,3f); Nemesis.Nem n=g.nemesis.promote(o,2,"Aldric"); chk(g.nemesis.parleyBlock(n)!=null,"needs intel"); n.known=true; chk(g.nemesis.parleyBlock(n)==null&&g.nemesis.parleyChance(n)>0.14f,"parley ready");
   int ok=0,fail=0; for(int i=0;i<40;i++){ Game g2=fresh(); Game.Unit o2=foe(g2,Defs.ORC,4,3f); Nemesis.Nem n2=g2.nemesis.promote(o2,2,"X"); n2.known=true; int lv=n2.level; int gb=g2.gold; g2.nemesis.parley(n2); if(n2.state==Nemesis.TURNCOAT){ ok++; chk(o2.dead&&n2.u!=null&&n2.u.kind==1&&n2.u.rank==4&&n2.u.nem==1&&g2.active.team.members.contains(n2.u)&&n2.u.name.equals(n2.full())&&g2.gold<gb,"turncoat joins"); } else { fail++; chk(n2.level==lv+1&&g2.gold<gb&&n2.state==Nemesis.ALIVE,"failed parley punished"); } } chk(ok>10&&fail>2,"parley is a gamble "+ok+"/"+fail);
   g.gold=100000; for(int i=0;i<20&&n.state!=Nemesis.TURNCOAT;i++) g.nemesis.parley(n); chk(n.state==Nemesis.TURNCOAT,"eventually turns"); Game.Unit tc=n.u;
   Game ld=Game.load(g.save()); Nemesis.Nem ln=ld.nemesis.list.get(0); ld.nemesis.tick(1.1f); boolean found=false; for(Game.Team t:ld.teams) for(Game.Unit m:t.members) if(m.kind==1&&m.nem==1&&m.name.equals(ln.full())) found=true; chk(ln.state==Nemesis.TURNCOAT&&found&&ln.u!=null,"turncoat persists and relinks");
   g.align=-60f; g.gold=0; int bt=0; for(int i=0;i<4000&&n.state==Nemesis.TURNCOAT;i++) g.nemesis.tick(5f); chk(n.state==Nemesis.ALIVE&&n.betrayals==1&&n.u!=null&&n.u.kind==2&&n.u.target==g.active&&n.victim.equals(g.active.name),"betrays eventually"); chk(!g.active.team.members.contains(tc),"traitor leaves squad");
   // death in service
   Game g3=fresh(); Game.Unit o3=foe(g3,Defs.ORC,4,3f); Nemesis.Nem n3=g3.nemesis.promote(o3,2,"X"); n3.known=true; for(int i=0;i<30&&n3.state!=Nemesis.TURNCOAT;i++) g3.nemesis.parley(n3); Game.Unit tc3=n3.u; Game.Unit e=foe(g3,Defs.ORC,3,2f); tc3.hp=1; g3.hurt(e,tc3,99f,0xffffff,false); chk(n3.state==Nemesis.LOST,"turncoat can die"); }
  // ---- soldier of a stale temporary garrison team ascends: the hero must land in the player's real team
  { Game g=fresh(); Game.Team gt=g.newTeam("Garrison of Test"); gt.temp=true; gt.real=true; Game.Unit s=g.makeSoldier(1,5,g.active.x,g.active.z); g.addToTeam(gt,s); g.teams.remove(gt); int rs=g.roster.size(); g.nemesis.ascend(s,"Troll");
   chk(g.roster.size()==rs+1,"ascended from stale team"); Game.Unit nh=g.roster.get(g.roster.size()-1); int in=0; for(Game.Team t:g.teams) if(t.members.contains(nh)) in++; chk(in==1&&nh.inWorld&&nh.team==g.active.team,"hero in exactly one live team, in world: in="+in+" inWorld="+nh.inWorld); }
  // ---- rivalry
  { Game g=fresh(); for(int i=0;i<2;i++){ Game.Unit o=foe(g,Defs.ORC,4+i*3,3f); g.nemesis.promote(o,2,null); o.dead=true; g.units.remove(o); g.nemesis.list.get(i).u=null; } int s0=g.nemesis.list.get(0).level+g.nemesis.list.get(1).level; boolean moved=false; for(int i=0;i<20;i++){ g.nemesis.rivalry(); if(g.nemesis.list.get(0).level+g.nemesis.list.get(1).level!=s0||g.nemesis.list.get(0).level!=4+2) { moved=true; break; } } chk(moved,"rivalry shifts levels"); }
  System.out.println("FAILS="+f); } }
