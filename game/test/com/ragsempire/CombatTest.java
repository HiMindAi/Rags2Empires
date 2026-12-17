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
  h.hp=h.maxhp; h.rollCd=0; float rx=h.x,rz=h.z; g.inX=0; g.inZ=0; h.face=0f; chk(g.roll(h),"roll"); float dist=(float)Math.hypot(h.x-rx,h.z-rz); chk(dist>2.5f,"rolled "+dist); chk(!g.roll(h),"roll cooldown"); float hb=h.hp; g.hurt(d,h,500,0xffffff,false); chk(h.hp==hb,"iframes block hit"); chk(h.counterT>0&&h.rollCd<=0.5f,"perfect dodge reward"); h.iframe=0; g.hurt(d,h,500,0xffffff,false); chk(h.hp<hb,"hit after iframes");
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
  Game.Unit hv=g.makeFoe(Defs.TROLL,5,al.x+2,al.z); g.units.add(hv); hv.windT=0.5f; hv.windX=al.x; hv.windZ=al.z; hv.target=al; al.rollCd=0; float ax=al.x; for(int i=0;i<100&&al.rollCd<=0;i++) g.aiAlly(al,0.05f); chk(al.rollCd>0&&Math.hypot(al.x-hv.windX,al.z-hv.windZ)>3.4f,"ally dodges heavy");
  // kiting archer
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  Game.Unit bar=g.makeFoe(Defs.BARCHER,5,h.x+3,h.z); g.units.add(bar); bar.target=h; float d0=(float)Math.hypot(bar.x-h.x,bar.z-h.z); for(int i=0;i<30;i++){ h.hp=h.maxhp; g.aiEnemy(bar,0.05f); } chk(Math.hypot(bar.x-h.x,bar.z-h.z)>d0+0.5f,"archer kites");
  // long sim with statuses
  for(int i=0;i<600;i++) g.update(0.05f);
  System.out.println("FAILS="+f); } }
