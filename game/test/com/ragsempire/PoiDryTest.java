package com.ragsempire;
/** every town/village/camp/fort/ruin must sit on dry land, and so must its surroundings (buildings, NPCs) */
public class PoiDryTest { static int f=0,n=0,wet=0;
 public static void main(String[] a){
  for(int s=1;s<=25;s++){ World w=new World(s*7919L+3); for(int rx=-8;rx<=8;rx++) for(int rz=-8;rz<=8;rz++){ World.Poi p=w.poiOfRegion(rx,rz); if(p==null||p.id==null||p.name==null) continue; n++;
      float th=w.terrainHeight(p.x,p.z); boolean bad=th<=0.2f||!w.walkable(p.x,p.z);
      int wetRing=0; for(int k=0;k<12;k++){ float ang=k*0.5236f; float px=p.x+(float)Math.cos(ang)*14,pz=p.z+(float)Math.sin(ang)*14; if(!w.walkable(px,pz)) wetRing++; }
      if(bad){ f++; if(f<8) System.out.println("FAIL poi "+p.id+" seed "+s+" th="+th); }
      if(wetRing>0) wet++; } }
  System.out.println("pois="+n+" underwater="+f+" with wet ring(r=14)="+wet+" FAILS="+f); }
}
