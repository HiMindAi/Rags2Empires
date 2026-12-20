package com.ragsempire;
import java.lang.reflect.*;
public class DumpElite { public static void main(String[] a) throws Exception { Renderer r=new Renderer(); Method b=Renderer.class.getDeclaredMethod("buildShip",MB.class,int.class,int.class,boolean.class); b.setAccessible(true); Method e=Renderer.class.getDeclaredMethod("buildElite",MB.class,int.class,int.class); e.setAccessible(true); MB m=new MB(); b.invoke(r,m,4,0,false); e.invoke(r,m,4,3); DumpMesh.dump(m,"/tmp/mesh_elite.txt"); } }
