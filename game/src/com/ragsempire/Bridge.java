package com.ragsempire;
import org.json.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Two-way bridge between the 3D realm and the bundled Unciv strategy game.
 *  Export: builds a real Unciv 5.0.3 save (from pre-generated templates) mirroring the realm - settlements become cities, gold and
 *  learning carry over - and writes it as Unciv's "Autosave" so the Atlas "Resume" button opens it.
 *  Import: reads that save back after play and pays out gold, new colonies, knowledge and settlements lost. */
public class Bridge {
    public interface Tpl { String read(int k) throws IOException; }
    static final String[] TECH={"Agriculture","Pottery","Animal Husbandry","Archery","Mining","Sailing","Calendar","Writing","Trapping","The Wheel","Masonry","Bronze Working","Optics","Horseback Riding","Mathematics","Construction","Philosophy","Drama and Poetry","Currency","Engineering","Iron Working","Theology","Civil Service","Guilds","Metal Casting","Compass","Education","Chivalry","Machinery","Physics","Steel","Astronomy","Acoustics","Banking","Printing Press","Gunpowder","Navigation","Architecture","Economics","Metallurgy","Chemistry","Archaeology","Scientific Theory","Industrialization","Rifling","Military Science","Fertilizer","Biology","Electricity","Steam Power","Dynamite","Refrigeration","Radio","Replaceable Parts","Flight","Railroads","Plastics","Electronics","Ballistics","Combustion","Pharmaceuticals","Atomic Theory","Radar","Combined Arms","Ecology","Nuclear Fission","Rocketry","Computers","Telecommunications","Mobile Tactics","Advanced Ballistics","Satellites","Robotics","Lasers","Globalization","Particle Physics","Nuclear Fusion","Nanotechnology","Stealth","Future Tech"};
    static final String[] B64="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".split("");
    public static String enc(byte[] d){ StringBuilder sb=new StringBuilder(); String A="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        for(int i=0;i<d.length;i+=3){ int b0=d[i]&255,b1=i+1<d.length?d[i+1]&255:0,b2=i+2<d.length?d[i+2]&255:0; sb.append(A.charAt(b0>>2)).append(A.charAt(((b0&3)<<4)|(b1>>4))); sb.append(i+1<d.length?A.charAt(((b1&15)<<2)|(b2>>6)):'='); sb.append(i+2<d.length?A.charAt(b2&63):'='); } return sb.toString(); }
    public static byte[] dec(String s){ ByteArrayOutputStream o=new ByteArrayOutputStream(); int acc=0,bits=0; for(int i=0;i<s.length();i++){ char c=s.charAt(i); int v; if(c>='A'&&c<='Z') v=c-'A'; else if(c>='a'&&c<='z') v=c-'a'+26; else if(c>='0'&&c<='9') v=c-'0'+52; else if(c=='+') v=62; else if(c=='/') v=63; else continue; acc=(acc<<6)|v; bits+=6; if(bits>=8){ bits-=8; o.write((acc>>bits)&255); } } return o.toByteArray(); }
    static String unzip(String b64) throws IOException { GZIPInputStream in=new GZIPInputStream(new ByteArrayInputStream(dec(b64.trim()))); ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0) o.write(buf,0,n); return o.toString("UTF-8"); }
    static String zip(String json) throws IOException { ByteArrayOutputStream o=new ByteArrayOutputStream(); GZIPOutputStream z=new GZIPOutputStream(o); z.write(json.getBytes("UTF-8")); z.close(); return enc(o.toByteArray()); }
    static JSONObject human(JSONObject j) throws JSONException { JSONArray cs=j.getJSONArray("civilizations"); for(int i=0;i<cs.length();i++){ JSONObject c=cs.getJSONObject(i); if("Human".equals(c.optString("playerType"))) return c; } return null; }
    static File saveFile(File dir){ File d=new File(dir,"GameSaves"); d.mkdirs(); return new File(d,"Autosave"); }
    static String clean(String n){ return n.replace("\"","").replace("\\","").replace("<","").replace(">",""); }

    static int techCount(Game g){ int lv=g.roster.isEmpty()?1:g.roster.get(0).level; return Math.max(1,Math.min(TECH.length,1+lv*2+g.ownedCount()*2+(g.crowned?8:0)+(g.empire?10:0))); }

