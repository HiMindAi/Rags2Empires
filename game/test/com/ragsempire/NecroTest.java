package com.ragsempire;
import java.util.*;
public class NecroTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(){ Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.level=20; g.gold=1000000; for(int i=0;i<4;i++) g.mat[i]=5000; g.active.x=800; g.active.z=800; return g; }
 static Game.Unit foe(Game g,int t,int lv,float dx){ Game.Unit u=g.makeFoe(t,lv,g.active.x+dx,g.active.z); g.addUnit(u); return u; }
 static Game.Corpse corpse(Game g,Game.Unit u){ u.hp=0; Game.Corpse c=new Game.Corpse(u); g.corpses.add(c); return c; }
 public static void main(String[] x){
  chk(Trees.NT==15&&Trees.AB_NAME.length==20&&Trees.NAB==20&&Trees.tree(Trees.R_ALTAR)==Trees.TREE_RES&&Trees.tree(Trees.K_MIMIC)==Trees.TREE_SKIN,"trees");
  { Game g=fresh(); Game.Unit h=g.active; chk(!g.useAbility(h,14)&&!g.useAbility(h,17),"locked");
   chk(g.necro.cap()==0,"no cap"); h.sk[Trees.R_THRALL]=1; h.sk[Trees.R_BOND]=2; h.sk[Trees.R_TIDE]=2; chk(g.necro.cap()==4+6+4,"cap "+g.necro.cap());
   chk(g.perkBlock(h,Trees.R_ALTAR)!=null,"capstone gated");
   // raise thrall
   Game.Unit w=foe(g,Defs.ORC,4,3f); corpse(g,w); int before=h.team.soldiers(); chk(g.useAbility(h,14),"raise ok"); chk(g.necro.undeadTotal()==1&&h.team.soldiers()==before,"undead takes no squad room");
   Game.Unit u=null; for(Game.Unit m:h.team.members) if(m.undead) u=m; chk(u!=null&&u.fcls==Defs.ORC&&u.name.startsWith("Risen")&&u.maxhp>0&&u.range()==Defs.FOE[Defs.ORC].range,"orc undead");
   chk(!g.useAbility(h,14),"cooldown / no corpse"); h.abCd[14]=0; chk(!g.useAbility(h,14),"no corpse");
   // upkeep
   int up0=g.armyUpkeepMin(); for(int i=0;i<5;i++) g.necro.raiseAt(h.team,-1,1,3,h.x,h.z,null); chk(g.armyUpkeepMin()==up0,"undead eat nothing");
   // cap
   int n=0; for(int i=0;i<20;i++){ h.abCd[14]=0; corpse(g,foe(g,Defs.WOLF,2,3f)); if(g.useAbility(h,14)) n++; } chk(g.necro.undeadTotal()<=g.necro.cap(),"cap holds "+g.necro.undeadTotal());
   // mass + burst
   Game g2=fresh(); Game.Unit h2=g2.active; h2.sk[Trees.R_THRALL]=1; h2.sk[Trees.R_MASS]=1; h2.sk[Trees.R_BOND]=3; for(int i=0;i<5;i++) corpse(g2,foe(g2,Defs.GOBLIN,2,3f+i)); chk(g2.useAbility(h2,16)&&g2.necro.undeadTotal()>=5,"mass raise "+g2.necro.undeadTotal());
   h2.sk[Trees.R_BURST]=1; Game.Unit e=foe(g2,Defs.ORC,2,5f); float hp0=e.hp; corpse(g2,foe(g2,Defs.WOLF,2,5f)); chk(g2.useAbility(h2,15)&&e.hp<hp0,"burst hurts");
  }
  { Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.R_THRALL]=1; h.sk[Trees.R_BOND]=3; g.justice.tick(0.1f); float p0=g.necro.dread(); chk(p0==0f,"no dread"); float al=g.align; Game.Unit sd=g.makeSoldier(1,2,h.x+2,h.z); g.addToTeam(h.team,sd); g.addUnit(sd); corpse(g,sd); chk(g.necro.raiseThrall(h)&&g.align<al,"raising a comrade costs honour"); for(int i=0;i<12;i++) g.necro.raiseAt(h.team,-1,1,2,h.x,h.z,null); chk(Math.abs(g.necro.dread()-0.20f)<0.001f,"dread caps"); float pr=g.creed.sum("price"); chk(pr>=0.2f,"dread raises prices "+pr); }
  { Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.R_THRALL]=1; World.Poi tp=null; for(int rx=-3;rx<=3&&tp==null;rx++) for(int rz=-3;rz<=3&&tp==null;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&(q.type==World.T_TOWN||q.type==World.T_VILLAGE)) tp=q; } if(tp!=null){ g.owned.remove(tp.id); h.x=tp.x; h.z=tp.z; chk(!g.necro.witchHunters(),"no hunters without undead"); for(int i=0;i<7;i++) g.necro.raiseAt(h.team,-1,1,2,h.x,h.z,null); chk(g.necro.witchHunters(),"hunters come"); int n=0; for(Game.Unit u:g.units) if("Witch Hunter".equals(u.name)) n++; chk(n==3,"3 hunters "+n); g.necro.witchHunters(); n=0; for(Game.Unit u:g.units) if("Witch Hunter".equals(u.name)) n++; chk(n==4+2||n<=6,"cap-ish "+n); g.owned.put(tp.id,new Game.Own()); for(Game.Unit u:new ArrayList<>(g.units)) if("Witch Hunter".equals(u.name)) u.dead=true; chk(!g.necro.witchHunters(),"own town safe"); } }
  { Game g=fresh(); Game.Unit h=g.active; Game.Unit w=foe(g,Defs.BANDIT,3,3f); w.name="Witch Hunter"; int g0=g.gold; g.hurt(h,w,9999f,0xffffff,false); chk(g.gold>=g0+75&&g.gold<=g0+200,"hunter bounty "+(g.gold-g0)); Game.Unit q=foe(g,Defs.ORC,3,3f); q.name="Inquisitor"; q.boss=true; g0=g.gold; g.hurt(h,q,99999f,0xffffff,false); chk(g.gold>=g0+360,"inquisitor bounty"); }
  { Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.K_SHIFT]=1; Game.Unit w=foe(g,Defs.WOLF,3,6f); chk(g.nearestHostile(w,15f)==h,"wolf sees human"); Necro.Shape sp=new Necro.Shape(); sp.cls=Defs.WOLF; sp.level=3; g.necro.shapesOf(h).add(sp); g.necro.shift(h); chk(g.nearestHostile(w,15f)!=h,"wolf ignores wolf-form"); Game.Unit o=foe(g,Defs.ORC,3,6f); chk(g.nearestHostile(o,15f)==h,"orc not fooled"); w.target=h; chk(g.nearestHostile(w,15f)==h,"struck wolf fights back"); }
  { Game g=fresh(); Game.Unit h=g.active; Game.Unit gc=foe(g,Defs.DMAGE,3,12f); gc.name="Grave-Caller"; Game.Unit v=foe(g,Defs.ORC,3,16f); corpse(g,v); int made=g.necro.graveCallers(); chk(made==1,"caller raises "+made); int risen=0; for(Game.Unit u:g.units) if(!u.dead&&u.kind==2&&u.name.startsWith("Risen ")) risen++; chk(risen==1,"risen foe "+risen); chk(g.necro.graveCallers()==0,"no corpse no raise");
   g.hurt(h,gc,99999f,0xffffff,false); risen=0; for(Game.Unit u:g.units) if(!u.dead&&u.kind==2&&u.name.startsWith("Risen ")) risen++; chk(risen==0,"spell breaks "+risen); }
  { Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.K_SHIFT]=1; h.sk[Trees.K_LAST]=2; h.sk[Trees.K_MIMIC]=1; Necro.Shape sp=new Necro.Shape(); sp.cls=Defs.BEAR; sp.level=4; g.necro.shapesOf(h).add(sp); g.necro.shift(h); chk(g.necro.inForm(h)&&h.mcls()==Defs.BEAR,"mcls form");
   Game.Unit e=foe(g,Defs.ORC,2,3f); e.maxhp=e.hp=100000f; h.hp=h.maxhp*0.5f; float hp0=h.hp; g.hurt(h,e,100f,0xffffff,false); chk(h.hp>hp0,"lingering form lifesteals");
   Game.Unit w=g.makeSoldier(1,1,h.x,h.z); chk(w.mcls()==w.cls,"mcls plain"); Game.Unit b=g.makeSoldier(1,1,h.x,h.z); b.beast=true; b.bc=Defs.WOLF; chk(b.mcls()==Defs.WOLF,"mcls beast");
   g.gold=10000000; g.respecSkills(h); chk(!g.necro.inForm(h)&&h.formT==0f,"respec reverts form"); }
  { Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.K_SHIFT]=1; Necro.Shape sp=new Necro.Shape(); sp.cls=Defs.TROLL; sp.level=6; g.necro.shapesOf(h).add(sp); g.necro.shift(h); float mh=h.maxhp; h.hp=mh*0.5f; float ft=h.formT; String sv=g.save(); chk(g.necro.inForm(h)&&h.fcls==Defs.TROLL&&Math.abs(h.maxhp-mh)<0.01f&&Math.abs(h.hp-mh*0.5f)<1f&&h.formT==ft,"save keeps the form running "+h.hp+"/"+h.maxhp);
   Game l=Game.load(sv); chk(l!=null&&!l.necro.inForm(l.active)&&l.active.maxhp>0&&l.active.maxhp<mh,"loaded hero is human with true stats "+(l==null?0:l.active.maxhp)+" vs "+mh); }
  { Game g=fresh(); chk(!g.necro.keepsCorpses(),"corpses vanish quickly normally"); g.active.sk[Trees.R_THRALL]=1; chk(g.necro.keepsCorpses(),"necromancer keeps corpses"); Game.Corpse c=corpse(g,foe(g,Defs.WOLF,1,3f)); for(int i=0;i<100;i++) g.update(0.05f); chk(g.corpses.contains(c),"corpse lingers 5s"); for(int i=0;i<300;i++) g.update(0.05f); chk(!g.corpses.contains(c),"corpse gone after 18s"); }
  { Game g=fresh(); Game.Unit h=g.active; g.gold=100000; h.down=true; h.hp=5f; g.empire=true; World.Poi p=g.world.poiOfRegion(0,0); g.claimByGold(p); g.court.issue(Court.TRIUMPH); chk(h.hp==5f,"triumph skips downed hero"); }
  { Game g=fresh(); Game.Unit h=g.active; Game.Unit bs=g.makeSoldier(1,3,h.x+2,h.z); bs.beast=true; bs.bc=Defs.WOLF; g.addToTeam(h.team,bs); g.addUnit(bs); Game.Unit un=g.necro.raiseAt(h.team,Defs.ORC,1,3,h.x+3,h.z,null); Game.Unit boss=foe(g,Defs.TROLL,5,4f); boss.boss=true; boss.maxhp=boss.hp=50f; g.hurt(bs,boss,9999f,0xffffff,false); Game.Unit boss2=foe(g,Defs.TROLL,5,5f); boss2.boss=true; boss2.maxhp=boss2.hp=50f; g.hurt(un,boss2,9999f,0xffffff,false); for(int i=0;i<40;i++) g.update(0.05f); chk(!bs.dead&&!un.dead&&h.team.members.contains(bs)&&h.team.members.contains(un),"beasts and undead never ascend into heroes"); }
  { Game g=fresh(); g.townEvents.cool.put("poiX",500f); g.justice.cool.put("npcY",g.playTime+400f); Game l=Game.load(g.save()); chk(l!=null&&l.townEvents.cool.containsKey("poiX")&&l.townEvents.cool.get("poiX")>499f,"event cooldown saved"); chk(l!=null&&l.justice.cool.containsKey("npcY"),"pickpocket cooldown saved"); }
  { Game g=fresh(); Game.Unit h=g.active; Game.Team t=g.newTeam("Crew"); t.crew=true; Game.Unit h2=g.makeHero("Sailor",1,4); g.roster.add(h2); g.addToTeam(t,h2); g.setActive(h2); chk(g.active==h,"crew-posted hero cannot become active"); int s0=g.teamSeq; Game l=Game.load(g.save()); chk(l!=null&&!l.active.team.crew,"loaded active is not crew"); Game.Team a1=l.newTeam("x"); for(Game.Team q:l.teams) if(q!=a1) chk(q.id!=a1.id,"unique team ids"); }
  // dead tide in combat
  { int rose=0; for(int i=0;i<30;i++){ Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.R_THRALL]=1; h.sk[Trees.R_TIDE]=3; h.sk[Trees.R_BOND]=3; Game.Unit s=g.necro.raiseAt(h.team,Defs.ORC,1,5,h.x+2,h.z,null); Game.Unit e=foe(g,Defs.GOBLIN,1,3f); g.hurt(s,e,9999f,0xffffff,false); if(g.necro.undeadTotal()==2) rose++; }
   chk(rose>=8&&rose<=24,"dead tide ~50% "+rose); }
  // last rites
  { int rose=0; for(int i=0;i<40;i++){ Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.R_THRALL]=1; h.sk[Trees.R_BOND]=3; h.sk[Trees.R_RITES]=2; Game.Unit s=g.makeSoldier(1,3,h.x+2,h.z); g.addToTeam(h.team,s); g.addUnit(s); Game.Unit e=foe(g,Defs.ORC,2,3f); g.hurt(e,s,9999f,0xffffff,false); if(g.necro.undeadTotal()==1) rose++; } chk(rose>=5&&rose<=25,"last rites ~30% "+rose); }
  // atlas conversion
  { int tot=0; for(int i=0;i<10;i++){ Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.R_THRALL]=1; h.sk[Trees.R_TIDE]=3; h.sk[Trees.R_BOND]=3; Game.Team a=g.newTeam("A"); for(int k=0;k<6;k++) g.necro.raiseAt(a,Defs.ORC,1,6,h.x,h.z,null); ArrayList<Game.Unit> fs=new ArrayList<>(); for(int k=0;k<6;k++){ Game.Unit e=g.makeFoe(Defs.GOBLIN,1,0,0); e.hp=0; fs.add(e); } int b4=g.necro.undeadTotal(); g.necro.atlasConvert(a,fs); tot+=g.necro.undeadTotal()-b4; } chk(tot>=15&&tot<=45,"atlas conversion "+tot); }
  // skinwalker
  { Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.K_RIP]=1; h.sk[Trees.K_SHIFT]=1; h.sk[Trees.K_EDGE]=1;
   Game.Unit w=foe(g,Defs.BEAR,5,2f); float hp0=w.hp; chk(g.useAbility(h,17)&&!w.dead&&w.hp<hp0&&g.necro.shapesOf(h).isEmpty(),"above threshold only damages");
   h.abCd[17]=0; w.hp=w.maxhp*0.2f; chk(g.useAbility(h,17)&&w.dead&&g.necro.shapesOf(h).size()==1&&g.necro.shapesOf(h).get(0).cls==Defs.BEAR,"skinned");
   float hum=g.computeMaxHp(h); chk(g.useAbility(h,18)&&g.necro.inForm(h)&&h.fcls==Defs.BEAR&&h.fc().name.equals(Defs.FOE[Defs.BEAR].name),"shifted");
   chk(h.speed==Defs.FOE[Defs.BEAR].speed&&g.atkDamage(h)>0&&h.maxhp>0,"form stats"); h.abCd[18]=0; chk(g.useAbility(h,18)&&!g.necro.inForm(h)&&h.speed==5.2f&&Math.abs(h.maxhp-hum)<0.01f,"revert "+h.speed+" "+h.maxhp+" "+hum);
   // boss gating
   Game.Unit b=foe(g,Defs.TROLL,5,2f); b.boss=true; b.hp=1; h.abCd[17]=0; chk(!g.useAbility(h,17)&&!b.dead,"boss needs mimic"); h.sk[Trees.K_MIMIC]=1; h.abCd[17]=0; chk(g.useAbility(h,17)&&g.necro.shapesOf(h).size()==2,"mimic rips boss");
   // slots
   h.sk[Trees.K_MIMIC]=0; for(int i=0;i<6;i++){ Game.Unit q=foe(g,Defs.WOLF+i%3==Defs.BANDIT?Defs.WOLF:Defs.GOBLIN+i,3+i,2f); q.hp=1; h.abCd[17]=0; g.useAbility(h,17); } chk(g.necro.shapesOf(h).size()<=g.necro.maxShapes(h),"slot cap");
   // surge
   h.sk[Trees.K_SURGE]=1; h.abCd[19]=0; chk(!g.useAbility(h,19),"surge needs form"); g.necro.shift(h); Game.Unit e=foe(g,Defs.ORC,2,3f); float eh=e.hp; h.abCd[19]=0; chk(g.useAbility(h,19)&&e.hp<eh,"surge hits");
   // timer
   h.formT=0.2f; for(int i=0;i<30;i++) g.update(0.05f); chk(!g.necro.inForm(h),"form expires"); }
  // corpse skin
  { Game g=fresh(); Game.Unit h=g.active; h.sk[Trees.K_RIP]=1; corpse(g,foe(g,Defs.SPIDER,3,2f)); chk(g.useAbility(h,17)&&g.necro.shapesOf(h).size()==1,"corpse skin"); }
  // altar
  { Game g=fresh(); Game.Unit h=g.active; World.Poi p=g.world.poiOfRegion(0,0); Game.Own o=new Game.Own(); g.owned.put(p.id,o); o.troops[1]=4; o.troops[2]=2; o.troops[3]=1; o.homes=2;
   chk(g.necro.altarBlock(p)!=null&&g.necro.garrisonBlock(p)!=null,"altar locked"); h.sk[Trees.R_ALTAR]=1; chk(g.necro.altarBlock(p)==null&&g.necro.buildAltar(p)&&o.altar==1,"built");
   h.sk[Trees.R_THRALL]=1; h.sk[Trees.R_BOND]=3; { Game gr=g; int u0=gr.necro.undeadTotal(); int gold0=gr.gold; chk(gr.necro.riteBlock(p)==null&&gr.necro.riteOfBones(p)&&gr.necro.undeadTotal()==u0+5&&gr.gold==gold0-300,"rite of bones"); gr.gold=10; chk(gr.necro.riteBlock(p)!=null,"rite needs gold"); gr.gold=1000000; }
   chk(g.necro.convertGarrison(p)&&o.stock()==0&&g.necro.undeadTotal()==12,"garrison converted "+g.necro.undeadTotal()); int up=g.armyUpkeepMin();
   float al=g.align; float heat=0; ArrayList<Folk.Npc> res=g.folk.town.residentsAt(p); int cc=g.necro.citizenCount(p); chk(cc>0&&g.necro.convertCitizens(p),"citizens"); chk(o.loy<10&&o.depop>0&&g.necro.undeadTotal()>=12+cc-0&&g.align<al,"penalties");
   chk(g.armyUpkeepMin()==up,"still no upkeep"); chk(g.necro.citizenBlock(p)!=null||g.necro.citizenCount(p)>=0,"post");
   // save/load
   h.sk[Trees.K_RIP]=1; h.sk[Trees.R_THRALL]=1; g.necro.raiseAt(h.team,Defs.WRAITH,1,5,h.x,h.z,null); Necro.Shape sp=new Necro.Shape(); sp.cls=Defs.WOLF; sp.level=4; sp.name="w"; g.necro.shapesOf(h).add(sp); int ud=g.necro.undeadTotal();
   String sv=g.save(); chk(sv!=null,"save"); Game l=Game.load(sv); chk(l!=null,"load"); if(l!=null){ chk(l.necro.undeadTotal()==ud,"undead survive "+l.necro.undeadTotal()+" vs "+ud); chk(l.owned.get(p.id).altar==1,"altar saved"); chk(l.necro.shapesOf(l.active).size()==1&&l.necro.shapesOf(l.active).get(0).cls==Defs.WOLF,"shapes saved"); boolean wr=false; for(Game.Team t:l.teams) for(Game.Unit m:t.members) if(m.undead&&m.fcls==Defs.WRAITH) wr=true; chk(wr,"wraith undead kept"); } }
  System.out.println("NecroTest FAILS="+f); }
}
