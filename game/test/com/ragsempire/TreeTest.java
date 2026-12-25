package com.ragsempire;
import java.util.*;
public class TreeTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game g;
 static Game.Unit foe(int type,int lv,float dx,float dz){ Game.Unit u=g.makeFoe(type,lv,g.active.x+dx,g.active.z+dz); g.units.add(u); return u; }
 static Game.Unit soldier(){ Game.Unit s=g.makeSoldier(1,5,g.active.x+2,g.active.z); g.addToTeam(g.active.team,s); g.addUnit(s); return s; }
 public static void main(String[] x){ g=Game.newGame(41); g.update(0.05f); Game.Unit h=g.active; h.team.x=h.x; h.team.z=h.z; h.level=100; h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp; g.gold=100000;
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  // data integrity
  chk(Trees.NAME.length==Trees.NP&&Trees.DESC.length==Trees.NP&&Trees.MAX.length==Trees.NP,"tree tables sized "+Trees.NAME.length+","+Trees.DESC.length+","+Trees.MAX.length);
  chk(Trees.AB_PERK.length==Trees.NAB&&Trees.AB_NAME.length==Trees.NAB&&Trees.AB_CD.length==Trees.NAB,"ability tables");
  for(int i=0;i<Trees.NAB;i++) chk(Trees.MAX[Trees.AB_PERK[i]]==1&&(Trees.tier(Trees.AB_PERK[i])==2||Trees.idx(Trees.AB_PERK[i])>=2&&i>=14||Trees.AB_PERK[i]==Trees.B_TAME||Trees.AB_PERK[i]==Trees.R_THRALL||Trees.AB_PERK[i]==Trees.K_RIP),"active perk is a tier-3 single rank "+i);
  // points and tiers
  chk(g.skillPoints(h)==99,"points "+g.skillPoints(h));
  chk(g.perkBlock(h,Trees.S_CUT)!=null&&g.perkBlock(h,Trees.S_CUT).startsWith("Needs"),"tier 2 locked");
  chk(g.trainPerk(h,Trees.S_LIGHT)&&g.trainPerk(h,Trees.S_LIGHT)&&g.trainPerk(h,Trees.S_LIGHT)&&!g.trainPerk(h,Trees.S_LIGHT),"rank cap 3");
  chk(g.perkBlock(h,Trees.S_CUT)==null,"tier 2 opens after 3 points"); chk(g.perkBlock(h,Trees.S_SMOKE)!=null,"tier 3 still locked");
  for(int i=0;i<3;i++) g.trainPerk(h,Trees.S_EYES); g.trainPerk(h,Trees.S_CUT); chk(g.treeSpent(h,0)==7,"7 points in Shadow"); chk(g.perkBlock(h,Trees.S_SMOKE)==null,"tier 3 opens at 7");
  chk(g.skillPoints(h)==99-7,"points spent "+g.skillPoints(h));
  chk(g.trainPerk(h,Trees.S_SMOKE)&&g.trainPerk(h,Trees.S_COMPANY)&&g.trainPerk(h,Trees.S_COMPANY)&&g.trainPerk(h,Trees.S_ASSASSIN),"stealth capstones");
  // sneak bonuses
  chk(Math.abs(g.sneakSpeedOf(h)-0.3f)<0.001f,"sneak speed "+g.sneakSpeedOf(h)); chk(Math.abs(g.silentOf(h)-0.24f)<0.001f,"silent "+g.silentOf(h));
  Game.Unit s=soldier(); chk(g.silentOf(s)>=0.119f,"troops share stealth "+g.silentOf(s)); chk(g.sneakSpeedOf(s)>=0.149f,"troops share sneak speed "+g.sneakSpeedOf(s));
  // ambush stance
  chk(g.stanceOk(3)&&!g.stanceOk(4),"ambush stance unlocked, wall not"); h.team.stance=3; g.sneakIn=false; g.combatTick(h,0.01f); g.combatTick(s,0.01f); chk(s.sneak,"ambush stance makes troops sneak"); h.team.stance=0; g.combatTick(s,0.01f); chk(!s.sneak,"normal stance does not");
  chk(g.nextStance(0)==1&&g.nextStance(1)==2&&g.nextStance(2)==3&&g.nextStance(3)==0,"stance cycle skips locked wall");
  // assassin's creed executes
  h.sneak=true; g.sneakIn=true; Game.Unit v=foe(Defs.ORC,3,1.5f,0); v.maxhp=v.hp=5000; v.target=null; v.stun=1000; v.face=(float)Math.atan2(h.x-v.x,h.z-v.z)+3.14159f; h.atkCd=0; h.face=(float)Math.atan2(v.x-h.x,v.z-h.z); h.rollCd=2f; g.basicAttack(h,v); chk(v.hp<=0||v.dead,"assassin execute kills 5000hp orc: hp="+v.hp); chk(h.rollCd==0f,"execute refreshes roll");
  // smoke
  Game.Unit sm=foe(Defs.ORC,3,6,0); sm.target=h; g.sneakIn=false; chk(g.useAbility(h,0),"smoke"); chk(sm.target==null&&h.smokeT>0&&s.smokeT>0,"foes lose track, team vanishes"); chk(g.nearestHostile(sm,30)==null,"smoked team cannot be seen"); chk(!g.useAbility(h,0)&&h.abCd[0]>0,"smoke cooldown");
  // warcraft
  for(int i=0;i<3;i++) g.trainPerk(h,Trees.C_MASTERY); for(int i=0;i<2;i++) g.trainPerk(h,Trees.C_POISE); g.trainPerk(h,Trees.C_PARRY); chk(g.treeSpent(h,1)==6,"6 in warcraft"); 
  float pm0=g.poiseMax(h); chk(pm0>h.maxhp*0.4f*1.2f,"poise perk");
  g.trainPerk(h,Trees.C_COMBO); g.trainPerk(h,Trees.C_COMBO); g.trainPerk(h,Trees.C_FORMATION); chk(g.trainPerk(h,Trees.C_WALL)&&g.trainPerk(h,Trees.C_CRY),"warcraft capstones");
  chk(g.stanceOk(4),"wall stance unlocked"); h.team.stance=4; s.guard=0; g.aiAlly(s,0.05f); chk(s.guard>0,"shield wall stance guards troops"); h.team.stance=0;
  Game.Unit bc=foe(Defs.ORC,3,4,0); bc.staggerImm=0; bc.stun=0; chk(g.useAbility(h,1)&&bc.stun>0,"battle cry staggers"); 
  // combo at two hits
  h.sneak=false; g.sneakIn=false; Game.Unit dm=foe(Defs.ORC,3,2,0); dm.maxhp=dm.hp=100000; dm.stun=1000; dm.staggerImm=1000; dm.target=h; h.combo=0; h.comboT=0; h.atkCd=0; g.basicAttack(h,dm); h.atkCd=0; g.basicAttack(h,dm); chk(g.lastFin,"combo artist: finisher on second hit");
  // parry window
  Game.Unit pa=foe(Defs.ORC,3,0,2); g.blockHeldIn=true; g.combatTick(h,0.01f); h.blockT=0.33f; float hp0=h.hp; h.face=0f; g.hurt(pa,h,100,0xffffff,false); chk(h.hp==hp0,"parry window extended");
  g.blockHeldIn=false; g.combatTick(h,0.01f);
  // damage perks
  Game.Unit d1=foe(Defs.ORC,3,30,0),d2=foe(Defs.ORC,3,31,0); for(Game.Unit q:new Game.Unit[]{d1,d2}){ q.maxhp=q.hp=100000; q.stun=1000; q.staggerImm=1000; } int m0=h.sk[Trees.C_MASTERY]; g.hurt(h,d1,1000,0xffffff,false); h.sk[Trees.C_MASTERY]=0; g.hurt(h,d2,1000,0xffffff,false); h.sk[Trees.C_MASTERY]=m0; chk((100000-d1.hp)>(100000-d2.hp)*1.08f,"weapon mastery "+(100000-d1.hp)+" vs "+(100000-d2.hp));
  // command
  for(int i=0;i<3;i++) g.trainPerk(h,Trees.L_DRILL); chk(g.skillPoints(h)>=0,"points ok");
  for(int i=0;i<3;i++) g.trainPerk(h,Trees.L_QUARTER); for(int i=0;i<2;i++) g.trainPerk(h,Trees.L_PRESENCE); g.trainPerk(h,Trees.L_WARBAND); g.trainPerk(h,Trees.L_WARBAND); g.trainPerk(h,Trees.L_VANGUARD); g.trainPerk(h,Trees.L_BANNER); chk(g.trainPerk(h,Trees.L_RALLY),"command capstone");
  { int lv0=h.level; h.level=30; int cap0=2+h.level/3; chk(g.squadCap(h)==cap0+4,"warband +4 squad cap "+g.squadCap(h)+" vs "+cap0); h.level=lv0; } chk(g.hireCost(h)<(int)((35+10*h.level)*g.renownDisc()/(1f-0.15f))*0.9f,"quartermaster hire discount");
  Game.Unit sd1=soldier(),sd2=soldier(); sd1.maxhp=sd1.hp=100000; sd2.maxhp=sd2.hp=100000; Game.Unit en=foe(Defs.ORC,3,40,0); en.maxhp=en.hp=100000; en.stun=1000; en.staggerImm=1000; float e0=en.hp; g.hurt(sd1,en,1000,0xffffff,false); float withDrill=e0-en.hp; int dr=h.sk[Trees.L_DRILL],fo=h.sk[Trees.C_FORMATION]; h.sk[Trees.L_DRILL]=0; h.sk[Trees.C_FORMATION]=0; en.hp=e0; g.hurt(sd1,en,1000,0xffffff,false); float noDrill=e0-en.hp; h.sk[Trees.L_DRILL]=dr; h.sk[Trees.C_FORMATION]=fo; chk(withDrill>noDrill*1.2f,"drill/formation boost soldiers "+withDrill+" vs "+noDrill);
  Game.Unit fo2=foe(Defs.ORC,3,40,1); fo2.maxhp=fo2.hp=100000; fo2.stun=1000; float t0=sd2.hp; g.hurt(fo2,sd2,1000,0xffffff,false); float withV=t0-sd2.hp; int vg=h.sk[Trees.L_VANGUARD]; h.sk[Trees.L_VANGUARD]=0; sd2.hp=t0; g.hurt(fo2,sd2,1000,0xffffff,false); float noV=t0-sd2.hp; h.sk[Trees.L_VANGUARD]=vg; chk(withV<noV*0.95f,"vanguard reduces troop damage");
  sd1.hp=sd1.maxhp*0.5f; h.hp=h.maxhp*0.5f; g.useAbility(h,2); chk(sd1.hp>=sd1.maxhp*0.74f,"rally heals troops"); 
  // wilds
  for(int i=0;i<3;i++) g.trainPerk(h,Trees.W_FORAGE); for(int i=0;i<2;i++) g.trainPerk(h,Trees.W_TRAIL); g.trainPerk(h,Trees.W_HERB); g.trainPerk(h,Trees.W_HERB); g.trainPerk(h,Trees.W_PATH); g.trainPerk(h,Trees.W_CAMP); g.trainPerk(h,Trees.W_PATH); g.trainPerk(h,Trees.W_CAMP); chk(g.trainPerk(h,Trees.W_PRED)&&g.trainPerk(h,Trees.W_CALL),"wilds capstones");
  g.potions=3; h.hp=h.maxhp*0.05f; g.usePotion(); chk(h.hp>=h.maxhp*0.88f,"herbalist potion "+h.hp/h.maxhp);
  int before=0; for(Game.Unit q:g.units) if(q.kind==3&&!q.dead) before++; chk(g.useAbility(h,3),"wolf call"); int after=0; for(Game.Unit q:g.units) if(q.kind==3&&!q.dead) after++; chk(after==before+3,"three wolves summoned "+before+"->"+after);
  Game.Unit beast=foe(Defs.WOLF,3,45,0); beast.maxhp=beast.hp=100000; beast.stun=1000; beast.staggerImm=1000; Game.Unit nb=foe(Defs.ORC,3,45,1); nb.maxhp=nb.hp=100000; nb.stun=1000; nb.staggerImm=1000; g.hurt(h,beast,1000,0xffffff,false); g.hurt(h,nb,1000,0xffffff,false); chk((100000-beast.hp)>(100000-nb.hp)*1.2f,"predator vs beasts");
  float sp0=g.leadHero(s)==h?1:0; chk(sp0==1f,"leadHero of troops");
  // silver tongue
  float rd=g.renownDisc(); h.sk[Trees.D_HAGGLE]=0; float rd0=g.renownDisc(); chk(rd0>rd||h.sk[Trees.D_HAGGLE]==0,"base disc"); h.sk[Trees.D_HAGGLE]=3; chk(g.renownDisc()<rd0*0.9f,"haggler");
  int gc0=g.giftCost(0); h.sk[Trees.D_TONGUE]=2; chk(g.giftCost(0)<gc0*0.9f,"smooth talker"); int rc0=g.rumorCost(); h.sk[Trees.D_INFORM]=2; chk(g.rumorCost()<rc0*0.7f,"informants");
  h.sk[Trees.D_BRIBE]=1; Game.Unit bz=foe(Defs.ORC,3,6,3); bz.target=h; int gb=g.gold; chk(g.useAbility(h,4)&&g.gold<gb&&bz.pacT>0&&bz.target==null,"bribe pacifies"); g.hurt(h,bz,10,0xffffff,false); chk(bz.pacT==0,"hitting a bribed foe ends peace");
  // mysticism
  Game.Unit my=foe(Defs.ORC,3,6,-3); my.stun=1000; my.maxhp=my.hp=100000; h.sk[Trees.M_PYRO]=0; g.applyStatus(h,my,Game.ST_BURN,100); float dps0=my.burnDps; my.burnT=0; h.sk[Trees.M_PYRO]=2; g.applyStatus(h,my,Game.ST_BURN,100); chk(my.burnDps>dps0*1.4f,"pyromancy");
  my.slowT=0; h.sk[Trees.M_FROST]=0; g.applyStatus(h,my,Game.ST_CHILL,10); float c0=my.slowT; my.slowT=0; h.sk[Trees.M_FROST]=2; g.applyStatus(h,my,Game.ST_CHILL,10); chk(my.slowT>c0+1f,"frostbinding duration");
  h.sk[Trees.M_WARD]=3; h.bleedT=0; g.applyStatus(my,h,Game.ST_BLEED,10); chk(h.bleedT<4f,"warding shortens bleed "+h.bleedT); g.cleanse(h);
  h.sk[Trees.M_LINK]=3; sd1.hp=1f; g.hurt(h,my,2000,0xffffff,false); chk(sd1.hp>1f||s.hp<s.maxhp,"spirit link heals wounded ally");
  h.sk[Trees.M_SURGE]=1; h.sk1=9f; h.sk2=9f; chk(g.useAbility(h,5),"surge"); g.combatTick(h,0.05f); chk(h.sk1==0f&&h.sk2==0f,"surge zeroes cooldowns");
  // respec + save/load
  Game l=Game.load(g.save()); Game.Unit lh=l.roster.get(0); boolean same=true; for(int i=0;i<Trees.NP;i++) same&=lh.sk[i]==h.sk[i]; chk(same,"skills saved/loaded");
  int sp=g.skillSpent(h); chk(sp>30,"spent "+sp); chk(g.respecSkills(h)&&g.skillSpent(h)==0&&!g.stanceOk(3),"respec clears and relocks stances");
  for(int i=0;i<300;i++) g.update(0.05f);
  System.out.println("FAILS="+f); } }
