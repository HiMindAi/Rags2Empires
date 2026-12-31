package com.ragsempire;
/** a hero must never be drawn below the ground it stands on (the "clipping under the land" bug): sprint and roll over slopes and shores */
public class ClipTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; if(f<8) System.out.println("FAIL "+m);} }
 public static void main(String[] x){ double worst=0; int samples=0,bad=0;
  for(int s=1;s<=12;s++){ Game g=Game.newGame(s*977L); Game.Unit a=g.active; for(Game.Unit u:new java.util.ArrayList<>(g.units)) if(u.kind==2) u.dead=true; java.util.Random r=new java.util.Random(s);
   for(int leg=0;leg<14;leg++){ float ang=r.nextFloat()*6.28f; g.inX=(float)Math.cos(ang); g.inZ=(float)Math.sin(ang);
     for(int i=0;i<160;i++){ if(i%40==0&&leg%3==0) g.roll(a); g.update(0.033f); float th=g.world.terrainHeight(a.x,a.z); float gap=(a.swim?-0.5f:th)-a.y; // positive = body below its ground
       samples++; if(gap>worst) worst=gap; if(gap>0.1f&&!a.swim){ bad++; } if(!a.swim&&a.y-th>0.4f&&a.exitT<=0f){ bad++; } } }
  }
  chk(bad==0,"hero sank below the terrain in "+bad+"/"+samples+" frames (worst "+worst+")"); System.out.println("ClipTest worst sink="+worst+" frames="+samples+" FAILS="+f); }
}