    /** @return human-readable status */
    public static String export(Game g,Tpl tpl,File dir){
        try{
            ArrayList<World.Poi> ps=new ArrayList<>(); for(String id:g.owned.keySet()){ World.Poi p=g.findPoi(id); if(p!=null) ps.add(p); }
            for(int a=1;a<ps.size();a++){ World.Poi k=ps.get(a); int b=a-1; while(b>=0&&ps.get(b).level<k.level){ ps.set(b+1,ps.get(b)); b--; } ps.set(b+1,k); }
            ArrayList<String> names=new ArrayList<>(); ArrayList<World.Poi> used=new ArrayList<>();
            for(World.Poi p:ps){ if(names.size()>=11) break; String n=clean(p.name==null?"Outpost":p.name); if(names.contains(n)) n=n+" "+(names.size()+1); names.add(n); used.add(p); }
            if(names.isEmpty()) names.add(clean(g.lastRest==null||g.lastRest.length()==0?"Homestead":g.lastRest+" Homestead"));
            JSONObject j=new JSONObject(unzip(tpl.read(names.size())));
            JSONObject me=human(j); if(me==null) return "Template error";
            int gold=(int)Math.min(200000,Math.max(0,g.gold)); me.put("gold",gold);
            JSONArray cities=me.getJSONArray("cities");
            for(int i=0;i<cities.length()&&i<names.size();i++){ JSONObject c=cities.getJSONObject(i); c.put("name",names.get(i));
                if(i<used.size()){ World.Poi p=used.get(i); Game.Own o=g.owned.get(p.id); int pop=1+p.level/2+o.market+o.barracks; c.put("population",new JSONObject().put("population",Math.min(25,pop)));
                    JSONObject cc=c.getJSONObject("cityConstructions"); JSONArray bb=cc.optJSONArray("builtBuildings"); if(bb==null){ bb=new JSONArray(); cc.put("builtBuildings",bb); }
                    if(o.walls>0) bb.put("Walls"); if(o.barracks>0) bb.put("Barracks"); if(o.market>0) bb.put("Market"); if(o.keep>0) bb.put("Castle"); } }
            int nt=techCount(g); JSONArray tr=new JSONArray(); for(int i=0;i<nt;i++) tr.put(TECH[i]); me.getJSONObject("tech").put("techsResearched",tr);
            String id="rags-"+Long.toHexString(System.nanoTime())+Integer.toHexString(new Random().nextInt()); j.put("gameId",id);
            File f=saveFile(dir); if(f.exists()){ try{ String old=unzip(readAll(f)); if(!old.contains("\"gameId\":\"rags-")){ File bk=new File(f.getParentFile(),"Autosave-before-rags-"+System.currentTimeMillis()/1000); f.renameTo(bk); } }catch(Exception e){} }
            File t=new File(f.getParentFile(),"Autosave.rags.tmp"); FileOutputStream os=new FileOutputStream(t); os.write(zip(j.toString()).getBytes("UTF-8")); os.close(); if(f.exists()) f.delete(); if(!t.renameTo(f)) return "Could not write save";
            g.uncivId=id; g.uncivTurns=0; g.uncivGold=gold; g.uncivTechs=nt; g.uncivCities=join(names);
            return "Atlas prepared: "+names.size()+" cit"+(names.size()==1?"y":"ies")+", "+gold+" gold, "+nt+" techs.";
        }catch(Exception e){ return "Atlas export failed: "+e; }
    }
    static String join(List<String> l){ StringBuilder sb=new StringBuilder(); for(String s:l){ if(sb.length()>0) sb.append('|'); sb.append(s); } return sb.toString(); }
    static String readAll(File f) throws IOException { FileInputStream in=new FileInputStream(f); ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] b=new byte[8192]; int n; while((n=in.read(b))>0) o.write(b,0,n); in.close(); return o.toString("UTF-8"); }

    /** Reads the Unciv autosave and applies its results to the realm. Returns a message, or null when there is nothing to import. */
    public static String importResults(Game g,File... dirs){
        if(g.uncivId==null||g.uncivId.length()==0) return null;
        try{
            JSONObject j=null; long best=-1; for(File d:dirs){ if(d==null) continue; File f=saveFile(d); if(!f.exists()||f.lastModified()<=best) continue; try{ JSONObject c=new JSONObject(unzip(readAll(f))); if(g.uncivId.equals(c.optString("gameId"))){ j=c; best=f.lastModified(); } }catch(Exception e){} }
            if(j==null) return null;
            JSONObject me=human(j); if(me==null) return null;
            int gold=me.optInt("gold",g.uncivGold); int turns=j.optInt("turns",0);
            JSONArray cs=me.optJSONArray("cities"); ArrayList<String> now=new ArrayList<>(); if(cs!=null) for(int i=0;i<cs.length();i++) now.add(cs.getJSONObject(i).optString("name"));
            JSONObject tech=me.optJSONObject("tech"); int techs=tech!=null&&tech.optJSONArray("techsResearched")!=null?tech.getJSONArray("techsResearched").length():g.uncivTechs;
            ArrayList<String> before=new ArrayList<>(Arrays.asList(g.uncivCities.length()==0?new String[0]:g.uncivCities.split("\\|")));
            StringBuilder msg=new StringBuilder(); int dGold=gold-g.uncivGold;
            if(dGold>0){ g.gold+=dGold; msg.append("+").append(dGold).append(" gold from the Atlas. "); } else if(dGold<0){ int loss=Math.min(g.gold,-dGold); g.gold-=loss; msg.append("-").append(loss).append(" gold spent in the Atlas. "); }
            int colonies=0; for(String n:now) if(!before.contains(n)) colonies++; if(colonies>0){ int bonus=150*colonies; g.gold+=bonus; msg.append(colonies).append(" new colon").append(colonies==1?"y":"ies").append(" founded (+").append(bonus).append("g). "); }
            int lost=0; for(String b:before){ if(now.contains(b)) continue; for(String id:new ArrayList<>(g.owned.keySet())){ World.Poi p=g.findPoi(id); if(p!=null&&b.equals(clean(p.name==null?"":p.name))){ g.owned.remove(id); g.cleared.remove(id); g.garrisons.remove(id); lost++; break; } } }
            if(lost>0) msg.append(lost).append(" settlement").append(lost==1?"":"s").append(" lost to enemies! ");
            int dT=techs-g.uncivTechs; if(dT>0&&g.active!=null){ g.addXpPublic(g.active,25L*Math.max(1,g.active.level)*dT); msg.append(dT).append(" techs learned. "); }
            g.uncivGold=gold; g.uncivTechs=Math.max(techs,g.uncivTechs); g.uncivCities=join(now.isEmpty()?before:now);
            String r=msg.toString().trim(); if(turns>g.uncivTurns){ if(r.isEmpty()) r="The Atlas campaign advanced "+(turns-g.uncivTurns)+" turns."; g.uncivTurns=turns; } return r.isEmpty()?null:r;
        }catch(Exception e){ return null; }
    }
}
