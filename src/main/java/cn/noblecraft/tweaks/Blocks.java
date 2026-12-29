package cn.noblecraft.tweaks;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import static cn.noblecraft.tweaks.Feature.*;

final class Blocks implements Listener {
    private final TweakinN n;
    private final Set<UUID> breaking=new HashSet<>();
    Blocks(TweakinN n){this.n=n;}

    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void interact(PlayerInteractEvent e){
        if(e.getAction()!=Action.RIGHT_CLICK_BLOCK||e.getHand()!=EquipmentSlot.HAND||e.useInteractedBlock()==Event.Result.DENY
           ||e.useItemInHand()==Event.Result.DENY)return;
        var p=e.getPlayer();var b=e.getClickedBlock();if(b==null)return;
        var i=p.getInventory().getItemInMainHand();var mat=i.getType();var type=b.getType();
        if(mat==Material.IRON_BLOCK&&(type==Material.CHIPPED_ANVIL||type==Material.DAMAGED_ANVIL)
          &&n.use(ANVIL_REPAIR,p)&&n.plain(i)&&n.hooks.block(p,b)){
            e.setCancelled(true);
            BlockState old=b.getState();
            Directional data=(Directional)(type==Material.CHIPPED_ANVIL?Material.ANVIL:Material.CHIPPED_ANVIL).createBlockData();
            data.setFacing(((Directional)b.getBlockData()).getFacing());
            b.setBlockData(data,false);n.take(p,i);n.hooks.record(p,old,b);
            b.getWorld().playSound(b.getLocation(),Sound.BLOCK_ANVIL_USE,0.7f,1.25f);
        }else if(mat==Material.LADDER&&type==Material.LADDER&&!p.isSneaking()&&n.use(BETTER_LADDER,p)&&n.plain(i)){
            extend(e,p,b,i);
        }else if(type==Material.NOTE_BLOCK && n.use(NOTEBLOCK_MOB_SOUNDS,p)){
            String sound=switch(b.getRelative(BlockFace.UP).getType()){
                case CREEPER_HEAD,CREEPER_WALL_HEAD -> "entity.creeper.primed";
                case PIGLIN_HEAD,PIGLIN_WALL_HEAD -> "entity.piglin.ambient";
                case SKELETON_SKULL,SKELETON_WALL_SKULL -> "entity.skeleton.ambient";
                case WITHER_SKELETON_SKULL,WITHER_SKELETON_WALL_SKULL -> "entity.wither_skeleton.ambient";
                case ZOMBIE_HEAD,ZOMBIE_WALL_HEAD -> "entity.zombie.ambient";
                case DRAGON_HEAD,DRAGON_WALL_HEAD -> "entity.ender_dragon.growl";
                default -> null;
            };
            if(sound==null||p.isSneaking()||!n.hooks.block(p,b))return;
            e.setCancelled(true);b.getWorld().playSound(b.getLocation(),sound,SoundCategory.RECORDS,1,1);
        }else if(i.isEmpty() && !p.isSneaking() && Tag.ALL_SIGNS.isTagged(type)&&n.use(BETTER_SIGN_EDIT,p)
              && b.getState() instanceof Sign s&&!s.isWaxed()&&n.hooks.block(p,b)){
            // Keep other editors' locks, never un-wax a sign.
            if(s.getAllowedEditorUniqueId()!=null&&!p.getUniqueId().equals(s.getAllowedEditorUniqueId()))return;
            e.setCancelled(true);p.openSign(s,s.getInteractableSideFor(p));
        }
    }
    private void extend(PlayerInteractEvent e,Player p,Block top,ItemStack i){
        Block b=top;
        int depth=n.integer(BETTER_LADDER,"max-depth",64,1,128);
        if(!n.hooks.block(p,b))return;
        for(int k=0;k<depth && b.getY()>b.getWorld().getMinHeight();k++){
            b=b.getRelative(BlockFace.DOWN);
            if(b.getType()==Material.LADDER)continue;
            if(!b.isEmpty()||!n.hooks.block(p,b))return;
            var data=(org.bukkit.block.data.type.Ladder)top.getBlockData();data.setWaterlogged(false);
            if(!data.isSupported(b))return;
            e.setCancelled(true);
            var old=b.getState();b.setBlockData(data,false);
            boolean done=false;
            try{
                var place=new BlockPlaceEvent(b,old,b.getRelative(data.getFacing().getOppositeFace()),i,p,true,EquipmentSlot.HAND);
                if(!place.callEvent()||!place.canBuild()||!b.getBlockData().equals(data))return;
                n.take(p,i);done=true;
                b.getWorld().playSound(b.getLocation(),Sound.BLOCK_LADDER_PLACE,1,1);
            }finally{if(!done&&b.getBlockData().equals(data))old.update(true,false);}
            return;
        }
    }
    private boolean plant(Material t){
        return t==Material.SHORT_GRASS||t==Material.TALL_GRASS||t==Material.FERN||t==Material.LARGE_FERN||Tag.CROPS.isTagged(t);
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void harvest(BlockBreakEvent e){
        var p=e.getPlayer();var b=e.getBlock();var id=p.getUniqueId();
        if(breaking.contains(id)||!p.isSneaking()||!plant(b.getType())||!n.use(HOE_HARVESTING,p))return;
        var tool=p.getInventory().getItemInMainHand();var kind=tool.getType();
        if(!Tag.ITEMS_HOES.isTagged(kind)||!n.plain(tool)||!n.hooks.block(p,b))return;
        int r=(kind==Material.DIAMOND_HOE||kind==Material.NETHERITE_HOE)
          ?n.integer(HOE_HARVESTING,"premium-radius",2,1,3):n.integer(HOE_HARVESTING,"radius",1,1,3);
        n.tick(()->{
            if(e.isCancelled()||!p.isOnline()||p.getWorld()!=b.getWorld()||!b.getWorld().isChunkLoaded(b.getX()>>4,b.getZ()>>4)||
               b.getLocation().distanceSquared(p.getLocation())>81||plant(b.getType())||!n.use(HOE_HARVESTING,p)||!breaking.add(id))return;
            try{
                for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                    if(x==0&&z==0||!b.getWorld().isChunkLoaded((b.getX()+x)>>4,(b.getZ()+z)>>4))continue;
                    var hand=p.getInventory().getItemInMainHand();
                    if(hand.getType()!=kind||!n.plain(hand))return;
                    var other=b.getRelative(x,0,z);
                    if(plant(other.getType())&&n.hooks.block(p,other))p.breakBlock(other);
                }
            }finally{breaking.remove(id);}
        });
    }
    @EventHandler public void close(InventoryCloseEvent e){
        if(!(e.getInventory() instanceof LecternInventory inv)||!(e.getPlayer() instanceof Player p)
          ||!n.use(LECTERN_PAGE_RESET,p)||inv.getHolder()==null)return;
        Block b=inv.getHolder().getBlock();
        n.tick(()->{
            if(b.getWorld().isChunkLoaded(b.getX()>>4,b.getZ()>>4)&&b.getState() instanceof Lectern l
                &&l.getInventory().getViewers().isEmpty()&&l.getPage()!=0&&n.active(LECTERN_PAGE_RESET,b.getWorld())){
                l.setPage(0);l.update(false,false);
            }
        });
    }
}
