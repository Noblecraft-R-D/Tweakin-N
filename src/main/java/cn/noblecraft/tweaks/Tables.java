package cn.noblecraft.tweaks;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.persistence.*;
import static cn.noblecraft.tweaks.Feature.LAPIS_IN_TABLE;

// Private, exclusive sessions. Keep the recovery path registered when storage is disabled.
final class Tables implements Listener {
    private final TweakinN n;
    private final NamespacedKey owner,primary,lapis;
    private final Map<Block,UUID> locks=new HashMap<>();
    private final Map<UUID,Session> sessions=new HashMap<>();
    private record Session(Block block,EnchantingInventory inv,boolean save){}
    Tables(TweakinN n){
        this.n=n;owner=new NamespacedKey(n,"stored_by");
        primary=new NamespacedKey(n,"stored_item");lapis=new NamespacedKey(n,"stored_lapis");
    }
    private boolean contains(PersistentDataContainer data){return data.has(owner)||data.has(primary)||data.has(lapis);}
    private boolean reserved(Block b){
        return locks.containsKey(b)||(b.getType()==Material.ENCHANTING_TABLE&&b.getState() instanceof EnchantingTable t&&contains(t.getPersistentDataContainer()));
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void open(InventoryOpenEvent e){
        if(!(e.getInventory() instanceof EnchantingInventory inv)||!(e.getPlayer() instanceof Player p))return;
        var loc=inv.getLocation();
        if(loc==null||!(loc.getBlock().getState() instanceof EnchantingTable t))return;
        var b=loc.getBlock();var data=t.getPersistentDataContainer();var id=p.getUniqueId();
        boolean stored=contains(data),save=n.use(LAPIS_IN_TABLE,p);
        boolean mine=id.toString().equals(data.get(owner,PersistentDataType.STRING));
        boolean recover=stored&&!mine&&p.isSneaking()&&p.hasPermission("tweakinn.admin");
        if(locks.containsKey(b)||sessions.containsKey(id)||(stored&&!mine&&!recover)){
            e.setCancelled(true);n.msg(p,"locked");return;
        }
        if(!stored&&!save)return;
        if(!n.hooks.block(p,b)||p.getGameMode()==GameMode.SPECTATOR||!inv.isEmpty()){
            if(stored){e.setCancelled(true);n.msg(p,"blocked");}return;
        }
        locks.put(b,id);
        // A later listener can still cancel the open. Do not withdraw until the view exists.
        n.tick(()->{
            boolean keep=false;
            try{
                if(e.isCancelled()||!p.isOnline()||!inv.equals(p.getOpenInventory().getTopInventory())
                  ||!id.equals(locks.get(b))||!(b.getState() instanceof EnchantingTable current))return;
                var d=current.getPersistentDataContainer();
                if(contains(d)){
                    if(!inv.isEmpty()||(!id.toString().equals(d.get(owner,PersistentDataType.STRING))
                      &&!recover)){p.closeInventory();return;}
                    ItemStack item=read(d,primary),blue=read(d,lapis);
                    if(blue!=null&&blue.getType()!=Material.LAPIS_LAZULI)throw new IllegalStateException("青金石槽数据错误");
                    d.remove(owner);d.remove(primary);d.remove(lapis);
                    if(!current.update(false,false)){p.closeInventory();return;}
                    try{inv.setContents(new ItemStack[]{item,blue});}
                    catch(RuntimeException failure){
                        inv.clear();t.update(false,false);throw failure;
                    }
                    if(recover)n.getLogger().info("管理员取回附魔台存物 "+id+" "+loc);
                    if(!save||recover)n.msg(p,"recovered");
                }
                sessions.put(id,new Session(b,inv,save&&!recover));keep=true;
            }catch(RuntimeException ex){
                n.getLogger().severe("附魔台取回失败 "+b.getLocation()+" "+ex);p.closeInventory();
            }finally{if(!keep)locks.remove(b,id);}
        });
    }
    private ItemStack read(PersistentDataContainer d,NamespacedKey k){
        if(!d.has(k))return null;
        return ItemStack.deserializeBytes(Objects.requireNonNull(d.get(k,PersistentDataType.BYTE_ARRAY)));
    }
    private void store(PersistentDataContainer d,NamespacedKey k,ItemStack i){
        if(i!=null&&!i.isEmpty())d.set(k,PersistentDataType.BYTE_ARRAY,i.serializeAsBytes());
    }
    @EventHandler(priority=EventPriority.HIGHEST)
    public void close(InventoryCloseEvent e){
        if(!(e.getPlayer() instanceof Player p))return;
        UUID id=p.getUniqueId();Session s=sessions.get(id);
        if(s==null||!s.inv.equals(e.getInventory()))return;
        sessions.remove(id);
        try{
            if(!s.save||!n.use(LAPIS_IN_TABLE,p)||s.inv.isEmpty()||!s.block.getWorld().isChunkLoaded(s.block.getX()>>4,s.block.getZ()>>4)
              ||!(s.block.getState() instanceof EnchantingTable t)||!n.hooks.block(p,s.block))return;
            var d=t.getPersistentDataContainer();
            if(contains(d))return;
            var item=s.inv.getItem();var blue=s.inv.getSecondary();
            if(blue!=null&&!blue.isEmpty()&&blue.getType()!=Material.LAPIS_LAZULI)return;
            store(d,primary,item);store(d,lapis,blue);
            if(!contains(d))return;
            d.set(owner,PersistentDataType.STRING,id.toString());
            if(t.update(false,false)){s.inv.clear();n.msg(p,"saved");}
        }catch(RuntimeException ex){n.getLogger().severe("附魔台存储失败 "+ex);}
        finally{locks.remove(s.block,id);}
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void breakTable(BlockBreakEvent e){
        if(reserved(e.getBlock())){e.setCancelled(true);n.msg(e.getPlayer(),"locked");}
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void explode(EntityExplodeEvent e){e.blockList().removeIf(this::reserved);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void explode(BlockExplodeEvent e){e.blockList().removeIf(this::reserved);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void change(EntityChangeBlockEvent e){if(reserved(e.getBlock()))e.setCancelled(true);}
}
