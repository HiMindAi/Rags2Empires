package android.graphics;
public class Paint { public static final int ANTI_ALIAS_FLAG=1; public enum Style{FILL,STROKE,FILL_AND_STROKE} public enum Align{LEFT,CENTER,RIGHT}
 float ts=12; int color=0xff000000; Style style=Style.FILL; Align align=Align.LEFT; float sw=1; boolean bold;
 public Paint(){} public Paint(int f){} public Typeface setTypeface(Typeface t){ bold=t!=null; return t; } public void setTextSize(float s){ if(s<=0) throw new IllegalArgumentException("textSize"); ts=s; } public void setTextAlign(Align a){ align=a; } public void setColor(int c){ color=c; } public void setStyle(Style s){ style=s; } public void setStrokeWidth(float w){ sw=w; } public PathEffect setPathEffect(PathEffect e){ return e; } public void setFilterBitmap(boolean b){}
 java.awt.Font font(){ return new java.awt.Font("Open Sans",java.awt.Font.BOLD,Math.max(1,Math.round(ts))); }
 static final java.awt.image.BufferedImage TMP=new java.awt.image.BufferedImage(4,4,java.awt.image.BufferedImage.TYPE_INT_ARGB);
 public float measureText(String s){ if(s==null) throw new NullPointerException("text"); java.awt.Graphics2D g=TMP.createGraphics(); g.setRenderingHint(java.awt.RenderingHints.KEY_FRACTIONALMETRICS,java.awt.RenderingHints.VALUE_FRACTIONALMETRICS_ON); float w=(float)font().getStringBounds(s,g.getFontRenderContext()).getWidth(); g.dispose(); return w; } }
