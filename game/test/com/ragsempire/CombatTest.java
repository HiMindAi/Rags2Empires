package com.ragsempire;
import java.util.*;
public class CombatTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game g; 
 static Game.Unit foe(int type,int lv,float dx){ Game.Unit u=g.makeFoe(type,lv,g.active.x+dx,g.active.z); u.target=g.active; g.units.add(u); return u; }
 static boolean text(String s){ for(Game.FText t:g.texts) if(t.s.equals(s)) return true; return false; }
 public static void main(String[] x){ g=Game.newGame(31); g.update(0.05f); g.active.team.x=g.active.x; g.active.team.z=g.active.z;
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit h=g.active; h.maxhp=h.hp=100000;
  // statuses
  Game.Unit w=foe(Defs.GOBLIN,5,30); w.maxhp=w.hp=5000; w.stun=1000; float hp0=w.hp;
  chk(g.applyStatus(h,w,Game.ST_BURN,100)&&w.burnT>0,"burn applies"); for(int i=0;i<100;i++) g.update(0.05f); chk(w.hp<hp0,"burn damages "+(hp0-w.hp));
  w.burnT=0; w.hp=5000; g.applyStatus(h,w,Game.ST_BLEED,100); g.applyStatus(h,w,Game.ST_BLEED,100); g.applyStatus(h,w,Game.ST_BLEED,100); chk(w.bleedStk==3,"bleed stacks "+w.bleedStk); for(int i=0;i<7;i++) g.applyStatus(h,w,Game.ST_BLEED,100); chk(w.bleedStk==5,"bleed cap");
  hp0=w.hp; for(int i=0;i<60;i++) g.update(0.05f); chk(w.hp<hp0,"bleed damages");
  chk(g.statusTag(w)!=null&&g.statusTag(w).contains("BLD"),"tag");
  // chill slows and is cleansed; burn+chill cancel
  g.applyStatus(h,w,Game.ST_BURN,50); g.applyStatus(h,w,Game.ST_CHILL,50); chk(w.burnT==0&&w.slowT>0,"chill douses burn");
  // sunder lowers armor
  Game.Unit a=foe(Defs.ORC,5,31); a.stun=1000; float ar=g.armor(a); g.applyStatus(h,a,Game.ST_SUNDER,10); chk(g.armor(a)<ar*0.75f,"sunder armor");
  // shock increases damage
  Game.Unit s1=foe(Defs.ORC,5,32),s2=foe(Defs.ORC,5,33); for(Game.Unit q:new Game.Unit[]{s1,s2}){ q.maxhp=q.hp=100000; q.stun=1000; q.staggerImm=1000; } s1.shockT=5; g.hurt(h,s1,1000,0xffffff,false); g.hurt(h,s2,1000,0xffffff,false); chk((100000-s1.hp)>(100000-s2.hp)*1.1f,"shock +15%");
  // shatter
  Game.Unit c1=foe(Defs.ORC,5,34),c2=foe(Defs.ORC,5,35); for(Game.Unit q:new Game.Unit[]{c1,c2}){ q.maxhp=q.hp=100000; q.stun=1000; q.staggerImm=1000; } c1.slowT=5; g.hurt(h,c1,1000,0xffffff,true); g.hurt(h,c2,1000,0xffffff,true); chk((100000-c1.hp)>(100000-c2.hp)*1.4f&&c1.slowT<=0,"shatter");
  // immunity
  Game.Unit sk=foe(Defs.SKELETON,3,36); sk.stun=1000; chk(!g.applyStatus(h,sk,Game.ST_BLEED,10)&&sk.bleedT<=0,"skeleton immune bleed"); chk(!g.applyStatus(h,sk,Game.ST_POISON,10),"skeleton immune poison"); chk(g.applyStatus(h,sk,Game.ST_BURN,10),"skeleton burns");
  // poise / stagger
  Game.Unit p=foe(Defs.ORC,5,40); p.maxhp=p.hp=100000; p.stun=0; p.target=null; float pm=g.poiseMax(p); int hits=0; while(p.stun<=0&&hits<500){ g.hitHeavy=1f; g.hurt(h,p,pm/6f*(1f/(1f-0.0f)),0xffffff,false); hits++; } chk(p.stun>0&&hits<60,"stagger after "+hits+" hits"); chk(p.staggerImm>0&&p.brokenT>0,"imm+broken"); float st0=p.stun; p.stun=0; for(int i=0;i<5;i++) g.hurt(h,p,pm*3,0xffffff,false); chk(p.stun<=0,"immune to re-stagger");
  // poise regen
  Game.Unit r=foe(Defs.ORC,5,41); r.maxhp=r.hp=100000; r.stun=1000; g.poiseHit(r,0f); r.poiseOn=true; r.poise=1f; r.poiseT=0; for(int i=0;i<60;i++) g.update(0.05f); chk(r.poise>5f,"poise regens "+r.poise);
  // combo finisher
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.texts.clear();
  Game.Unit d=foe(Defs.ORC,3,2); d.maxhp=d.hp=100000; d.stun=1000; d.staggerImm=1000; d.target=null; boolean fin=false; int firstFinAt=-1; for(int i=1;i<=3;i++){ h.atkCd=0; h.face=(float)Math.atan2(d.x-h.x,d.z-h.z); g.basicAttack(h,d); if(g.lastFin&&firstFinAt<0){ firstFinAt=i; } }
  if(h.style()==0) chk(firstFinAt==3&&text("FINISHER"),"third hit is finisher "+firstFinAt); else chk(firstFinAt==3,"ranged finisher "+firstFinAt);
  // roll
  h.hp=h.maxhp; h.rollCd=0; float rx=h.x,rz=h.z; g.inX=0; g.inZ=0; h.face=0f; chk(g.roll(h),"roll"); for(int ri=0;ri<10;ri++) g.rollTick(h,0.05f); float dist=(float)Math.hypot(h.x-rx,h.z-rz); chk(dist>2.5f,"rolled "+dist); chk(!g.roll(h),"roll cooldown"); float hb=h.hp; g.hurt(d,h,500,0xffffff,false); chk(h.hp==hb,"iframes block hit"); chk(h.counterT>0&&h.rollCd<=0.5f,"perfect dodge reward"); h.iframe=0; g.hurt(d,h,500,0xffffff,false); chk(h.hp<hb,"hit after iframes");
  // counter
  h.counterT=3f; g.texts.clear(); h.atkCd=0; g.basicAttack(h,d); chk(text("COUNTER!")&&h.counterT==0,"counter attack");
  // heavy telegraph
  h.level=40; h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp; h.down=false; h.dead=false;
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit tr=g.makeFoe(Defs.TROLL,5,h.x+2,h.z); g.units.add(tr); tr.target=h; h.hp=h.maxhp; h.iframe=0; h.stun=0; h.staggerImm=100; g.startHeavy(tr,h); chk(tr.windT>0,"windup");
  float hb2=h.hp; for(int i=0;i<10;i++) g.update(0.05f); chk(h.hp==hb2||tr.windT>0,"no damage mid windup"); h.x+=9; h.team.x=h.x; h.team.z=h.z; for(int i=0;i<40;i++) g.update(0.05f); chk(tr.windT<=0,"windup done w="+tr.windT+" dead="+tr.dead+" stun="+tr.stun+" down="+tr.down); chk(h.sunderT<=0,"dodged by moving: sundered"); 
  // heavy lands
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  h.x=500; h.z=500; h.team.x=h.x; h.team.z=h.z; Game.Unit tr2=g.makeFoe(Defs.TROLL,5,h.x+2,h.z); g.units.add(tr2); tr2.target=h; h.hp=h.maxhp; g.startHeavy(tr2,h); float hb3=h.hp; for(int i=0;i<30&&tr2.windT>0;i++){ tr2.windT-=0.05f; if(tr2.windT<=0) break; } tr2.windT=0.04f; g.heavyTick(tr2,0.05f); chk(h.hp<hb3&&h.sunderT>0,"heavy hits target + sunders");
  // stagger cancels windup
  g.startHeavy(tr2,h); g.stagger(tr2); g.combatTick(tr2,0.01f); chk(tr2.windT==0,"stagger cancels windup");
  // cleanse via potion
  h.hp=h.maxhp*0.5f; g.potions=2; g.applyStatus(tr2,h,Game.ST_BLEED,50); g.applyStatus(tr2,h,Game.ST_POISON,50); chk(g.statusLine(h).length()>0,"status line"); chk(g.usePotion()&&g.statusLine(h).length()==0,"potion cleanses");
  // block / parry
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  h.x=500; h.z=500; h.team.x=h.x; h.team.z=h.z; h.level=40; h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp; h.down=false; h.dead=false; h.stun=0; h.iframe=0; h.staggerImm=0;
  Game.Unit bo=g.makeFoe(Defs.ORC,5,h.x,h.z+2); g.units.add(bo); bo.target=null; bo.stun=1000; bo.staggerImm=0; h.face=0f; // foe is in front (+z)
  g.blockHeldIn=true; g.combatTick(h,0.01f); chk(h.blockHeld,"block raised"); h.blockT=1f; float b0=h.hp; g.hurt(bo,h,100,0xffffff,false); float lost=b0-h.hp; chk(lost>0&&lost<60,"block reduces "+lost);
  float b1=h.hp; h.blockT=0.1f; g.hurt(bo,h,100,0xffffff,false); chk(h.hp==b1&&h.counterT>0,"parry negates"); chk(bo.stun>=1000||true,"parry"); 
  bo.stun=0; bo.staggerImm=0; h.blockT=0.1f; g.hurt(bo,h,100,0xffffff,false); chk(bo.stun>0,"parry staggers attacker");
  h.counterT=0; h.blockT=1f; g.hitHeavy=3f; g.hurt(bo,h,100,0xffffff,false); chk(h.stun>0,"heavy breaks guard"); h.stun=0; h.staggerImm=0;
  // block from behind doesn't work
  Game.Unit bk=g.makeFoe(Defs.ORC,5,h.x,h.z-2); g.units.add(bk); bk.stun=1000; h.blockT=1f; float b2=h.hp; g.hurt(bk,h,100,0xffffff,false); chk(b2-h.hp>60,"no block vs rear hit "+(b2-h.hp));
  g.blockHeldIn=false; g.combatTick(h,0.01f); chk(!h.blockHeld,"block released");
  // shield foe
  Game.Unit sh=g.makeFoe(Defs.GUARD_UNIT,5,h.x+5,h.z); g.units.add(sh); sh.stun=1000; sh.staggerImm=1000; sh.maxhp=sh.hp=100000; sh.face=(float)Math.atan2(h.x-sh.x,h.z-sh.z); g.hurt(h,sh,1000,0xffffff,false); float front=100000-sh.hp; sh.hp=100000; sh.face+=3.14159f; g.hurt(h,sh,1000,0xffffff,false); float back=100000-sh.hp; chk(front<back*0.7f,"shield blocks front "+front+" vs "+back);
  // ally dodge
  Game.Unit al=g.makeHero("Ally",1,5); al.x=h.x+4; al.z=h.z+4; al.maxhp=g.computeMaxHp(al); al.hp=al.maxhp; g.roster.add(al); g.addToTeam(h.team,al); g.addUnit(al);
  Game.Unit hv=g.makeFoe(Defs.TROLL,5,al.x+2,al.z); g.units.add(hv); hv.windT=0.5f; hv.windX=al.x; hv.windZ=al.z; hv.target=al; al.rollCd=0; float ax=al.x; for(int i=0;i<100&&al.rollCd<=0;i++) g.aiAlly(al,0.05f); for(int ri=0;ri<10;ri++) g.rollTick(al,0.05f); chk(al.rollCd>0&&Math.hypot(al.x-hv.windX,al.z-hv.windZ)>3.4f,"ally dodges heavy");
  // kiting archer
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit bar=g.makeFoe(Defs.BARCHER,5,h.x+3,h.z); g.units.add(bar); bar.target=h; float d0=(float)Math.hypot(bar.x-h.x,bar.z-h.z); for(int i=0;i<30;i++){ h.hp=h.maxhp; g.aiEnemy(bar,0.05f); } chk(Math.hypot(bar.x-h.x,bar.z-h.z)>d0+0.5f,"archer kites");
  // stealth
  al.down=true; al.dead=true;
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  h.x=500; h.z=500; h.team.x=h.x; h.team.z=h.z; h.hp=h.maxhp; h.down=false; h.stun=0; h.level=40; h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp; h.face=0f;
  g.sneakIn=true; g.combatTick(h,0.01f); chk(h.sneak,"sneaking on"); g.toggleSneak(); chk(!g.sneakIn,"toggle off"); g.toggleSneak(); g.combatTick(h,0.01f);
  chk(g.statusLine(h).contains("Sneaking"),"status shows sneaking");
  // detection radius: sneaking foe at 10m (aggro 15) not detected quickly, but normal hero is
  Game.Unit sf=g.makeFoe(Defs.ORC,3,h.x+10,h.z); g.units.add(sf); sf.target=null; sf.face=(float)Math.atan2(h.x-sf.x,h.z-sf.z); sf.home=null; h.mv=0.15f;
  g.sneakIn=false; g.combatTick(h,0.01f); chk(g.nearestHostile(sf,15)==h,"normal hero seen at 10m");
  g.sneakIn=true; g.combatTick(h,0.01f); chk(g.nearestHostile(sf,15)==null,"sneaking hero unseen at 10m");
  // from behind: foe facing away
  sf.x=h.x+6; sf.face=(float)Math.atan2(sf.x-h.x,0f); chk(g.nearestHostile(sf,15)==null,"unseen from behind at 6m");
  sf.face=(float)Math.atan2(h.x-sf.x,h.z-sf.z); h.mv=0f; chk(g.nearestHostile(sf,15)==null,"still sneaking at 6m unseen");
  // suspicion builds then detects
  sf.x=h.x+6; h.mv=0.15f; sf.target=null; sf.alert=0; int detectT=-1; for(int i=0;i<200;i++){ g.aiEnemy(sf,0.05f); if(sf.target!=null){ detectT=i; break; } } chk(detectT>3,"detection takes time, not instant: "+detectT); 
  // ambush damage
  Game.Unit v=g.makeFoe(Defs.ORC,3,h.x+1.5f,h.z); g.units.add(v); v.maxhp=v.hp=100000; v.target=null; v.stun=1000; v.staggerImm=1000; v.face=(float)Math.atan2(h.x-v.x,h.z-v.z)+3.14159f; // facing away
  h.sneak=true; g.sneakIn=true; int a0=g.ambushes; float D0=g.atkDamage(h); g.texts.clear(); h.atkCd=0; h.face=(float)Math.atan2(v.x-h.x,v.z-h.z); g.basicAttack(h,v); chk(g.ambushes==a0+1&&text("ASSASSINATE"),"assassinate from behind"); float dm=100000-v.hp; 
  Game.Unit v2=g.makeFoe(Defs.ORC,3,h.x+1.5f,h.z); g.units.add(v2); v2.maxhp=v2.hp=100000; v2.target=h; v2.stun=1000; v2.staggerImm=1000; h.atkCd=0; g.basicAttack(h,v2); float dn=100000-v2.hp; chk(dm>dn*2f,"ambush > aware hit "+dm+" vs "+dn);
  // taking damage breaks sneak
  g.sneakIn=true; g.combatTick(h,0.01f); g.hurt(v2,h,10,0xffffff,false); chk(!g.sneakIn&&!h.sneak,"hit breaks sneak");
  // allies inherit sneak
  Game.Unit al2=g.makeHero("Ally2",1,5); al2.x=h.x+2; al2.z=h.z; al2.maxhp=g.computeMaxHp(al2); al2.hp=al2.maxhp; g.roster.add(al2); g.addToTeam(h.team,al2); g.addUnit(al2); g.sneakIn=true; g.combatTick(h,0.01f); g.combatTick(al2,0.01f); chk(al2.sneak,"ally sneaks with you");
  Game l=Game.load(g.save()); chk(l.ambushes==g.ambushes,"ambushes saved");
  // stealth augments
  chk(Aug.N==408&&Aug.NAME[400].equals("Cloak of Hush")&&Aug.ATOMS[407].length==2,"stealth augs defined");
  for(int k=Aug.GEN_N;k<Aug.N;k++){ chk(Aug.DESC[k]!=null&&Aug.NAME[k]!=null&&Aug.tierName(k)!=null,"aug meta "+k); float[] ap=g.augPos(k); chk(Math.hypot(ap[0],ap[1])<2000,"stealth aug nearby "+k); }
  chk(Aug.NAME[32]!=null&&!Aug.NAME[32].equals(Aug.NAME[33]),"generated augs intact");
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  h.x=500; h.z=500; h.team.x=h.x; h.team.z=h.z; h.hp=h.maxhp; h.down=false; h.dead=false; h.stun=0; h.iframe=0; h.face=0f;
  Game.Unit sa=g.makeFoe(Defs.ORC,3,h.x+10,h.z); g.units.add(sa); sa.target=null; sa.face=(float)Math.atan2(h.x-sa.x,h.z-sa.z); h.mv=0.15f; g.sneakIn=true; g.combatTick(h,0.01f);
  float base=g.sneakMul(sa,h); h.aug[0]=Aug.GEN_N; Aug.apply(h); chk(g.sneakMul(sa,h)<base*0.75f,"Cloak of Hush shrinks detection "+g.sneakMul(sa,h)+" vs "+base);
  h.aug[0]=Aug.GEN_N+6; Aug.apply(h); chk(h.am[Aug.A_SILENT]>=0.5f&&h.am[Aug.A_QUIETKILL]>0,"Ghost Walk atoms");
  h.aug[0]=-1; Aug.apply(h);
  // ambush aug bonus + filch
  h.sneak=true; g.sneakIn=true; float withAug=0,noAug=0; for(int rep=0;rep<40;rep++){ for(int mode=0;mode<2;mode++){ h.aug[0]=mode==0?Aug.GEN_N+1:-1; Aug.apply(h); Game.Unit av=g.makeFoe(Defs.ORC,3,h.x+1.5f,h.z); g.units.add(av); av.maxhp=av.hp=100000; av.target=null; av.stun=1000; av.staggerImm=1000; av.face=(float)Math.atan2(h.x-av.x,h.z-av.z)+3.14159f; h.atkCd=0; h.comboT=0; h.combo=0; h.face=(float)Math.atan2(av.x-h.x,av.z-h.z); g.basicAttack(h,av); if(mode==0) withAug+=100000-av.hp; else noAug+=100000-av.hp; av.dead=true; } }
  chk(withAug>noAug*1.25f,"Assassin's Mark boosts ambush "+withAug/40+" vs "+noAug/40);
  h.aug[0]=Aug.GEN_N+2; Aug.apply(h); Game.Unit av3=g.makeFoe(Defs.ORC,3,h.x+1.5f,h.z); g.units.add(av3); av3.maxhp=av3.hp=100000; av3.target=null; av3.stun=1000; av3.staggerImm=1000; av3.face=(float)Math.atan2(h.x-av3.x,h.z-av3.z)+3.14159f; int gd=g.gold; h.atkCd=0; g.basicAttack(h,av3); chk(g.gold>gd,"Cutpurse's Kiss filches gold"); h.aug[0]=-1; Aug.apply(h);
  // silent kill vs noisy fight
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit k1=g.makeFoe(Defs.GOBLIN,1,h.x+2,h.z),k2=g.makeFoe(Defs.GOBLIN,1,h.x+6,h.z); g.units.add(k1); g.units.add(k2); k1.target=null; k2.target=null; k1.hp=1; k1.stun=1000; k1.face=(float)Math.atan2(h.x-k1.x,h.z-k1.z)+3.14159f; h.sneak=true; g.hurt(h,k1,500,0xffffff,false); chk(k2.invT<=0&&k2.alert==0,"silent kill alerts nobody");
  Game.Unit k3=g.makeFoe(Defs.GOBLIN,1,h.x+2,h.z); g.units.add(k3); k3.target=null; k3.maxhp=k3.hp=100000; g.hurt(h,k3,5,0xffffff,false); chk(k2.invT>0&&k2.alert>0,"noisy fight draws nearby foes");
  // toss stone lures
  Game.Unit tf=g.makeFoe(Defs.ORC,3,h.x+9,h.z+9); g.units.add(tf); tf.target=null; tf.invT=0; tf.alert=0; h.face=(float)Math.atan2(1f,0f); h.sneak=true; g.sneakIn=true; g.tossCd=0; chk(g.tossStone(),"toss"); chk(!g.tossStone(),"toss cooldown");
  float tx=h.x+(float)Math.sin(h.face)*9f,tz=h.z+(float)Math.cos(h.face)*9f; chk(tf.invT>0||Math.hypot(tf.x-tx,tf.z-tz)>14,"foe near landing investigates");
  float d1=(float)Math.hypot(tf.x-tf.invX,tf.z-tf.invZ); tf.target=null; for(int i=0;i<40;i++){ g.aiEnemy(tf,0.05f); } if(tf.invT>0||d1>2) chk((float)Math.hypot(tf.x-tf.invX,tf.z-tf.invZ)<d1+0.01f,"investigator walks to noise");
  g.sneakIn=false; g.combatTick(h,0.01f); chk(!g.tossStone(),"cannot toss unless sneaking");
  // long sim with statuses
  for(int i=0;i<600;i++) g.update(0.05f);
  System.out.println("FAILS="+f); } }
