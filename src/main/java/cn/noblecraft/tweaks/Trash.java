package cn.noblecraft.tweaks;

import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import static cn.noblecraft.tweaks.Feature.LAVA_BUCKET_TRASH_CAN;

final class Trash implements Listener {
    private final TweakinN n;
    Trash(TweakinN n){this.n=n;}
    record Pending(int slot,int tick,ItemStack stack){}
    private final Map<UUID,Pending> confirmations=new HashMap<>();
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void click(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player p))return;
        var id=p.getUniqueId();var prior=confirmations.remove(id);
        if(e.getClick()!=ClickType.RIGHT||e.getClickedInventory()!=p.getInventory()
          ||e.getView().getType()!=InventoryType.CRAFTING||p.getGameMode()!=GameMode.SURVIVAL
          ||e.getCurrentItem()==null||e.getCurrentItem().getType()!=Material.LAVA_BUCKET||!n.plain(e.getCurrentItem())
          ||!n.use(LAVA_BUCKET_TRASH_CAN,p))return;
        var stack=e.getCursor();if(stack==null||stack.isEmpty())return;
        e.setCancelled(true);int now=Bukkit.getCurrentTick();
        if(prior==null||!Rules.confirm(e.getRawSlot(),prior.slot,now-prior.tick,
               n.integer(LAVA_BUCKET_TRASH_CAN,"confirm-ticks",60,10,200),prior.stack.equals(stack))){
            confirmations.put(id,new Pending(e.getRawSlot(),now,stack.clone()));n.msg(p,"trash");return;
        }
        var deleted=stack.clone();
        e.getView().setCursor(null);
        p.playSound(p.getLocation(),Sound.BLOCK_LAVA_EXTINGUISH,0.7f,1);
        n.msg(p,"deleted");
        n.getLogger().info("主动销毁 "+id+" "+deleted.getType()+" x"+deleted.getAmount());
    }
    @EventHandler public void close(InventoryCloseEvent e){confirmations.remove(e.getPlayer().getUniqueId());}
    @EventHandler public void quit(PlayerQuitEvent e){confirmations.remove(e.getPlayer().getUniqueId());}
}
