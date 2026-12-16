package com.ragsempire;
public class StepTest { public static void main(String[] a){ int f=0; Sfx.build(); for(int i=Sfx.STEP_SOFT;i<=Sfx.STEP_WET;i++){ short[] b=Sfx.bank[i]; int mx=0; for(short v:b) mx=Math.max(mx,Math.abs(v)); System.out.println("step "+i+" len="+b.length+" peak="+mx); if(b.length<100||mx<2000||mx>32000) f++; }
 Game g=Game.newGame(3); Sfx.tick(g,0.016f); for(int i=0;i<50;i++){ g.active.x+=0.5f; Sfx.tick(g,0.016f);} System.out.println("FAILS="+f); } }
