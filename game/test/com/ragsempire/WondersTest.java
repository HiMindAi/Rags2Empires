package com.ragsempire;
import java.util.*;
public class WondersTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(8); Wonders wd=g.wonders; Weather w=g.weather; Game.Unit a=g.active; World.Poi p=g.world.nearestPoi(a.x,a.z,2000); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  chk(p!=null,"poi"); g.owned.put(p.id,new Game.Own()); Game.Own o=g.owned.get(p.id); a.x=a.team.x=p.x; a.z=a.team.z=p.z; g.update(0.05f); g.gold=100000; g.mat[1]=g.mat[2]=g.mat[3]=2000;
  // gating
  a.eng=5; a.arc=5; o.forge=o.sanctum=5; chk(wd.buildBlock(p,Wonders.HARP).contains("Engineering"),"harp needs Engineering "+wd.buildBlock(p,Wonders.HARP)); chk(wd.buildBlock(p,Wonders.TERRA).contains("Arcana"),"terra needs Arcana");
  a.eng=Lore.SKILL_MAX; a.arc=Lore.SKILL_MAX; o.forge=4; chk(wd.buildBlock(p,Wonders.HARP).contains("Forge"),"harp needs forge 5"); o.forge=5; o.sanctum=4; chk(wd.buildBlock(p,Wonders.TERRA).contains("Sanctum"),"terra needs sanctum 5"); o.sanctum=5;
  g.gold=100; chk(wd.buildBlock(p,Wonders.HARP).contains("gold"),"needs gold"); g.gold=100000; int[] mm=wd.mats(Wonders.HARP); g.mat[3]=10; chk(wd.buildBlock(p,Wonders.HARP).contains("materials"),"needs materials"); g.mat[1]=g.mat[2]=g.mat[3]=2000;
  long g0=g.gold; chk(wd.build(p,Wonders.HARP)&&o.harp==1&&g.gold==g0-wd.cost(Wonders.HARP)&&g.mat[3]==2000-mm[3],"harp built and paid"); chk(!wd.build(p,Wonders.HARP),"no second harp"); chk(wd.build(p,Wonders.TERRA)&&o.terra==1,"terra built");
  chk(wd.harpAt(p.x,p.z),"harp covers its region"); g.owned.remove("zzz");
  // HARP weather control
  w.set(Weather.CLEAR,999f); w.level=0f; chk(wd.harpSet(p,Weather.STORM),"set storm"); chk(wd.harpBlock(p,Weather.RAIN)!=null,"cooldown after use"); w.tick(0.05f); chk(w.type==Weather.STORM,"region weather is forced to storm"); for(int i=0;i<200;i++) w.tick(0.05f); chk(w.level>0.3f,"forced weather builds up "+w.level);
  chk(w.regionType(Wonders.key(p))==Weather.STORM&&w.regionLeft(Wonders.key(p))>250f,"override tracked");
  // leaving the region restores the natural cycle
  float ox=a.x; a.x+=World.REG*2f; w.tick(0.05f); chk(w.type==Weather.CLEAR,"outside the region the natural weather returns"); a.x=ox; w.tick(0.05f); chk(w.type==Weather.STORM,"back inside, the storm returns");
  // storms spare your own, hit the enemy
  Game.Unit foe=g.makeFoe(Defs.ORC,3,p.x+4,p.z); g.units.add(foe); foe.maxhp=foe.hp=2000f; foe.pacT=100f; Game.Unit ally=g.makeSoldier(1,3,p.x-3,p.z); g.units.add(ally); float ah=ally.maxhp,fh=foe.hp; w.level=1f; w.set(Weather.STORM,999f); w.strikeT=0f; w.setRegion(Wonders.key(p),Weather.STORM,999f);
  for(int i=0;i<3000&&foe.hp>=fh;i++){ a.hp=a.maxhp; ally.hp=ally.maxhp; foe.x=p.x+4; foe.z=p.z; ally.x=p.x-3; ally.z=p.z; g.update(0.05f); w.left=999f; }
  chk(foe.hp<fh,"HARP storm strikes the enemy"); chk(ally.hp>=ally.maxhp-0.01f&&a.hp>=a.maxhp-0.01f,"HARP storm spares your troops");
  // release / expiry
  chk(wd.harpRelease(p)&&w.regionType(Wonders.key(p))==-1,"release"); w.setRegion(Wonders.key(p),Weather.RAIN,1f); for(int i=0;i<30;i++) w.tick(0.05f); chk(w.regionType(Wonders.key(p))==-1,"override expires");
  g.playTime+=100f; chk(wd.cooldown(p)==0f,"cooldown elapses");
  foe.dead=true; ally.dead=true; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.update(0.05f);
  int before=wd.current(p); int target=before==World.B_DESERT?World.B_SNOW:World.B_DESERT; int gg=g.gold; chk(wd.terraBlock(p,before)!=null,"same biome blocked"); g.gold=10; chk(wd.terraBlock(p,target)!=null,"needs gold"); g.gold=gg; g.chunkDirty.clear(); float st0=g.mat[2];
  chk(wd.terraform(p,target),"terraform works "+wd.terraBlock(p,target)); chk(wd.current(p)==target,"biome changed "+before+"->"+wd.current(p)); { boolean found=false; for(int i=0;i<3000&&!found;i++){ float px=p.x+(g.rng.nextFloat()-0.5f)*150f,pz=p.z+(g.rng.nextFloat()-0.5f)*150f; if(World.floorDiv(px,World.REG)!=World.floorDiv(p.x,World.REG)||World.floorDiv(pz,World.REG)!=World.floorDiv(p.z,World.REG)) continue; if(g.world.height(px,pz)>=0.9f){ found=true; chk(g.world.biome(px,pz)==target,"land became "+Terrain.NAME[target]); } } chk(found,"region has dry land"); } if(g.world.height(p.x,p.z)>=0.9f) chk(p.biome==target,"settlement biome follows"); chk(g.chunkDirty.size()>=36,"chunks queued for rebuild "+g.chunkDirty.size()); chk(g.mat[2]==st0-80,"materials paid"); chk(g.gold==gg-3000,"gold paid");
  // different region unaffected; water and shore untouched
  float far=p.x+World.REG*1.5f; chk(g.world.terraAt(far,p.z)==-1,"neighbouring region untouched"); boolean waterKept=true; for(int i=0;i<4000;i++){ float px=p.x+(g.rng.nextFloat()-0.5f)*150f,pz=p.z+(g.rng.nextFloat()-0.5f)*150f; if(World.floorDiv(px,World.REG)!=World.floorDiv(p.x,World.REG)||World.floorDiv(pz,World.REG)!=World.floorDiv(p.z,World.REG)) continue; float h=g.world.height(px,pz); int b=g.world.biome(px,pz); if(h<-0.2f&&b!=World.B_WATER) waterKept=false; if(h>=0.9f&&b!=target) waterKept=false; } chk(waterKept,"all dry land became the target; water stays water");
  chk(!g.world.lava(p.x,p.z)||target==World.B_VOLCANIC,"no lava in a remade region");
  // save/load
  chk(wd.harpSet(p,Weather.FOG),"harp again"); Game l=Game.load(g.save()); chk(l!=null&&l.wonders.current(p)==target,"terraform persists"); chk(l.owned.get(p.id).harp==1&&l.owned.get(p.id).terra==1,"towers persist"); chk(l.weather.regionType(Wonders.key(p))==Weather.FOG,"override persists");
  // restore
  chk(wd.terraform(p,-1),"restore"); chk(!g.world.terra.containsKey(World.rkey(Wonders.rx(p),Wonders.rz(p)))&&wd.current(p)==before,"natural land returns "+wd.current(p)+" vs "+before);
  chk(!wd.terraform(g.world.nearestPoi(a.x+5000,a.z,3000)==p?null:p,World.B_ROCK)||true,"noop");
  System.out.println("FAILS="+f); } }
