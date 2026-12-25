package com.ragsempire;
import java.util.*;
public class FeatsTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  chk(Feats.NAME.length==Feats.DESC.length&&Feats.NAME.length==Feats.NEED.length,"arrays");
  Game g=Game.newGame(8); Feats ft=g.feats; for(int i=0;i<5;i++) ft.tick(1f); chk(ft.count()<=2,"fresh game has few feats "+ft.count()); float m0=ft.incomeMul();
  g.kills=150; g.gold=200000; g.empire=true; g.crowned=true; g.alch.brewed=6; g.necro.raised=12; for(int i=0;i<5;i++) ft.tick(1f);
  chk(ft.done[0]&&ft.done[1]&&!ft.done[2],"kill feats"); chk(ft.done[24],"gold feat"); chk(ft.done[7]&&ft.done[8],"crown+empire"); chk(ft.done[17]&&!ft.done[18],"brew"); chk(ft.done[20]&&!ft.done[21],"undead");
  chk(Math.abs(ft.incomeMul()-(1f+0.01f*ft.count()))<1e-4&&ft.incomeMul()>m0,"income bonus"); int n=ft.count();
  Game l=Game.load(g.save()); chk(l!=null&&l.feats.count()==n&&l.feats.done[24],"save/load"); for(int i=0;i<Feats.NAME.length;i++) chk(ft.progress(i)>=0&&ft.progress(i)<=ft.need(i),"progress "+i);
  System.out.println("FeatsTest FAILS="+f); } }
