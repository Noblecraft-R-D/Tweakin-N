package cn.noblecraft.tweaks;

import java.lang.reflect.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

// Dependencies are optional. Never silently grant access after a failed region lookup.
final class Hooks {
    private final TweakinN n;
    private final Plugin wg,ia;
    private Method wrap,adapt,test,custom,remove,place;
    private Object query,flags,cp;
    private boolean warned;
    Hooks(TweakinN n){
        this.n=n;
        var pm=Bukkit.getPluginManager();
        wg=pm.getPlugin("WorldGuard");ia=pm.getPlugin("ItemsAdder");
        if(wg!=null)try{
            var cl=wg.getClass().getClassLoader();
            String root="com.sk89q.worldguard.";
            var api=cl.loadClass(root+"WorldGuard");
            Object platform=api.getMethod("getPlatform").invoke(api.getMethod("getInstance").invoke(null));
            Object container=platform.getClass().getMethod("getRegionContainer").invoke(platform);
            query=container.getClass().getMethod("createQuery").invoke(container);
            var flag=cl.loadClass(root+"protection.flags.StateFlag");
            flags=Array.newInstance(flag,1);
            Array.set(flags,0,cl.loadClass(root+"protection.flags.Flags").getField("BUILD").get(null));
            wrap=wg.getClass().getMethod("wrapPlayer",Player.class);
            adapt=cl.loadClass("com.sk89q.worldedit.bukkit.BukkitAdapter").getMethod("adapt",Location.class);
            var local=cl.loadClass(root+"LocalPlayer");
            for(Method m:query.getClass().getMethods()){
                var t=m.getParameterTypes();
                if(m.getName().equals("testState")&&t.length==3&&t[0]==adapt.getReturnType()
                   &&t[1].isAssignableFrom(local)&&t[2]==flags.getClass()){test=m;break;}
            }
            if(test==null)throw new NoSuchMethodException("RegionQuery.testState");
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){n.getLogger().severe("WorldGuard 查询不可用，禁止额外修改 "+e);}
        if(ia!=null)try{
            custom=ia.getClass().getClassLoader().loadClass("dev.lone.itemsadder.api.CustomBlock").getMethod("byAlreadyPlaced",Block.class);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){n.getLogger().warning("ItemsAdder 方块查询不可用，保守禁用方块扩展 "+e);}
        Plugin core=pm.getPlugin("CoreProtect");
        if(core!=null&&core.isEnabled())try{
            Object api=core.getClass().getMethod("getAPI").invoke(core);
            remove=api.getClass().getMethod("logRemoval",String.class,Location.class,Material.class,BlockData.class);
            place=api.getClass().getMethod("logPlacement",String.class,Location.class,Material.class,BlockData.class);
            cp=api;
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){n.getLogger().warning("CoreProtect 日志桥不可用 "+e);}
    }
    String status(){return "WG "+(wg==null?"—":test==null?"异常":"已连接")+" · IA "+(ia==null?"—":custom==null?"异常":"已连接")+" · CO "+(cp==null?"—":"已连接");}
    boolean allow(Player p,Location at){
        if(p.getWorld()!=at.getWorld()||!at.getWorld().getWorldBorder().isInside(at))return false;
        if(wg==null)return true;
        try{return wg.isEnabled()&&test!=null&&(boolean)test.invoke(query,adapt.invoke(null,at),wrap.invoke(wg,p),flags);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError e){warn(e);return false;}
    }
    boolean block(Player p,Block b){
        if(!allow(p,b.getLocation()))return false;
        try{return ia==null||b.isEmpty()||(custom!=null&&ia.isEnabled()&&custom.invoke(null,b)==null);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError e){warn(e);return false;}
    }
    void record(Player p,BlockState before,Block after){
        if(cp==null)return;
        try{
            if(!before.getType().isAir())remove.invoke(cp,p.getName(),before.getLocation(),before.getType(),before.getBlockData());
            if(!after.isEmpty())place.invoke(cp,p.getName(),after.getLocation(),after.getType(),after.getBlockData());
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){warn(e);}
    }
    private void warn(Throwable e){if(!warned){n.getLogger().warning("插件联动失败 "+e);warned=true;}}
}
