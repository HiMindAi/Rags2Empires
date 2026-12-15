package com.ragsempire;
public class SigTest { public static void main(String[] a) throws Exception { int f=0;
 Game g=Game.newGame(1234L); Game.Unit h=g.active; h.level=8; float before=0;
 for(int i=0;i<5;i++) if(!g.spendTalent(h,7)) f++;
 if(g.spendTalent(h,7)) f++;
 Aug.apply(h); int at=Aug.SIG_ATOM[h.cls%Aug.SIG_ATOM.length]; if(h.am[at]<=0f&&at!=Aug.A_TAKEN) {System.out.println("no effect "+at); f++;}
 System.out.println("cls="+h.cls+" "+Aug.SIG_NAME[h.cls]+" "+Aug.sigDesc(h.cls)+" am="+h.am[at]);
 String s=g.save(); Game g2=Game.load(s); Game.Unit h2=g2.active; if(h2.tal[7]!=5) {System.out.println("save lost "+h2.tal[7]); f++;}
 g.gold=100000; g.respecTalents(h); if(h.tal[7]!=0||h.am[at]!=0f) { System.out.println("respec leftover"); f++; }
 for(int c=0;c<Defs.CLASS.length;c++) if(c>=Aug.SIG_NAME.length) f++;
 System.out.println("FAILS="+f); } }
