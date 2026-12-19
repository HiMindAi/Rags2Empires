package com.ragsempire;
import java.io.*;
public class DumpArena { public static void main(String[] a) throws Exception { Renderer r=new Renderer(); MB m=new MB(); MB[] g3={new MB(),new MB(),new MB()}; r.buildArenaMesh(m,g3); dump(m,"/tmp/mesh_arena0.txt"); for(int k=0;k<3;k++) dump(g3[k],"/tmp/mesh_arena"+(k+1)+".txt"); }
 static void dump(MB m,String f) throws Exception { PrintWriter w=new PrintWriter(f); for(int i=0;i+5<m.n;i+=6) w.println(m.v[i]+" "+m.v[i+1]+" "+m.v[i+2]+" "+m.v[i+3]+" "+m.v[i+4]+" "+m.v[i+5]); w.close(); } }
