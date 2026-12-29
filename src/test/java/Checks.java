package cn.noblecraft.tweaks;

import java.util.*;
import java.io.*;
import java.util.zip.*;
import org.yaml.snakeyaml.Yaml;
import org.bukkit.event.*;
import static cn.noblecraft.tweaks.Shape.Cell.*;

public final class Checks {
    static int count;
    static void ok(boolean condition,String label){
        if(!condition)throw new AssertionError(label);
        count++;
    }
    static Set<Shape.Point> scan(String[] rows,int w,int h,int cap){
        return Shape.flood(pt->{
            int x=pt.x()+1,y=pt.y()+1;
            if(x<0||y<0||y>=rows.length||x>=rows[y].length())return INVALID;
            return switch(rows[y].charAt(x)){case '#'->FRAME;case '.'->INSIDE;default->INVALID;};
        },w,h,cap);
    }
    static Map<String,Object> read(ZipFile z,String file)throws Exception{
        try(var in=z.getInputStream(z.getEntry(file))){return new Yaml().load(in);}
    }
    public static void main(String[] args)throws Exception{
        var l=new String[]{"####","#..#","#.##","#.##","####"};
        ok(scan(l,2,3,4).size()==4,"L shape");
        ok(scan(l,1,3,4).isEmpty(),"width cap");
        ok(scan(l,2,2,4).isEmpty(),"height cap");
        ok(scan(l,2,3,3).isEmpty(),"area cap");
        ok(scan(new String[]{"###","#.#","#.#","#.#"},3,5,40).isEmpty(),"open bottom");
        ok(scan(new String[]{"###","#.#","#X#","###"},3,5,40).isEmpty(),"obstruction");
        ok(scan(new String[]{"####","#..#","####"},3,5,40).isEmpty(),"no headroom");
        ok(scan(new String[]{"####","#..#","#..#","#..#","####"},2,3,6).size()==6,"rectangle");
        for(var status:org.bukkit.entity.Boat.Status.values()){
            boolean supported=Set.of("ON_LAND","IN_WATER").contains(status.name());
            ok(Rules.canJump(status,false)==supported,"boat input on "+status);
        }
        int[] calls={0};
        ok(Shape.flood(pt->{calls[0]++;return INSIDE;},20,40,256).isEmpty()&&calls[0]<=257,"bounded open air");
        ok(Rules.convert("DIRT").equals("MUD"),"mud");
        for(String color:"WHITE ORANGE MAGENTA LIGHT_BLUE YELLOW LIME PINK GRAY LIGHT_GRAY CYAN PURPLE BLUE BROWN GREEN RED BLACK".split(" "))
            ok(Rules.convert(color+"_CONCRETE_POWDER").equals(color+"_CONCRETE"),color);
        for(String item:List.of("COARSE_DIRT","SAND","RED_CONCRETE","POTION","DIAMOND"))ok(Rules.convert(item)==null,"skip "+item);
        ok(Rules.inBand(310.0,310,320)&&Rules.inBand(320.99,310,320),"launch boundaries");
        ok(!Rules.inBand(309.9,310,320)&&!Rules.inBand(321,310,320),"launch outside");
        ok(Rules.inBand(365.9,350,365)&&!Rules.inBand(366,350,365)&&!Rules.inBand(349.99,350,365),"apex");
        ok(Rules.confirm(9,9,60,60,true),"confirm");
        ok(!Rules.confirm(8,9,10,60,true),"wrong slot");
        ok(!Rules.confirm(9,9,1,60,false),"changed item");
        ok(!Rules.confirm(9,9,0,60,true),"same tick");
        ok(!Rules.confirm(9,9,61,60,true),"expired");
        try(var z=new ZipFile(args[0])){
            var plugin=read(z,"plugin.yml");var config=read(z,"config.yml");var messages=read(z,"messages.yml");
            ok("Tweakin-N".equals(plugin.get("name"))&&"26.3".equals(plugin.get("api-version")),"identity");
            ok(z.getEntry(plugin.get("main").toString().replace('.','/')+".class")!=null,"entrypoint");
            var modules=(Map<?,?>)config.get("modules");var permissions=(Map<?,?>)plugin.get("permissions");
            var disabled=new HashSet<String>();
            for(Feature f:Feature.values()){
                var options=(Map<?,?>)modules.get(f.key);
                ok(options!=null&&options.get("disabled-worlds") instanceof List&&options.get("enabled") instanceof Boolean,"module "+f.key);
                if(Boolean.FALSE.equals(options.get("enabled")))disabled.add(f.key);
                ok(permissions.containsKey("tweakinn.use."+f.key),"permission "+f.key);
            }
            ok(modules.size()==20&&Feature.values().length==20,"20 switches");
            ok(disabled.equals(Set.of("storm-channeling","lapis-in-table","custom-shaped-portals","shear-item-frame","lava-bucket-trash-can")),"safe defaults");
            ok(messages.containsKey("saved")&&messages.containsKey("trash"),"messages");
            int handlers=0;
            for(var e:Collections.list(z.entries())){
                if(!e.getName().endsWith(".class"))continue;
                String path=e.getName();
                ok(path.startsWith("cn/noblecraft/tweaks/")&&!path.endsWith("Checks.class"),"no bundled third-party or test classes");
                Class<?> type=Class.forName(path.substring(0,path.length()-6).replace('/','.'),false,Checks.class.getClassLoader());
                if(!Listener.class.isAssignableFrom(type))continue;
                for(var m:type.getDeclaredMethods())if(m.isAnnotationPresent(EventHandler.class)){
                    ok(m.getParameterCount()==1&&Event.class.isAssignableFrom(m.getParameterTypes()[0]),"event "+m.getName());
                    m.getParameterTypes()[0].getMethod("getHandlerList");
                    handlers++;
                }
            }
            ok(handlers>=20,"event bindings");
            System.out.println(handlers+" listener methods verified");
        }
        System.out.println(count+" checks passed");
    }
}
