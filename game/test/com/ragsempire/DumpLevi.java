package com.ragsempire;
import java.lang.reflect.*;
public class DumpLevi { public static void main(String[] a) throws Exception { Renderer r=new Renderer(); Method b=Renderer.class.getDeclaredMethod("buildLeviathan",MB.class); b.setAccessible(true); MB m=new MB(); b.invoke(r,m); DumpMesh.dump(m,"/tmp/mesh_levi.txt"); } }
