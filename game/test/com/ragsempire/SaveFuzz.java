package com.ragsempire;
import java.util.*;
/** save -> load -> save must be stable, and a loaded game must keep running, at many points of many playthroughs */
public class SaveFuzz { static int f=0,cmp=0,diffs=0;
  static String canon(String s){ try{ return canon(new org.json.JSONObject(s)); }catch(Exception e){ return s; } }
  static String canon(Object o) throws Exception { if(o instanceof org.json.JSONObject){ org.json.JSONObject j=(org.json.JSONObject)o; ArrayList<String> ks=new ArrayList<>(); Iterator<?> it=j.keys(); while(it.hasNext()) ks.add((String)it.next()); Collections.sort(ks); StringBuilder b=new StringBuilder("{"); for(String k:ks) if(!k.equals("dn")) b.append(k).append(':').append(canon(j.get(k))).append(','); return b.append('}').toString(); }
    if(o instanceof org.json.JSONArray){ org.json.JSONArray a=(org.json.JSONArray)o; ArrayList<String> es=new ArrayList<>(); for(int i=0;i<a.length();i++) es.add(canon(a.get(i))); Collections.sort(es); StringBuilder b=new StringBuilder("["); for(String e:es) b.append(e).append(','); return b.append(']').toString(); }
    if(o instanceof Double){ double d=(Double)o; return String.format("%.3f",d); } if(o instanceof String&&((String)o).length()>200){ String[] t=((String)o).split("[,;]"); Arrays.sort(t); return "S"+t.length+String.join("|",t); } return String.valueOf(o); }
  public static void main(String[] a){
    for(int s=1;s<=14;s++){ Game g=(s%2==0)?UiFuzz.richGame(s):Game.newGame(s*7717L); Random r=new Random(s);
      for(int stage=0;stage<4;stage++){
        try{ for(int i=0;i<(stage==0?10:600);i++){ g.inX=r.nextFloat()*2-1; g.inZ=r.nextFloat()*2-1; if(i%50==0) g.gold+=500; if(i%90==0){ g.roll(g.active); } g.update(0.05f); }
          String s1=g.save(); Game g2=Game.load(s1); String s2=g2.save(); cmp++;
          if(!canon(s1).equals(canon(s2))){ diffs++; String c1=canon(s1),c2=canon(s2); int k=0; while(k<c1.length()&&k<c2.length()&&c1.charAt(k)==c2.charAt(k)) k++; if(diffs<5) System.out.println("DIFF seed "+s+" stage "+stage+" at "+k+": ..."+c1.substring(Math.max(0,k-40),Math.min(c1.length(),k+60))+"  VS  "+c2.substring(Math.max(0,k-40),Math.min(c2.length(),k+60))); }
          for(int i=0;i<200;i++) g2.update(0.05f);
          if(Float.isNaN(g2.active.x)||g2.roster.isEmpty()){ f++; System.out.println("FAIL bad loaded state seed "+s); }
          g=g2;
        }catch(Throwable t){ f++; System.out.println("FAIL seed "+s+" stage "+stage+": "+t); StackTraceElement[] st=t.getStackTrace(); for(int i=0;i<Math.min(4,st.length);i++) System.out.println("   "+st[i]); break; } } }
    System.out.println("SaveFuzz roundtrips="+cmp+" unstable="+diffs+" FAILS="+f+(diffs>0?"":"")); }
}
