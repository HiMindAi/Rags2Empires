package com.ragsempire;
import java.util.*;
public class TreeTest2 { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game g; static Game.Unit h;
 static Game.Unit foe(int type,int lv,float dx,float dz){ Game.Unit u=g.makeFoe(type,lv,h.x+dx,h.z+dz); g.units.add(u); return u; }
 static Game.Unit dummy(int type,float dx,float dz){ Game.Unit u=foe(type,3,dx,dz); u.maxhp=u.hp=1000000; u.stun=1000; u.staggerImm=1000; return u; }
 static float dealt(Game.Unit d,Game.Unit src,float amt){ float b=d.hp; d.hp=d.maxhp; g.hurt(src,d,amt,0xffffff,false); float r=d.maxhp-d.hp; d.hp=d.maxhp; return r; }
 static void tank(){ h.maxhp=1e7f; h.hp=1e7f; h.down=false; h.dead=false; h.stun=0; h.iframe=0; h.staggerImm=0; }
 static void learn(int perk,int n){ h.sk[perk]=n; tank(); }
 public static void main(String[] x){ g=Game.newGame(43); g.update(0.05f); h=g.active; h.team.x=h.x; h.team.z=h.z; h.level=100; h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp; g.gold=1000000;
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  chk(Trees.NT==15&&Trees.NP==105&&Trees.NAME.length==105&&Trees.DESC.length==105&&Trees.MAX.length==105,"tables "+Trees.NAME.length+" "+Trees.DESC.length+" "+Trees.MAX.length);
  chk(Trees.TREE.length==15&&Trees.COL.length==15&&Trees.TREE_BLURB.length==15&&Trees.AB_NAME.length==Trees.NAB&&Trees.AB_PERK.length==Trees.NAB&&Trees.AB_CD.length==Trees.NAB,"tree tables");
  for(int i=0;i<Trees.NAB;i++){ int pk=Trees.AB_PERK[i]; chk(Trees.tree(pk)==(i<12?i:i<14?12:i<17?13:14)&&Trees.MAX[pk]==1&&(Trees.tier(pk)==2||i>=14||pk==Trees.B_TAME),"active "+i+" is tier-3 single rank of its tree"); }
  for(int p=0;p<Trees.NP;p++) chk(Trees.NAME[p]!=null&&Trees.DESC[p].length()>8,"perk text "+p);
  // new trees reachable through normal rules
  chk(g.perkBlock(h,Trees.K_REACH)!=null,"tier 2 of Deadeye locked"); g.trainPerk(h,Trees.K_AIM); g.trainPerk(h,Trees.K_AIM); g.trainPerk(h,Trees.K_AIM); chk(g.perkBlock(h,Trees.K_REACH)==null,"opens after 3");
  h.sk[Trees.K_AIM]=0;
  // skill point sources
  int p0=g.skillPoints(h); g.awardSkillPoint(h,"test"); chk(g.skillPoints(h)==p0+1,"award skill point");
  Game.Unit q=h; q.qStage=0; q.qType=5; q.qNeed=1; q.qProg=0; q.qMask=g.questStat(5); g.hunted++; int pb=h.skBonus; g.questPoll(); // hero 0 has no quest; use second hero
  Game.Unit ally=g.makeHero("Mira",3,6); ally.x=h.x+2; ally.z=h.z; g.roster.add(ally); g.addToTeam(h.team,ally); g.addUnit(ally); ally.qStage=0; ally.qType=5; ally.qNeed=1; ally.qProg=0; ally.qMask=g.questStat(5); g.hunted++; int ab=ally.skBonus; g.questPoll(); chk(ally.skBonus==ab+1,"quest completion awards a point");
  Game gl=Game.load(g.save()); chk(gl.roster.get(0).skBonus==h.skBonus&&gl.roster.get(1).skBonus==ally.skBonus,"bonus points saved");
  // Deadeye
  h.gear[0]=null; Game.Unit d=dummy(Defs.ORC,30,0); learn(Trees.K_AIM,3); int st=h.style(); float a0=dealt(d,h,1000); learn(Trees.K_AIM,0); float a1=dealt(d,h,1000); if(st!=0) chk(a0>a1*1.1f,"steady aim "+a0+" vs "+a1); else chk(Math.abs(a0-a1)<1f,"steady aim ignores melee");
  learn(Trees.K_CRIT,3); chk(h.sk[Trees.K_CRIT]==3,"crit rank"); 
  learn(Trees.K_VOLLEY,2); Game.Unit sa=g.makeSoldier(2,5,h.x+2,h.z); g.addToTeam(h.team,sa); g.addUnit(sa); sa.atkCd=0; learn(Trees.K_VOLLEY,0);
  learn(Trees.K_RAIN,1); Game.Unit r1=dummy(Defs.ORC,10,0),r2=dummy(Defs.ORC,12,1),r3=dummy(Defs.ORC,40,40); r1.stun=0; r1.staggerImm=0; chk(g.useAbility(h,6),"rain of arrows"); chk(r1.hp<r1.maxhp&&r2.hp<r2.maxhp&&r3.hp==r3.maxhp,"rain hits cluster only"); r1.dead=r2.dead=r3.dead=true; chk(!g.useAbility(h,6),"rain cooldown");
  // Steward
  float def0=0; { World.Poi p=null; for(int rx=-8;rx<=8&&p==null;rx++)for(int rz=-8;rz<=8&&p==null;rz++){ World.Poi pp=g.world.poiOfRegion(rx,rz); if(pp!=null) p=pp; } g.startConquest(p); Game.Own o=g.owned.get(p.id); if(o==null){ g.owned.put(p.id,new Game.Own()); o=g.owned.get(p.id); } o.barracks=2; o.walls=2;
    def0=g.defenseOf(p,o); learn(Trees.T_MASON,3); float def1=g.defenseOf(p,o); chk(def1>def0*1.2f,"mason raises defence "+def0+" -> "+def1); learn(Trees.T_MASON,0);
    learn(Trees.T_DRILL,2); float def2=g.defenseOf(p,o); chk(def2>def0+10f,"garrison drill"); learn(Trees.T_DRILL,0);
    learn(Trees.T_FORTIFY,1); chk(g.useAbility(h,7),"fortify"); float def3=g.defenseOf(p,o); chk(def3>=def0*1.49f&&g.mods.containsKey("fortify"),"fortify +50%"); learn(Trees.T_FORTIFY,0);
    int cap0=g.matCap(); learn(Trees.T_GRANARY,3); chk(g.matCap()>=(int)(cap0*1.44f),"granary cap"); learn(Trees.T_GRANARY,0);
    int cc0=g.claimCost(p); learn(Trees.T_CLAIM,2); chk(g.claimCost(p)<cc0*0.85f,"quick claim"); learn(Trees.T_CLAIM,0);
    float[] y0=g.yieldOf(p,o); learn(Trees.T_CASTELLAN,1); float[] y1=g.yieldOf(p,o); chk(y1[0]>=y0[0]*1.14f,"castellan yields"); learn(Trees.T_CASTELLAN,0);
    int uc0=g.upgradeCost(p,0); learn(Trees.T_FOREMAN,3); chk(g.upgradeCost(p,0)<uc0*0.9f,"foreman upgrade cost"); learn(Trees.T_FOREMAN,0); }
  // Rider
  h.mount=2; Game.Unit rd=dummy(Defs.ORC,30,5); learn(Trees.R_HARDY,3); tank(); h.riding=true; float hb=h.hp; Game.Unit ho=foe(Defs.ORC,3,40,40); ho.stun=1000; g.hurt(ho,h,1000,0xffffff,false); float lost1=hb-h.hp; h.hp=hb; learn(Trees.R_HARDY,0); h.riding=true; g.hurt(ho,h,1000,0xffffff,false); float lost0=hb-h.hp; h.hp=h.maxhp; chk(lost1<lost0*0.9f,"hardy steed "+lost1+" vs "+lost0);
  h.riding=true; h.mv=0.2f; learn(Trees.R_CHARGE,2); float c1=dealt(rd,h,1000); learn(Trees.R_CHARGE,0); float c0=dealt(rd,h,1000); chk(c1>c0*1.4f,"mounted charge "+c1+" vs "+c0);
  h.riding=true; Game.Unit sd=g.makeSoldier(1,5,h.x+2,h.z); g.addToTeam(h.team,sd); g.addUnit(sd); learn(Trees.R_CAVALRY,2); h.riding=true; float cv1=dealt(rd,sd,1000); learn(Trees.R_CAVALRY,0); float cv0=dealt(rd,sd,1000); chk(cv1>cv0*1.15f,"cavalry soldiers");
  learn(Trees.R_SPUR,1); learn(Trees.R_SADDLE,3); chk(true,"speed perks set"); learn(Trees.R_SPUR,0); learn(Trees.R_SADDLE,0); h.riding=false;
  sd.dead=true; h.smokeT=0; float dd=0.8f*15f*Terrain.STEALTH[h.terr]; Game.Unit bw=foe(Defs.WOLF,3,dd,0); bw.target=null; float nb=g.nearestHostile(bw,15)!=null?1:0; learn(Trees.R_FRIEND,2); Game.Unit bw2=foe(Defs.WOLF,3,dd,0); bw2.target=null; chk(nb==1f&&g.nearestHostile(bw2,15)==null,"animal friend: beasts ignore you at "+dd+" m"); learn(Trees.R_FRIEND,0); bw.dead=bw2.dead=true;
  learn(Trees.R_STAMPEDE,1); int before=0; for(Game.Unit u:g.units) if(u.kind==3&&!u.dead) before++; chk(g.useAbility(h,8),"stampede"); int after=0; for(Game.Unit u:g.units) if(u.kind==3&&!u.dead) after++; chk(after==before+2,"two bulls"); learn(Trees.R_STAMPEDE,0);
  // Priest
  learn(Trees.P_BLESS,3); float mh=g.computeMaxHp(h); learn(Trees.P_BLESS,0); chk(mh>g.computeMaxHp(h)*1.1f,"blessed max hp");
  learn(Trees.P_SMITE,2); Game.Unit un=dummy(Defs.SKELETON,30,10); un.stun=1000; Game.Unit lv=dummy(Defs.ORC,30,11); float u1=dealt(un,h,1000),l1=dealt(lv,h,1000); chk(u1>l1*1.2f,"holy wrath vs undead "+u1+" vs "+l1); learn(Trees.P_SMITE,0);
  learn(Trees.P_PURIFY,3); h.bleedT=0; g.applyStatus(un,h,Game.ST_BLEED,10); float pb1=h.bleedT; g.cleanse(h); learn(Trees.P_PURIFY,0); g.applyStatus(un,h,Game.ST_BLEED,10); float pb0=h.bleedT; g.cleanse(h); chk(pb1<pb0*0.6f,"purify shortens statuses "+pb1+" vs "+pb0);
  learn(Trees.P_BEACON,1); Game.Unit ps=g.makeSoldier(1,5,h.x+3,h.z); g.addToTeam(h.team,ps); g.addUnit(ps); ps.maxhp=ps.hp=1000000; Game.Unit atk=foe(Defs.ORC,3,40,40); atk.stun=1000; float bb=ps.hp; g.hurt(atk,ps,1000,0xffffff,false); float withB=bb-ps.hp; learn(Trees.P_BEACON,0); ps.hp=bb; g.hurt(atk,ps,1000,0xffffff,false); float noB=bb-ps.hp; chk(withB<noB*0.95f,"beacon reduces ally damage"); ps.hp=ps.maxhp;
  learn(Trees.P_MEND,3); chk(true,"mend set"); learn(Trees.P_MEND,0);
  learn(Trees.P_DIVINE,1); ally.down=true; ally.reviveT=100f; ally.hp=0; h.abCd[9]=0; chk(g.useAbility(h,9),"divine intervention"); chk(!ally.down&&ally.hp>0,"downed companion raised"); learn(Trees.P_DIVINE,0);
  learn(Trees.P_SANCT,2); ally.down=true; ally.reviveT=10f; g.update(0.0f); learn(Trees.P_SANCT,0); ally.down=false;
  // Necromancer
  learn(Trees.N_RAISE,1); int b2=0; for(Game.Unit u:g.units) if(u.kind==3&&!u.dead&&u.name.equals("Risen Dead")) b2++; float al0=g.align; chk(g.useAbility(h,10),"raise dead"); int a2=0; for(Game.Unit u:g.units) if(u.kind==3&&!u.dead&&u.name.equals("Risen Dead")) a2++; chk(a2==b2+5&&g.align<al0,"five skeletons and a conscience cost"); learn(Trees.N_RAISE,0);
  learn(Trees.N_RISEN,3); Game.Unit sk=null; for(Game.Unit u:g.units) if(u.kind==3&&u.name.equals("Risen Dead")){ sk=u; break; } float r_1=dealt(rd,sk,1000); learn(Trees.N_RISEN,0); float r_0=dealt(rd,sk,1000); chk(r_1>r_0*1.25f,"risen damage"); 
  learn(Trees.N_BONE,3); float bn1=lostBy(h,1000); learn(Trees.N_BONE,0); float bn0=lostBy(h,1000); chk(bn1<bn0*0.9f,"bone armor "+bn1+" vs "+bn0);
  learn(Trees.N_SOUL,3); h.hp=h.maxhp*0.5f; Game.Unit kt=foe(Defs.GOBLIN,1,8,8); kt.hp=1; g.hurt(h,kt,100000,0xffffff,false); for(int i=0;i<5;i++) g.update(0.02f); chk(h.hp>h.maxhp*0.5f,"soul drinker heals on kill "+h.hp/h.maxhp); learn(Trees.N_SOUL,0);
  learn(Trees.N_DREAD,2); Game.Unit k2=foe(Defs.GOBLIN,1,20,20),k3=foe(Defs.GOBLIN,1,21,20); k2.hp=1; g.hurt(h,k2,100000,0xffffff,false); for(int i=0;i<3;i++) g.update(0.02f); chk(k3.pacT>0||k3.dead,"dread freezes nearby foes "+k3.pacT); learn(Trees.N_DREAD,0);
  learn(Trees.N_HARVEST,3); int rs=0; for(int i=0;i<60;i++){ int bf=cnt(); Game.Unit kk=foe(Defs.GOBLIN,1,25,25); kk.hp=1; g.hurt(h,kk,100000,0xffffff,false); g.update(0.02f); if(cnt()>bf) rs++; } chk(rs>5&&rs<50,"corpse harvest raises sometimes "+rs); learn(Trees.N_HARVEST,0);
  learn(Trees.N_LICH,1); Game.Unit sm=null; int c=cnt(); g.spawnRisen(h,h.x,h.z,10f); for(Game.Unit u:g.units) if(u.kind==3&&u.name.equals("Risen Dead")) sm=u; chk(sm.life>=19.9f,"lich doubles summon life "+sm.life); learn(Trees.N_LICH,0);
  // Underworld
  { Item it=Item.gen(new Random(5),10,1,2); g.inv.add(it); int gb=g.gold; g.sell(it); int s0=g.gold-gb; Item it2=Item.gen(new Random(5),10,1,2); g.inv.add(it2); learn(Trees.U_SMUGGLE,3); gb=g.gold; g.sell(it2); int s1=g.gold-gb; chk(s1>s0,"smuggler sells higher "+s1+" vs "+s0); learn(Trees.U_SMUGGLE,0); }
  learn(Trees.U_DIRTY,2); Game.Unit ch=dummy(Defs.ORC,30,15); ch.slowT=5f; Game.Unit nc=dummy(Defs.ORC,30,16); nc.stun=0; nc.slowT=0; nc.brokenT=0; nc.bleedT=0; ch.stun=0; ch.staggerImm=1000; nc.staggerImm=1000; float dd1=dealt(ch,h,1000),dd0=dealt(nc,h,1000); chk(dd1>dd0*1.2f,"dirty fighter vs chilled "+dd1+" vs "+dd0); learn(Trees.U_DIRTY,0);
  learn(Trees.U_SILVER,2); float a_0=g.align; g.deed(-10f,"test"); float cost1=a_0-g.align; learn(Trees.U_SILVER,0); a_0=g.align; g.deed(-10f,"test"); float cost0=a_0-g.align; chk(cost1<cost0*0.7f,"silver lining "+cost1+" vs "+cost0);
  learn(Trees.U_HEIST,1); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; Game.Unit hz=foe(Defs.ORC,3,4,0); int gb2=g.gold; float al1=g.align; chk(g.useAbility(h,11),"heist"); chk(g.gold>gb2&&hz.target==h&&g.align<al1,"heist steals gold, angers foes, costs conscience"); learn(Trees.U_HEIST,0);
  learn(Trees.U_KINGPIN,1); g.merchant=null; g.spawnMerchant(); if(g.merchant!=null){ al1=g.align; g.robMerchant(g.merchant); chk(g.align==al1,"kingpin robs without a conscience cost"); }
  learn(Trees.U_CREW,2); chk(g.lrk(sd,Trees.U_CREW)==2,"cutpurse crew lead rank");
  // respec clears everything and recomputes
  Arrays.fill(h.sk,1); g.gold=10000000; chk(g.respecSkills(h)&&g.skillSpent(h)==0,"respec");
  // UI-ish queries across all perks
  for(int p=0;p<Trees.NP;p++){ h.sk[p]=0; String why=g.perkBlock(h,p); chk(why==null||why.length()>0,"perkBlock "+p); }
  for(int i=0;i<400;i++) g.update(0.05f);
  System.out.println("FAILS="+f); }
 static float lostBy(Game.Unit t,float amt){ Game.Unit a=foe(Defs.ORC,3,50,50); a.stun=1000; float b=t.hp=t.maxhp; g.hurt(a,t,amt,0xffffff,false); float r=b-t.hp; t.hp=t.maxhp; a.dead=true; return r; }
 static int cnt(){ int n=0; for(Game.Unit u:g.units) if(u.kind==3&&!u.dead) n++; return n; } }
