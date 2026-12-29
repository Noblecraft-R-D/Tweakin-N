package cn.noblecraft.tweaks;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.data.Levelled;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.scheduler.BukkitRunnable;
import static cn.noblecraft.tweaks.Feature.*;

final class Motion implements Listener {
    private final TweakinN n;
    private final Set<UUID> down=new HashSet<>();
    private final Map<UUID,Integer> last=new HashMap<>();
    Motion(TweakinN n){this.n=n;}
    @EventHandler public void leave(PlayerQuitEvent e){
        UUID id=e.getPlayer().getUniqueId();down.remove(id);last.remove(id);
    }
    @EventHandler(priority=EventPriority.MONITOR)
    public void jump(PlayerInputEvent e){
        var p=e.getPlayer();var id=p.getUniqueId();
        if(!e.getInput().isJump()){down.remove(id);return;}
        if(!down.add(id)||!(p.getVehicle() instanceof Boat boat)||!n.use(JUMPY_BOATS,p))return;
        if(boat.getPassengers().isEmpty()||!boat.getPassengers().getFirst().equals(p)
            ||!Rules.canJump(boat.getStatus(),boat.isOnGround()))return;
        int now=Bukkit.getCurrentTick();
        if(last.containsKey(id)&&now-last.get(id)<n.integer(JUMPY_BOATS,"cooldown-ticks",15,1,200))return;
        last.put(id,now);boat.setVelocity(boat.getVelocity().setY(n.num(JUMPY_BOATS,"jump-modifier",0.32,0.1,1)));
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void drop(PlayerDropItemEvent e){
        var p=e.getPlayer();var entity=e.getItemDrop();var original=entity.getItemStack().clone();
        String mat=Rules.convert(original.getType().name());
        if(mat==null)return;
        var feature=mat.equals("MUD")?CAULDRON_MUD:CAULDRON_CONCRETE;
        if(!n.use(feature,p)||original.hasItemMeta())return;
        var out=Material.getMaterial(mat);if(out==null)return;
        new BukkitRunnable(){
            int age=0;
            public void run(){
                if(e.isCancelled()||++age>100||!entity.isValid()||!p.isOnline()||entity.getWorld()!=p.getWorld()
                  ||!original.isSimilar(entity.getItemStack())){cancel();return;}
                var l=entity.getLocation();var b=l.getBlock();
                if(b.getType()!=Material.WATER_CAULDRON)return;
                var level=(Levelled)b.getBlockData();
                if(level.getLevel()!=level.getMaximumLevel()||l.getY()-b.getY()>0.94)return;
                cancel();
                if(!n.use(feature,p)||!n.hooks.block(p,b))return;
                var current=entity.getItemStack();
                entity.setItemStack(new org.bukkit.inventory.ItemStack(out,current.getAmount()));
                l.getWorld().playSound(l,Sound.BLOCK_POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,1,1);
                l.getWorld().spawnParticle(Particle.SPLASH,l,12,0.2,0.1,0.2);
            }
        }.runTaskTimer(n,1,1);
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void launch(ProjectileLaunchEvent e){
        if(!(e.getEntity() instanceof Trident t)||!(t.getShooter() instanceof Player p)||!n.use(STORM_CHANNELING,p))return;
        var w=t.getWorld();var f=STORM_CHANNELING;
        if(w.getEnvironment()!=World.Environment.NORMAL||w.isThundering()||t.getVelocity().getY()<=0
          ||!Rules.inBand(p.getLocation().getY(),n.integer(f,"launch-min",310,-512,1000),n.integer(f,"launch-max",320,-512,1000))
          ||!t.getItemStack().containsEnchantment(Enchantment.CHANNELING)||!n.plain(t.getItemStack()))return;
        new BukkitRunnable(){
            int ticks=0;double peak=t.getY();
            public void run(){
                if(e.isCancelled()||++ticks>120||!t.isValid()||!p.isOnline()||t.isInBlock()||t.hasDealtDamage()
                   ||t.getWorld()!=w||w!=p.getWorld()||w.isThundering()){cancel();return;}
                peak=Math.max(peak,t.getY());
                if(t.getVelocity().getY()>0)return;
                cancel();
                if(!Rules.inBand(peak,n.integer(f,"apex-min",350,-512,1500),n.integer(f,"apex-max",365,-512,1500))
                   ||!n.use(f,p)||!n.hooks.allow(p,p.getLocation()))return;
                var item=t.getItemStack().clone();
                if(!(item.getItemMeta() instanceof Damageable meta))return;
                int cost=n.integer(f,"damage",5,1,100);
                boolean charge=p.getGameMode()!=GameMode.CREATIVE&&!meta.isUnbreakable();
                if(charge&&meta.getDamage()+cost>=(meta.hasMaxDamage()?meta.getMaxDamage():item.getType().getMaxDurability()))return;
                w.setStorm(true);if(!w.hasStorm())return;
                w.setThundering(true);if(!w.isThundering())return;
                int length=n.integer(f,"duration-ticks",6000,200,72000);
                w.setThunderDuration(length);w.setWeatherDuration(length);
                if(charge){meta.setDamage(meta.getDamage()+cost);item.setItemMeta(meta);t.setItemStack(item);}
                n.msg(p,"storm");
            }
        }.runTaskTimer(n,1,1);
    }
}
