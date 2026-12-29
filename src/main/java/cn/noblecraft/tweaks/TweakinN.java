package cn.noblecraft.tweaks;

import org.bukkit.*;

import org.bukkit.command.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.inventory.*;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import java.io.*;
import java.util.*;

import java.util.logging.Level;

public final class TweakinN extends JavaPlugin {
    private YamlConfiguration settings, messages;
    private final EnumMap<Feature,String> failures = new EnumMap<>(Feature.class);

    Hooks hooks;
    private boolean old;
    @Override public void onEnable() {
        for(String file:List.of("config.yml","messages.yml"))
            if(!new File(getDataFolder(),file).isFile()) saveResource(file,false);
        if(!read()){getServer().getPluginManager().disablePlugin(this);return;}
        hooks=new Hooks(this);
        register(Animals::new, Feature.CHICKEN_SHEARING,Feature.GRAB_CHICKEN,Feature.PAT_DOGS,
                Feature.CONFETTI_CREEPERS,Feature.SILENCE_MOBS,Feature.POISON_POTATO_USAGE,Feature.SHEAR_ITEM_FRAME);
        register(Blocks::new,Feature.ANVIL_REPAIR,Feature.HOE_HARVESTING,Feature.BETTER_LADDER,
                Feature.NOTEBLOCK_MOB_SOUNDS,Feature.BETTER_SIGN_EDIT,Feature.LECTERN_PAGE_RESET);
        register(Motion::new,Feature.JUMPY_BOATS,Feature.STORM_CHANNELING,Feature.CAULDRON_MUD,Feature.CAULDRON_CONCRETE);
        register(Trash::new,Feature.LAVA_BUCKET_TRASH_CAN);
        register(Portals::new,Feature.CUSTOM_SHAPED_PORTALS);
        register(Tables::new,Feature.LAPIS_IN_TABLE);
        getLogger().info(status());
    }
    private void register(java.util.function.Function<TweakinN, Listener> factory,Feature... fs){
        Listener l=null;
        try {
            l=factory.apply(this);
            getServer().getPluginManager().registerEvents(l,this);

        }catch(RuntimeException|LinkageError ex){
            if(l!=null)HandlerList.unregisterAll(l);
            for(var f:fs)failures.put(f,"注册失败");
            getLogger().log(Level.SEVERE,"模块组不可用 "+Arrays.toString(fs),ex);
        }
    }
    private boolean read(){
        try{
            var cfg=new YamlConfiguration(); var msg=new YamlConfiguration();
            cfg.load(new File(getDataFolder(),"config.yml"));
            msg.load(new File(getDataFolder(),"messages.yml"));
            if(!cfg.isList("disabled-worlds")||msg.getKeys(false).isEmpty())throw new IOException("缺少世界列表或消息");
            for(var f:Feature.values()){
                if(!cfg.isBoolean(f.path()+"enabled")||!cfg.isList(f.path()+"disabled-worlds"))
                    throw new IOException("请检查 "+f.key);
                for(var k:cfg.getConfigurationSection("modules."+f.key).getKeys(false)){
                    Object val=cfg.get(f.path()+k);
                    if(k.equals("enabled")||k.equals("disabled-worlds"))continue;
                    if(k.equals("consume-tag")?!(val instanceof Boolean):!(val instanceof Number n && Double.isFinite(n.doubleValue())))
                        throw new IOException("参数类型错误 "+f.key+"."+k);
                }
            }
            settings=cfg; messages=msg;
            old=Bukkit.getPluginManager().isPluginEnabled("Tweakin");
            if(old)getLogger().warning("检测到 Tweakin，已暂停所有玩法");
            return true;
        }catch(Exception e){getLogger().log(Level.SEVERE,"无法读取配置",e);return false;}
    }
    String reason(Feature f){
        if(old)return "与 Tweakin 冲突";
        if(failures.containsKey(f))return failures.get(f);
        if(!settings.getBoolean(f.path()+"enabled"))return "关闭";
        if(f==Feature.SHEAR_ITEM_FRAME && Bukkit.getPluginManager().isPluginEnabled("InvisibleItemFrames"))
            return "已有 InvisibleItemFrames";
        return null;
    }
    boolean active(Feature f,World world){
        return reason(f)==null && !settings.getStringList("disabled-worlds").contains(world.getName())
            && !settings.getStringList(f.path()+"disabled-worlds").contains(world.getName());
    }
    boolean use(Feature f,Player p){
        return (p.getGameMode()==GameMode.SURVIVAL||p.getGameMode()==GameMode.CREATIVE)
            && active(f,p.getWorld()) && p.hasPermission("tweakinn.use."+f.key);
    }
    double num(Feature f,String key,double def,double min,double max){
        return Math.clamp(settings.getDouble(f.path()+key,def),min,max);
    }
    int integer(Feature f,String key,int def,int min,int max){return (int)num(f,key,def,min,max);}
    boolean flag(Feature f,String key){return settings.getBoolean(f.path()+key,false);}
    void msg(CommandSender s,String key){
        String value=messages.getString(key,key);
        if(!value.isBlank())s.sendMessage(Component.text(value, NamedTextColor.AQUA));
    }
    boolean plain(ItemStack i){
        if(i==null||i.isEmpty()||!i.hasItemMeta())return true;
        var meta=i.getItemMeta();
        return !meta.hasCustomModelDataComponent()&&!meta.hasItemModel()&&i.getPersistentDataContainer().isEmpty();
    }
    void take(Player p,ItemStack i){
        if(p.getGameMode()!=GameMode.CREATIVE)i.subtract();
    }
    void wear(Player p){
        if(p.getGameMode()!=GameMode.CREATIVE)p.damageItemStack(EquipmentSlot.HAND,1);
    }
    void tick(Runnable r){getServer().getScheduler().runTask(this,r);}
    String status(){
        return "Tweakin-N "+getPluginMeta().getVersion()+" · "+Arrays.stream(Feature.values()).filter(f->reason(f)==null).count()
          +"/"+Feature.values().length+" 开启 · "+hooks.status();
    }
    @Override public boolean onCommand(CommandSender s,Command c,String alias,String[] a){
        String sub=a.length==0?"list":a[0].toLowerCase(Locale.ROOT);
        if(!s.hasPermission("tweakinn."+(sub.equals("list")?"list":"admin"))){msg(s,"denied");return true;}
        if(sub.equals("reload")){
            if(read()){hooks=new Hooks(this);msg(s,"reload");s.sendMessage(status());}else msg(s,"error");
        }else if(sub.equals("status"))s.sendMessage(status());
        else if(sub.equals("list")){
            s.sendMessage(status());
            for(var f:Feature.values()){
                String reason=reason(f);
                if(reason==null && s instanceof Player p && !use(f,p))reason="当前不可用";
                s.sendMessage(Component.text((reason==null?"✓ ":"· ")+f.title+"  "+f.key+(reason==null?"":"  "+reason),
                    reason==null?NamedTextColor.GREEN:NamedTextColor.GRAY));
            }
        }else return false;
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender s, Command c,String label,String[] a){
        if(a.length!=1)return List.of();
        return (s.hasPermission("tweakinn.admin")?List.of("list","status","reload"):List.of("list")).stream()
          .filter(x->x.startsWith(a[0].toLowerCase(Locale.ROOT))).toList();
    }
}
