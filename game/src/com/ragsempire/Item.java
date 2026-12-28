package com.ragsempire;
import java.util.Random;
import org.json.*;

public final class Item {
    public static final String[] RES_NAME={"","Fire","Frost","Venom"}; public static final String[] RES_SUFFIX={""," of Embers"," of Frostward"," of the Bogwalker"};
    public int slot, rarity, ilvl, wtype, value, res, plus, legend; public float resv; public float power; public String name;

    public static Item gen(Random r,int ilvl,int slot,int rarity){
        Item it=new Item(); it.slot=slot; it.ilvl=Math.max(1,ilvl);
        if(rarity<0){ float x=r.nextFloat(); rarity=x<0.55f?0:x<0.80f?1:x<0.93f?2:x<0.98f?3:x<0.995f?4:5; }
        it.rarity=rarity;
        int mat=Math.min(Defs.MATERIAL.length-1,it.ilvl/6);
        String base; float basePow;
        if(slot==0){ it.wtype=r.nextInt(Defs.WTYPE.length); base=Defs.WTYPE[it.wtype]; basePow=Defs.WBASE[it.wtype]; }
        else { boolean heavy=mat>=3; base=(heavy?Defs.ARMOR_BASE_HEAVY:Defs.ARMOR_BASE)[slot]; basePow=slot==2?8:slot==1?4:slot==3?3:2; }
        it.power=basePow*(1f+0.14f*it.ilvl)*Defs.RARITY_MULT[rarity]*(0.9f+0.2f*r.nextFloat());
        StringBuilder n=new StringBuilder();
        n.append(Defs.MATERIAL[mat]).append(' ').append(base);
        if(slot>=1&&rarity>=1&&r.nextFloat()<0.22f+0.1f*rarity){ it.res=1+r.nextInt(3); it.resv=Math.min(0.6f,0.12f+0.04f*rarity+0.002f*it.ilvl+0.1f*r.nextFloat()); }
        if(it.res>0) n.append(RES_SUFFIX[it.res]); else if(rarity>=2) n.append(' ').append(Defs.SUFFIX[r.nextInt(Defs.SUFFIX.length)]);
        if(it.ilvl>72) n.append(" +").append((it.ilvl-72)/6);
        it.name=n.toString();
        it.value=Math.max(2,(int)(it.power*(4+rarity*3)*(1+it.resv)));
        return it;
    }
    public static final int MAX_PLUS=10;
    public void tag(){ name=name.replaceAll(" \\[\\+\\d+\\]$",""); if(plus>0) name=name+" [+"+plus+"]"; }
    public int color(){ if(legend>0){ Relics.Look l=Relics.look(legend); if(l!=null) return l.c; } return Defs.RARITY_COLOR[rarity]; }
    public int matColor(){ return Defs.MATERIAL_COLOR[Math.min(Defs.MATERIAL.length-1,ilvl/6)]; }
    public String stat(){ return (slot==0?String.format("%.0f dmg",power):slot==4?String.format("+%.0f%% dmg",power*0.8f):String.format("%.0f armor",power))+(legend>0?" · "+(legend<Relics.FIRST?Defs.LEG_EFFECT[legend-1]:Relics.effect(legend)):"")+(res>0?String.format(" · %d%% %s res",(int)(resv*100),RES_NAME[res]):""); }

    public JSONObject toJson() throws JSONException {
        JSONObject o=new JSONObject(); o.put("s",slot);o.put("r",rarity);o.put("l",ilvl);o.put("w",wtype);o.put("v",value);o.put("p",power);o.put("n",name); if(res>0){ o.put("rt",res); o.put("rv",resv); } if(plus>0) o.put("u",plus); if(legend>0) o.put("lg",legend); return o; }
    public static Item fromJson(JSONObject o) throws JSONException {
        Item i=new Item(); i.slot=o.getInt("s");i.rarity=o.getInt("r");i.ilvl=o.getInt("l");i.wtype=o.getInt("w");i.value=o.getInt("v");i.power=(float)o.getDouble("p");i.name=o.getString("n"); i.plus=o.optInt("u",0); i.legend=o.optInt("lg",0); i.res=o.optInt("rt",0); i.resv=(float)o.optDouble("rv",0); return i; }
}
