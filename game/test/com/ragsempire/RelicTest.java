package com.ragsempire;
import java.util.*;
public class RelicTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  HashSet<String> names=new HashSet<>(); Random r=new Random(3); for(int i=0;i<Relics.N;i++){ chk(names.add(Relics.name(i)),"unique name "+i); Item it=Relics.make(r,i,20); chk(it.legend==Relics.FIRST+i&&it.name.equals(Relics.name(i))&&it.slot==Relics.slot(i)&&it.rarity==5,"make "+i); chk(Relics.effect(it.legend).length()>5,"effect text "+i+": "+Relics.effect(it.legend)); chk(!it.stat().contains("Exception")&&it.stat().contains(Relics.effect(it.legend)),"stat shows effect"); Item rt=Item.fromJson(roundTrip(it)); chk(rt!=null&&rt.legend==it.legend&&rt.name.equals(it.name),"item json "+i); }
  chk(Relics.N==28,"28 relics");
  // equipping applies the atoms
  Game g=Game.newGame(41); Game.Unit h=g.active; float[] before=Arrays.copyOf(h.am,Aug.NA); Item sw=Relics.make(r,0,20); h.gear[0]=sw; Aug.apply(h); chk(h.am[Aug.A_DMG]>=before[Aug.A_DMG]+0.149f&&h.am[Aug.A_BOSS]>=before[Aug.A_BOSS]+0.249f,"Dawnbreaker atoms"); h.gear[0]=null; Aug.apply(h); chk(Math.abs(h.am[Aug.A_DMG]-before[Aug.A_DMG])<1e-5f,"unequip removes");
  // two relics stack with a legend item without crashing
  h.gear[0]=Relics.make(r,1,20); h.gear[1]=Relics.make(r,11,20); h.gear[4]=Relics.make(r,24,20); Aug.apply(h); chk(h.am[Aug.A_AMBUSH]>=0.5f&&h.am[Aug.A_THORNS]>=0.25f&&h.am[Aug.A_GOLD]>=0.3f,"three relics stack");
  // drops are unique and exhaust
  Game d=Game.newGame(42); int got=0; for(int i=0;i<60;i++){ Item it=d.rollRelic(40); if(it!=null) got++; } chk(got==Relics.N&&d.relics.size()==Relics.N,"all relics dropped once "+got); chk(d.rollRelic(40)==null,"exhausted");
  Game l=Game.load(d.save()); chk(l!=null&&l.relics.size()==Relics.N,"found set survives save"); chk(l.rollRelic(40)==null,"no duplicates after load");
  // level gating
  Game e=Game.newGame(43); int low=0; for(int i=0;i<40;i++){ Item it=e.rollRelic(4); if(it!=null){ low++; chk(Relics.minLevel(it.legend-Relics.FIRST)<=8,"gated by level "+it.name); } } chk(low>0&&low<Relics.N,"low level gets only some ("+low+")");
  // boss kills can drop one
  Game b=Game.newGame(44); int found=0; for(int i=0;i<120;i++){ Game.Unit boss=b.makeFoe(Defs.WARLORD,20,b.active.x+4,b.active.z); boss.boss=true; b.addUnit(boss); b.hurt(b.active,boss,1e9f,0xffffff,false); b.update(0.05f); } found=b.relics.size(); chk(found>=10&&found<=40,"bosses drop relics at ~22%: "+found);
  System.out.println("RelicTest FAILS="+f); }
 static org.json.JSONObject roundTrip(Item it){ try{ return it.toJson(); }catch(Exception e){ return null; } } }
