package com.ragsempire;
import java.util.*;
public class LairTest { public static void main(String[] a){
  int fails=0; Game g=Game.newGame(5); World w=g.world; Map<Integer,World.Poi> found=new TreeMap<>(); int lairs=0,pois=0;
  for(int rx=-60;rx<=60;rx++)for(int rz=-60;rz<=60;rz++){ World.Poi p=w.poiOfRegion(rx,rz); if(p==null||p.id==null) continue; pois++; if(World.isLair(p)){ lairs++; if(!found.containsKey(p.biome)) found.put(p.biome,p); } }
  System.out.println("pois="+pois+" lairs="+lairs+" biomes with lairs="+found.keySet());
  for(Map.Entry<Integer,World.Poi> e:found.entrySet()){ World.Poi p=e.getValue(); List<Game.Unit> gar=g.buildGarrison(p); Game.Unit boss=null; for(Game.Unit u:gar) if(u.boss) boss=u;
    System.out.println(World.typeName(p)+" L"+p.level+" ("+Terrain.name(p.biome)+") garrison="+gar.size()+" boss="+(boss==null?"NONE":boss.name+" hp="+(int)boss.maxhp)); if(boss==null||!boss.name.equals(World.LAIR_BOSS[p.biome])) fails++;
    // capture and check loot
    int inv0=g.inv.size(); long g0=g.gold; g.capture(p,true); Item sig=g.inv.get(g.inv.size()-1); boolean ok=g.inv.size()>inv0&&sig.res>0&&sig.name.contains(World.LAIR_BOSS[p.biome]); System.out.println("   signature: "+sig.name+" ["+sig.stat()+"] gold+"+(g.gold-g0)+" income="+g.incomeOf(p,g.owned.get(p.id))); if(!ok) fails++; }
  if(found.size()<6) fails++;
  System.out.println("FAILS="+fails); } }
