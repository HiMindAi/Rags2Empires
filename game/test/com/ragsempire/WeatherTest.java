package com.ragsempire;
import java.util.*;
public class WeatherTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(8); Weather w=g.weather; Game.Unit a=g.active; a.x=500; a.z=500; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.update(0.05f);
  // cycle visits every type
  boolean[] seen=new boolean[5]; for(int i=0;i<4000;i++){ w.left=0f; w.tick(0.05f); seen[w.type]=true; } for(int i=0;i<5;i++) chk(seen[i],"weather "+Weather.NAME[i]+" occurs");
  // clear: no effect
  w.set(Weather.CLEAR,999f); w.level=0f; chk(!w.wet()&&w.detectMul()==1f&&w.seaMul()==1f,"clear weather is neutral");
  // rain douses fire and boosts shock
  Game.Unit e=g.makeFoe(Defs.ORC,3,a.x+6,a.z); g.units.add(e); e.hp=e.maxhp=9999f; g.applyStatus(a,e,Game.ST_BURN,10f); float dryDps=e.burnDps; e.burnT=0; w.set(Weather.RAIN,999f); w.level=0.7f; chk(w.wet(),"rain is wet"); g.applyStatus(a,e,Game.ST_BURN,10f); chk(e.burnDps<dryDps*0.6f,"rain halves burning "+dryDps+"->"+e.burnDps);
  e.burnT=4f; float b0=e.burnT; w.tick(1f); chk(e.burnT<b0-0.9f,"burning units are doused faster "+b0+"->"+e.burnT);
  // shock stronger in rain
  e.shockT=0; w.level=0f; w.type=Weather.CLEAR; g.applyStatus(a,e,Game.ST_SHOCK,10f); float sd=e.shockT; e.shockT=0; w.set(Weather.RAIN,999f); w.level=0.7f; g.applyStatus(a,e,Game.ST_SHOCK,10f);
  // fog hides you
  w.set(Weather.FOG,999f); w.level=0.85f; chk(w.detectMul()<0.7f,"fog cuts detection "+w.detectMul()); Game.Unit far=g.makeFoe(Defs.ORC,3,a.x+32f,a.z); g.units.add(far); boolean found=false; for(float d=6f;d<60f&&!found;d+=1f){ far.x=a.x+d; far.z=a.z; w.set(Weather.CLEAR,999f); w.level=0f; boolean dry=g.nearestHostile(far,40f)==a; w.set(Weather.FOG,999f); w.level=0.85f; boolean fog=g.nearestHostile(far,40f)==a; if(dry&&!fog) found=true; }
  chk(found,"fog hides the hero at some range where he was seen in the clear");
  // storm strikes land and hurt anyone standing there
  g.units.remove(far); far.dead=true; w.set(Weather.STORM,999f); w.level=1f; w.strikeT=0f; e.hp=e.maxhp=1000f; e.x=a.x+3; e.z=a.z; a.hp=a.maxhp; int made=0; float hpA=a.hp,hpE=e.hp; for(int i=0;i<2400;i++){ w.left=999f; a.hp=Math.max(a.hp,a.maxhp*0.9f); g.update(0.05f); made=Math.max(made,w.strikes.size()); if(e.hp<hpE) break; }
  chk(made>0,"storm marks strikes"); chk(e.hp<hpE,"lightning landed on a unit "+hpE+"->"+e.hp);
  // snow over snowy ground
  { int tr=a.terr; w.set(Weather.RAIN,999f); w.level=0.7f; a.terr=World.B_GRASS; chk(w.rainVol()>0.3f&&w.windVol()<0.2f&&w.label().equals("Rain"),"rain sounds on grass"); a.terr=World.B_SNOW; chk(w.snow()&&!w.wet(),"rain falls as snow in the mountains"); chk(w.label().equals("Snow")&&w.rainVol()==0f&&w.windVol()>0.2f,"snow is windy, not drumming"); e.burnT=0; g.applyStatus(a,e,Game.ST_BURN,10f); float sb=e.burnDps; e.burnT=0; a.terr=World.B_GRASS; w.set(Weather.CLEAR,999f); w.level=0f; g.applyStatus(a,e,Game.ST_BURN,10f); chk(sb<e.burnDps&&sb>e.burnDps*0.7f,"snow dampens fire a little "+sb+" vs "+e.burnDps); a.terr=World.B_ICE; w.set(Weather.STORM,999f); w.level=1f; chk(w.label().equals("Blizzard")&&w.detectMul()<0.75f,"blizzard hides armies"); w.strikeT=0f; int ms=0; for(int i=0;i<1200;i++){ w.left=999f; a.hp=a.maxhp; w.tick(0.05f); ms=Math.max(ms,w.strikes.size()); } chk(ms==0,"no lightning in a blizzard"); a.terr=tr; }
  // underground is sheltered
  g.delveFloor=1; chk(!w.wet()&&w.detectMul()==1f&&w.visual()==0f,"delves are sheltered"); g.delveFloor=0;
  // sea
  w.set(Weather.STORM,999f); w.level=1f; chk(w.seaMul()<0.9f,"storm slows ships");
  // save/load
  w.set(Weather.FOG,77f); w.level=0.5f; Game l=Game.load(g.save()); chk(l!=null&&l.weather.type==Weather.FOG&&Math.abs(l.weather.level-0.5f)<0.01f,"weather persists");
  // level eases
  w.set(Weather.CLEAR,999f); w.level=1f; for(int i=0;i<3;i++) w.tick(0.5f); chk(w.level<1f&&w.level>0f,"weather fades gradually "+w.level);
  System.out.println("FAILS="+f); } }
