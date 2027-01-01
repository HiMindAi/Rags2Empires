package org.json;
import java.util.*;
public class JSONArray {
  final ArrayList<Object> l=new ArrayList<Object>();
  public JSONArray(){}
  public JSONArray(String s) throws JSONException { Object o=new JSONObject.P(s).val(); if(!(o instanceof JSONArray)) throw new JSONException("not an array"); l.addAll(((JSONArray)o).l); }
  public JSONArray(Object arr){ if(arr instanceof Collection){ for(Object o:(Collection<?>)arr) put(o); } else if(arr!=null&&arr.getClass().isArray()){ int n=java.lang.reflect.Array.getLength(arr); for(int i=0;i<n;i++) put(java.lang.reflect.Array.get(arr,i)); } }
  public JSONArray(Collection<?> c){ this((Object)c); }
  void putRaw(Object o){ l.add(o); }
  public JSONArray put(Object v){ if(v instanceof Float) v=Double.valueOf((Float)v); l.add(v==null?JSONObject.NULL:v); return this; }
  public JSONArray put(int v){ return put((Object)Integer.valueOf(v)); }
  public JSONArray put(long v){ return put((Object)Long.valueOf(v)); }
  public JSONArray put(double v){ return put((Object)Double.valueOf(v)); }
  public JSONArray put(boolean v){ return put((Object)Boolean.valueOf(v)); }
  public JSONArray put(int i,Object v){ while(l.size()<=i) l.add(JSONObject.NULL); l.set(i,v==null?JSONObject.NULL:v); return this; }
  public int length(){ return l.size(); }
  public Object remove(int i){ return i>=0&&i<l.size()?l.remove(i):null; }
  public boolean isNull(int i){ Object o=opt(i); return o==null||o==JSONObject.NULL; }
  public Object opt(int i){ return i>=0&&i<l.size()?l.get(i):null; }
  public Object get(int i) throws JSONException { if(i<0||i>=l.size()) throw new JSONException("index"); return l.get(i); }
  public int getInt(int i) throws JSONException { return (int)JSONObject.num(get(i),true); }
  public long getLong(int i) throws JSONException { Object o=get(i); return o instanceof Number?((Number)o).longValue():(long)JSONObject.num(o,true); }
  public double getDouble(int i) throws JSONException { return JSONObject.num(get(i),true); }
  public boolean getBoolean(int i) throws JSONException { Object o=get(i); if(o instanceof Boolean) return (Boolean)o; throw new JSONException("not boolean"); }
  public String getString(int i) throws JSONException { return String.valueOf(get(i)); }
  public JSONObject getJSONObject(int i) throws JSONException { Object o=get(i); if(o instanceof JSONObject) return (JSONObject)o; throw new JSONException("not object"); }
  public JSONArray getJSONArray(int i) throws JSONException { Object o=get(i); if(o instanceof JSONArray) return (JSONArray)o; throw new JSONException("not array"); }
  public int optInt(int i){ return optInt(i,0); } public int optInt(int i,int d){ Object o=opt(i); if(o==null) return d; double v; try{ v=JSONObject.num(o,false); }catch(Exception e){ return d; } return Double.isNaN(v)?d:(int)v; }
  public long optLong(int i){ Object o=opt(i); return o instanceof Number?((Number)o).longValue():0L; }
  public double optDouble(int i){ return optDouble(i,Double.NaN); } public double optDouble(int i,double d){ Object o=opt(i); if(o==null) return d; try{ double v=JSONObject.num(o,false); return Double.isNaN(v)?d:v; }catch(Exception e){ return d; } }
  public boolean optBoolean(int i){ Object o=opt(i); return o instanceof Boolean&&(Boolean)o; }
  public String optString(int i){ return optString(i,""); } public String optString(int i,String d){ Object o=opt(i); return o==null||o==JSONObject.NULL?d:String.valueOf(o); }
  public JSONObject optJSONObject(int i){ Object o=opt(i); return o instanceof JSONObject?(JSONObject)o:null; }
  public JSONArray optJSONArray(int i){ Object o=opt(i); return o instanceof JSONArray?(JSONArray)o:null; }
  public String toString(){ StringBuilder b=new StringBuilder("["); for(int i=0;i<l.size();i++){ if(i>0) b.append(','); JSONObject.w(b,l.get(i)); } return b.append(']').toString(); }
  public String toString(int i){ return toString(); }
}
