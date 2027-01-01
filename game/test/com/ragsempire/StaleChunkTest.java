package com.ragsempire;
public class StaleChunkTest { public static void main(String[] a){ int fails=0;
  Renderer r=new Renderer(); r.onSurfaceCreated(null,null); r.onSurfaceChanged(null,1280,640);
  r.titleMode=true; r.game=null; for(int i=0;i<60;i++) r.onDrawFrame(null);
  int before=r.chunkCount(); if(before<20){ System.out.println("FAIL title built only "+before); fails++; }
  Game g=UiFuzz.richGame(5); r.game=g; r.titleMode=false; r.onDrawFrame(null);
  int after=r.chunkCount(); if(after>3){ System.out.println("FAIL stale chunks kept: "+after); fails++; }
  for(int i=0;i<60;i++) r.onDrawFrame(null);
  if(r.chunkCount()<20){ System.out.println("FAIL game chunks not rebuilt"); fails++; }
  r.titleMode=true; r.game=null; r.onDrawFrame(null); if(r.chunkCount()>3){ System.out.println("FAIL back to title kept stale"); fails++; }
  System.out.println("StaleChunkTest FAILS="+fails); } }
