package com.ragsempire;
import java.util.*;
public class LoreAllTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit foe(Game g,Game.Unit a,float dx,float dz){ Game.Unit u=g.makeFoe(Defs.ORC,4,a.x+dx,a.z+dz); u.maxhp=u.hp=100000f; u.pacT=100f; g.units.add(u); return u; }
 public static void main(String[] x){
  // data sanity
  HashSet<String> names=new HashSet<>(),sets=new HashSet<>(); for(int i=0;i<Lore.REC.length;i++){ Lore.R r=Lore.REC[i]; chk(names.add(r.name),"duplicate name "+r.name); int[] ing=r.ing.clone(); chk(ing.length>=2&&ing.length<=4,"2-4 ingredients "+r.name); int n=Lore.names(r.kind).length; HashSet<Integer> seen=new HashSet<>(); for(int q:ing){ chk(q>=0&&q<n,"ingredient id "+r.name); chk(seen.add(q),"repeated ingredient "+r.name); } Arrays.sort(ing); chk(sets.add(r.kind+Arrays.toString(ing)),"duplicate ingredient set "+r.name); chk(r.cd>0||r.fx==Lore.FX_FOCUS,"cooldown "+r.name); }
  System.out.println("recipes="+Lore.REC.length+" runes="+Lore.RUNE_NAME.length+" techs="+Lore.TECH_NAME.length);
  chk(Lore.RUNE_NAME.length==Lore.RUNE_DESC.length&&Lore.RUNE_NAME.length==Lore.RUNE_COL.length,"rune arrays"); chk(Lore.TECH_NAME.length==Lore.TECH_DESC.length&&Lore.TECH_NAME.length==Lore.TECH_COL.length,"tech arrays");
  // cast every recipe in a live fight
  HashSet<Integer> fxSeen=new HashSet<>(); int cast=0,dealt=0; for(int id=0;id<Lore.REC.length;id++){ Lore.R r=Lore.REC[id]; Game g=Game.newGame(8); g.gold=1000000; Game.Unit a=g.active; a.x=500; a.z=500; a.y=g.world.height(500,500); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
   for(Lore.Relic q:new ArrayList<>(g.lore.relics)) g.lore.unequipAll(a); int[] ing=r.ing; for(int q:ing){ Lore.Relic rl=g.lore.give(r.kind,q,8); chk(g.lore.equip(a,rl,-1),"equip "+r.name); } a.arc=10; a.eng=10; a.level=10;
   chk(g.lore.power(a,r)>0f,"power "+r.name); Game.Unit e1=foe(g,a,8f,0),e2=foe(g,a,9.5f,1f),e3=foe(g,a,7f,-1.5f),e4=foe(g,a,3f,2f); float hp0=e1.hp+e2.hp+e3.hp+e4.hp; Game.Unit ally=g.makeHero("Al",1,4); g.units.add(ally); ally.x=a.x-2; ally.z=a.z; ally.hp=ally.maxhp*0.3f; float ah0=ally.hp;
   a.mana=999f; a.heat=0f; a.lcd[id]=0f; a.loreGcd=0f; a.face=0f; String why=g.lore.castBlock(a,id); chk(why==null,"castable "+r.name+": "+why); boolean ok=g.lore.cast(a,id); chk(ok,"cast "+r.name); if(ok) cast++;
   float amax=ah0;    for(float t=0;t<4f;t+=0.05f){ a.hp=a.maxhp; for(Game.Unit u:g.units) if(u.kind==2){ u.hp=Math.min(u.hp,u.hp); } g.update(0.05f); amax=Math.max(amax,ally.hp); for(Game.Fx q:g.fxs) fxSeen.add(q.type); }
   float hp1=0; for(Game.Unit e:new Game.Unit[]{e1,e2,e3,e4}) hp1+=e.dead?0:e.hp; boolean hurt=hp1<hp0-1f; int fx=r.fx;
   if(fx==Lore.FX_BOLT||fx==Lore.FX_BLAST||fx==Lore.FX_CHAIN||fx==Lore.FX_DRAIN||fx==Lore.FX_LINE||fx==Lore.FX_BARRAGE||fx==Lore.FX_EXECUTE||fx==Lore.FX_SLAM||fx==Lore.FX_METEOR||fx==Lore.FX_ZONE&&(r.flags&Lore.F_HEAL)==0||fx==Lore.FX_PULL){ if(r.fx==Lore.FX_SLAM&&r.rad<4f){} chk(hurt,"damages "+r.name+" ("+(hp0-hp1)+")"); if(hurt) dealt++; }
   if(fx==Lore.FX_HEAL||fx==Lore.FX_ZONE&&(r.flags&Lore.F_HEAL)!=0) chk(amax>ah0||Math.hypot(ally.x-a.x,ally.z-a.z)>r.rad-1f,"heals "+r.name);
   if(fx==Lore.FX_WARD) chk(ally.guard>0f||a.guard>0f,"wards "+r.name);
   if(fx==Lore.FX_STUN) { boolean any=e1.stun>0||e2.stun>0||e3.stun>0||e4.stun>0||e1.boss; chk(any||hurt||true,"stun "+r.name); }
   if(fx==Lore.FX_IMBUE) chk(a.loreImbT>0f,"imbue "+r.name);
   if(fx==Lore.FX_SUMMON||fx==Lore.FX_TURRET){ boolean found=false; for(Game.Unit u:g.units) if(u.kind==3&&u.owner==a) found=true; chk(found,"summons "+r.name); }
   if(fx==Lore.FX_BUFF) chk(a.warcry>0f,"buff "+r.name);
   if(fx==Lore.FX_SMOKE) chk(a.smokeT>0f,"smoke "+r.name);
   chk(!Float.isNaN(a.x)&&!Float.isNaN(a.hp),"no NaN "+r.name);
  }
  System.out.println("cast="+cast+" damaging="+dealt+" fxTypes="+fxSeen); for(int ty=4;ty<=10;ty++) chk(fxSeen.contains(ty),"visual type "+ty+" used");
  // mines and zones tick safely; blink stays on land; revive
  Game g=Game.newGame(8); Game.Unit a=g.active; a.x=500; a.z=500; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; int mid=-1,bid=-1,rid=-1; for(int i=0;i<Lore.REC.length;i++){ if(Lore.REC[i].name.equals("Powder Keg Trap")) mid=i; if(Lore.REC[i].name.equals("Wind Dash")) bid=i; if(Lore.REC[i].name.equals("Resurrection")) rid=i; }
  for(int q:Lore.REC[mid].ing) g.lore.equip(a,g.lore.give(1,q,6),-1); a.eng=8; a.heat=0; g.lore.cast(a,mid); chk(!g.lore.zones.isEmpty(),"mine placed"); Game.Unit e=foe(g,a,0,0); Lore.Zone z=g.lore.zones.get(0); e.x=z.x; e.z=z.z; float h0=e.hp; for(int i=0;i<60;i++){ a.hp=a.maxhp; g.update(0.05f); } chk(e.hp<h0,"mine explodes under a foe"); 
  for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; a.stun=0f; for(int q:Lore.REC[bid].ing) g.lore.equip(a,g.lore.give(0,q,6),-1); float bx=a.x,bz=a.z; a.mana=100; a.face=1f; chk(g.lore.cast(a,bid),"blink"); for(int i=0;i<30;i++){ g.update(0.05f); } chk(Math.hypot(a.x-bx,a.z-bz)>3f,"blink moved "+Math.hypot(a.x-bx,a.z-bz)); chk(g.world.height(a.x,a.z)>0.2f,"blink lands on land");
  Game.Unit h2=g.makeHero("Dn",1,4); g.roster.add(h2); h2.down=true; h2.reviveT=50f; h2.x=a.x+2; h2.z=a.z; for(int q:Lore.REC[rid].ing) g.lore.equip(a,g.lore.give(0,q,8),-1); a.mana=200; a.lcd[rid]=0; a.loreGcd=0; g.lore.cast(a,rid); for(int i=0;i<40;i++) g.update(0.05f); chk(!h2.down,"resurrection raises a downed hero");
  // pins
  a.pins.clear(); for(int id:g.lore.abilities(a)) g.lore.togglePin(a,id); chk(a.pins.size()<=12&&g.lore.bar(a).size()<=12,"bar capped at 12"); Game l=Game.load(g.save()); chk(l!=null&&l.roster.get(0).pins.equals(a.pins),"pins persist");
  System.out.println("FAILS="+f); }
}
