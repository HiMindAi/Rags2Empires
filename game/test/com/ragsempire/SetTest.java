package com.ragsempire;
import java.util.*;
public class SetTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  chk(Relics.SET_NAME.length==Relics.SET_PIECES.length&&Relics.SET_2.length==Relics.SET_NAME.length&&Relics.SET_3.length==Relics.SET_NAME.length,"tables line up");
  Set<Integer> used=new HashSet<>(); for(int s=0;s<Relics.SET_PIECES.length;s++){ int[] ps=Relics.SET_PIECES[s]; chk(ps.length==3,"3 pieces"); Set<Integer> slots=new HashSet<>(); for(int p:ps){ chk(p>=0&&p<Relics.N,"valid piece"); chk(used.add(p),"piece in one set only "+p); slots.add(Relics.slot(p)); chk(Relics.setOf(Relics.FIRST+p)==s,"setOf"); } chk(slots.size()==3,"distinct slots in "+Relics.SET_NAME[s]);
    chk(Relics.setLine(Relics.FIRST+ps[0],null).contains(Relics.SET_NAME[s]),"line"); }
  chk(Relics.setOf(0)<0&&Relics.setOf(3)<0&&Relics.setOf(Relics.FIRST+Relics.N)<0,"non-set items");
  Game g=Game.newGame(61); Game.Unit h=g.active; h.level=20; Random r=new Random(5);
  // Emberlord: relics 7 (weapon), 19 (body), 27 (ring)
  Aug.apply(h); float b0=h.am[Aug.A_BURN]; float ad0=h.am[Aug.A_AURADMG];
  h.gear[0]=Relics.make(r,7,20); Aug.apply(h); float b1=h.am[Aug.A_BURN];
  h.gear[2]=Relics.make(r,19,20); Aug.apply(h); float b2=h.am[Aug.A_BURN], ad2=h.am[Aug.A_AURADMG];
  chk(Relics.worn(h.gear,0)==2,"worn 2");
  float own2=0; { float[] t=new float[Aug.NA]; Relics.apply(t,Relics.FIRST+7); Relics.apply(t,Relics.FIRST+19); own2=t[Aug.A_BURN]; }
  chk(Math.abs(b2-own2-0.2f)<1e-4,"2pc adds +0.2 burn: "+b2+" vs "+own2);
  float own3AD; h.gear[4]=Relics.make(r,27,20); Aug.apply(h); float ad3=h.am[Aug.A_AURADMG]; { float[] t=new float[Aug.NA]; for(int i:new int[]{7,19,27}) Relics.apply(t,Relics.FIRST+i); own3AD=t[Aug.A_AURADMG]; }
  chk(Math.abs(ad3-own3AD-0.15f)<1e-4,"3pc aura dmg bonus");
  h.gear[4]=null; Aug.apply(h); chk(Math.abs(h.am[Aug.A_AURADMG]-ad2)<1e-4,"bonus lost when piece removed");
  chk(Relics.setStatus(h.gear,0).contains("2/3")&&Relics.setStatus(h.gear,0).contains("[on] 2pc"),"status text "+Relics.setStatus(h.gear,0));
  Game l=Game.load(g.save()); chk(l!=null,"saves");
  System.out.println("FAILS="+f); }
}
