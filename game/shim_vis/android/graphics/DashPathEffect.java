package android.graphics; public class DashPathEffect extends PathEffect { public DashPathEffect(float[] i,float p){ if(i==null||i.length<2||i.length%2!=0) throw new IllegalArgumentException(); } }
