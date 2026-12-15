package com.ragsempire;
import java.util.*;
public class ResTest { public static void main(String[] a) throws Exception {
  Random r=new Random(3); int[] cnt=new int[4]; int n=0; for(int i=0;i<20000;i++){ Item it=Item.gen(r,10+r.nextInt(30),1+r.nextInt(4),-1); cnt[it.res]++; n++; if(it.res>0&&it.resv<=0) throw new RuntimeException("res without value"); Item j=Item.fromJson(it.toJson()); if(j.res!=it.res||Math.abs(j.resv-it.resv)>1e-4) throw new RuntimeException("json mismatch"); }
  System.out.println("items: none="+cnt[0]+" fire="+cnt[1]+" frost="+cnt[2]+" venom="+cnt[3]);
  Item s=null; Random q=new Random(9); do{ s=Item.gen(q,20,4,3); }while(s.res!=3); System.out.println("sample: "+s.name+" ["+s.stat()+"]");
  float[] drain=new float[2]; for(int with=0;with<2;with++){ Game g=Game.newGame(5); World w=g.world; float[] at=null; outer: for(int i=-120;i<120;i++)for(int j=-120;j<120;j++){ float x=i*30f,z=j*30f; if(w.biome(x,z)==World.B_VOLCANIC&&w.biome(x+8,z)==World.B_VOLCANIC&&w.walkable(x,z)&&!w.lava(x+8,z)&&w.nearestPoi(x,z,60)==null){ at=new float[]{x,z}; break outer; } }
    Game.Unit u=g.active; u.x=at[0]; u.z=at[1]; u.y=w.height(u.x,u.z); if(with==1){ Item f=new Item(); f.slot=4; f.res=1; f.resv=0.5f; f.power=1; f.name="Ring of Embers"; u.gear[4]=f; }
    u.maxhp=1000; u.hp=1000; g.units.removeIf(o->o.kind==2); for(int i=0;i<200;i++){ g.update(0.05f); g.units.removeIf(o->o.kind==2); }
    drain[with]=1000-u.hp; System.out.println((with==1?"with fire ring: ":"no gear: ")+"lost "+drain[with]+" HP in 10s (terr "+Terrain.name(u.terr)+")"); }
  if(!(drain[1]<drain[0]*0.65f)) throw new RuntimeException("resist ineffective");
  System.out.println("RES OK"); } }
