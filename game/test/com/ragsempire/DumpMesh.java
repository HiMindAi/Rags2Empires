package com.ragsempire;
import java.io.*; import java.lang.reflect.*;
public class DumpMesh { public static void main(String[] a) throws Exception { Renderer r=new Renderer();
  Method bs=Renderer.class.getDeclaredMethod("buildShip",MB.class,int.class,int.class,boolean.class); bs.setAccessible(true); Method bc=Renderer.class.getDeclaredMethod("buildCamp",MB.class,int.class,int.class); bc.setAccessible(true);
  for(int t=0;t<Sea.NT;t++){ MB m=new MB(); bs.invoke(r,m,t,t==5?0:(t%2),false); dump(m,"/tmp/mesh_ship"+t+".txt"); }
  for(int t=0;t<5;t++){ MB m=new MB(); bc.invoke(r,m,t,2); dump(m,"/tmp/mesh_camp"+t+".txt"); } }
 public static void dump(MB m,String f) throws Exception { PrintWriter w=new PrintWriter(f); for(int i=0;i+5<m.n;i+=6) w.println(m.v[i]+" "+m.v[i+1]+" "+m.v[i+2]+" "+m.v[i+3]+" "+m.v[i+4]+" "+m.v[i+5]); w.close(); } }
