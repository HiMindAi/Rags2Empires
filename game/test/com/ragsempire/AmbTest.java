package com.ragsempire;
import java.util.*;
public class AmbTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static double rms(float rv,float wv,float tv,float nv,float cv,float dv,int secs){ Random r=new Random(3); Sfx.AmbState st=new Sfx.AmbState(); double s=0; long n=0; int clip=0; for(int k=0;k<secs*10;k++){ short[] o=new short[22050/10]; Sfx.ambFill(o,r,st,rv,wv,tv,nv,cv,dv); for(short v:o){ s+=(double)v*v; n++; if(Math.abs(v)>=9000) clip++; } } chk(clip<n/50,"clipping"); return Math.sqrt(s/n); }
 public static void main(String[] x){
  chk(rms(0,0,0,0,0,0,3)==0,"silent when nothing"); double t=rms(0,0,1,0,0,0,12),n=rms(0,0,0,1,0,0,6),d=rms(0,0,0,0,0,1,12),c=rms(0,0,0,0,1,0,6),r=rms(1,0,0,0,0,0,3);
  chk(t>150&&n>30&&d>30&&c>30&&r>500,"all layers audible t="+t+" n="+n+" d="+d+" c="+c+" r="+r); chk(t<4000,"town not too loud "+t);
  Random rr=new Random(1); Sfx.AmbState st=new Sfx.AmbState(); short[] o=new short[2205]; for(int k=0;k<20000;k++) Sfx.ambFill(o,rr,st,0,0,1,1,1,1); boolean ok=true; for(short v:o) if(Math.abs(v)>9000) ok=false; chk(ok,"long run stable");
  System.out.println("AmbTest FAILS="+f); } }
