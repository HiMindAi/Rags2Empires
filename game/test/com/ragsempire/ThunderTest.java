package com.ragsempire;
public class ThunderTest { public static void main(String[] x){ int f=0; Sfx.build(); short[] t=Sfx.bank[Sfx.THUNDER]; long e=0; int pk=0; for(short s:t){ e+=Math.abs(s); pk=Math.max(pk,Math.abs(s)); } if(t.length<20000){ f++; System.out.println("FAIL short"); } if(pk<3000||pk>30000){ f++; System.out.println("FAIL peak "+pk); } if(Sfx.bank.length!=Sfx.N||Sfx.bank[Sfx.N-1]==null){ f++; System.out.println("FAIL bank"); } for(int i=0;i<Sfx.N;i++) if(Sfx.bank[i]==null){ f++; System.out.println("FAIL missing "+i); }
  // the tail must be quieter than the crack
  long a=0,b=0; for(int i=0;i<2000;i++) a+=Math.abs(t[i+500]); for(int i=0;i<2000;i++) b+=Math.abs(t[t.length-2500+i]); if(b>=a){ f++; System.out.println("FAIL no decay"); }
  System.out.println("FAILS="+f); } }
