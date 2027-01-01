package org.json;
import java.util.*;
public class JSONObject {
  public static final Object NULL=new Object(){ public String toString(){ return "null"; } };
  final HashMap<String,Object> m=new HashMap<String,Object>();
  public JSONObject(){}
  public JSONObject(Map<?,?> mm){ for(Map.Entry<?,?> e:mm.entrySet()) if(e.getValue()!=null) m.put(String.valueOf(e.getKey()),e.getValue()); }
  public JSONObject(String s) throws JSONException { P p=new P(s); Object o=p.val(); p.ws(); if(!(o instanceof JSONObject)) throw new JSONException("not an object"); m.putAll(((JSONObject)o).m); }
  public JSONObject put(String k,Object v) throws JSONException { if(v==null) m.remove(k); else { if(v instanceof Double&&(((Double)v).isNaN()||((Double)v).isInfinite())) throw new JSONException("bad number"); if(v instanceof Float){ float f=(Float)v; if(Float.isNaN(f)||Float.isInfinite(f)) throw new JSONException("bad number"); v=Double.valueOf(f); } m.put(k,v); } return this; }
  public JSONObject put(String k,int v) throws JSONException { return put(k,(Object)Integer.valueOf(v)); }
  public JSONObject put(String k,long v) throws JSONException { return put(k,(Object)Long.valueOf(v)); }
  public JSONObject put(String k,double v) throws JSONException { return put(k,(Object)Double.valueOf(v)); }
  public JSONObject put(String k,boolean v) throws JSONException { return put(k,(Object)Boolean.valueOf(v)); }
  public JSONObject putOpt(String k,Object v) throws JSONException { return v==null?this:put(k,v); }
  public boolean has(String k){ return m.containsKey(k); }
  public boolean isNull(String k){ Object o=m.get(k); return o==null||o==NULL; }
  public Object remove(String k){ return m.remove(k); }
  public int length(){ return m.size(); }
  public Iterator<String> keys(){ return new ArrayList<String>(m.keySet()).iterator(); }
  public JSONArray names(){ if(m.isEmpty()) return null; JSONArray a=new JSONArray(); for(String k:m.keySet()) a.putRaw(k); return a; }
  public Object opt(String k){ return m.get(k); }
  public Object get(String k) throws JSONException { Object o=m.get(k); if(o==null) throw new JSONException("missing "+k); return o; }
  static double num(Object o,boolean strict) throws JSONException { if(o instanceof Number) return ((Number)o).doubleValue(); if(o instanceof String){ try{ return Double.parseDouble((String)o); }catch(Exception e){} } if(strict) throw new JSONException("not a number"); return Double.NaN; }
  public int getInt(String k) throws JSONException { return (int)num(get(k),true); }
  public long getLong(String k) throws JSONException { Object o=get(k); if(o instanceof Number) return ((Number)o).longValue(); return (long)num(o,true); }
  public double getDouble(String k) throws JSONException { return num(get(k),true); }
  public boolean getBoolean(String k) throws JSONException { Object o=get(k); if(o instanceof Boolean) return (Boolean)o; if(o instanceof String){ if("true".equalsIgnoreCase((String)o)) return true; if("false".equalsIgnoreCase((String)o)) return false; } throw new JSONException("not a boolean"); }
  public String getString(String k) throws JSONException { Object o=get(k); if(o==NULL) throw new JSONException("null"); return String.valueOf(o); }
  public JSONObject getJSONObject(String k) throws JSONException { Object o=get(k); if(o instanceof JSONObject) return (JSONObject)o; throw new JSONException("not object"); }
  public JSONArray getJSONArray(String k) throws JSONException { Object o=get(k); if(o instanceof JSONArray) return (JSONArray)o; throw new JSONException("not array"); }
  public int optInt(String k){ return optInt(k,0); }
  public int optInt(String k,int d){ Object o=m.get(k); if(o==null) return d; try{ double v=num(o,false); return Double.isNaN(v)?d:(int)v; }catch(Exception e){ return d; } }
  public long optLong(String k){ return optLong(k,0L); }
  public long optLong(String k,long d){ Object o=m.get(k); if(o instanceof Number) return ((Number)o).longValue(); try{ double v=num(o,false); return Double.isNaN(v)?d:(long)v; }catch(Exception e){ return d; } }
  public double optDouble(String k){ return optDouble(k,Double.NaN); }
  public double optDouble(String k,double d){ Object o=m.get(k); if(o==null) return d; try{ double v=num(o,false); return Double.isNaN(v)?d:v; }catch(Exception e){ return d; } }
  public boolean optBoolean(String k){ return optBoolean(k,false); }
  public boolean optBoolean(String k,boolean d){ Object o=m.get(k); if(o instanceof Boolean) return (Boolean)o; if(o instanceof String){ if("true".equalsIgnoreCase((String)o)) return true; if("false".equalsIgnoreCase((String)o)) return false; } return d; }
  public String optString(String k){ return optString(k,""); }
  public String optString(String k,String d){ Object o=m.get(k); return o==null||o==NULL?d:String.valueOf(o); }
  public JSONObject optJSONObject(String k){ Object o=m.get(k); return o instanceof JSONObject?(JSONObject)o:null; }
  public JSONArray optJSONArray(String k){ Object o=m.get(k); return o instanceof JSONArray?(JSONArray)o:null; }
  public String toString(){ StringBuilder b=new StringBuilder("{"); boolean f=true; for(Map.Entry<String,Object> e:m.entrySet()){ if(!f) b.append(','); f=false; b.append(quote(e.getKey())).append(':'); w(b,e.getValue()); } return b.append('}').toString(); }
  public String toString(int i){ return toString(); }
  static void w(StringBuilder b,Object v){ if(v==null||v==NULL) b.append("null"); else if(v instanceof String) b.append(quote((String)v)); else if(v instanceof Number||v instanceof Boolean||v instanceof JSONObject||v instanceof JSONArray) b.append(v.toString()); else b.append(quote(String.valueOf(v))); }
  static String quote(String s){ StringBuilder b=new StringBuilder("\""); for(int i=0;i<s.length();i++){ char c=s.charAt(i); switch(c){ case '"': b.append("\\\""); break; case '\\': b.append("\\\\"); break; case '\n': b.append("\\n"); break; case '\r': b.append("\\r"); break; case '\t': b.append("\\t"); break; default: if(c<32) b.append(String.format("\\u%04x",(int)c)); else b.append(c); } } return b.append('"').toString(); }
  static final class P { final String s; int i=0; P(String s){ this.s=s; }
    void ws(){ while(i<s.length()&&Character.isWhitespace(s.charAt(i))) i++; }
    Object val() throws JSONException { ws(); if(i>=s.length()) throw new JSONException("eof"); char c=s.charAt(i);
      if(c=='{'){ i++; JSONObject o=new JSONObject(); ws(); if(s.charAt(i)=='}'){ i++; return o; } while(true){ ws(); Object k=val(); if(!(k instanceof String)) throw new JSONException("key"); ws(); if(s.charAt(i++)!=':') throw new JSONException("colon"); Object v=val(); o.m.put((String)k,v==null?NULL:v); ws(); char d=s.charAt(i++); if(d=='}') return o; if(d!=',') throw new JSONException("comma"); } }
      if(c=='['){ i++; JSONArray a=new JSONArray(); ws(); if(s.charAt(i)==']'){ i++; return a; } while(true){ Object v=val(); a.putRaw(v==null?NULL:v); ws(); char d=s.charAt(i++); if(d==']') return a; if(d!=',') throw new JSONException("comma"); } }
      if(c=='"'||c=='\''){ i++; StringBuilder b=new StringBuilder(); while(true){ char d=s.charAt(i++); if(d==c) break; if(d=='\\'){ char e=s.charAt(i++); switch(e){ case 'n': b.append('\n'); break; case 'r': b.append('\r'); break; case 't': b.append('\t'); break; case 'b': b.append('\b'); break; case 'f': b.append('\f'); break; case 'u': b.append((char)Integer.parseInt(s.substring(i,i+4),16)); i+=4; break; default: b.append(e); } } else b.append(d); } return b.toString(); }
      int st=i; while(i<s.length()&&",:]} \t\r\n".indexOf(s.charAt(i))<0) i++; String t=s.substring(st,i); if(t.equals("true")) return Boolean.TRUE; if(t.equals("false")) return Boolean.FALSE; if(t.equals("null")) return NULL;
      try{ if(t.indexOf('.')<0&&t.indexOf('e')<0&&t.indexOf('E')<0){ long l=Long.parseLong(t); return l>=Integer.MIN_VALUE&&l<=Integer.MAX_VALUE?(Object)Integer.valueOf((int)l):(Object)Long.valueOf(l); } return Double.valueOf(t); }catch(Exception e){ throw new JSONException("bad token "+t); } } }
}
