package cn.noblecraft.tweaks;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import static cn.noblecraft.tweaks.Feature.*;

final class Animals implements Listener {
    private final TweakinN n;
    private final Map<UUID,Chicken> riding=new HashMap<>();
    private final Map<Entity,Integer> last=new WeakHashMap<>();
    private final NamespacedKey hidden;
    Animals(TweakinN n){this.n=n;hidden=new NamespacedKey(n,"hidden");}
    private boolean ready(Entity a,Feature f,int ticks){
        return !last.containsKey(a)||Bukkit.getCurrentTick()-last.get(a)>=n.integer(f,"cooldown-ticks",ticks,1,1200);
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void interact(PlayerInteractEntityEvent e){
        if(e.getHand()!=EquipmentSlot.HAND||e instanceof PlayerInteractAtEntityEvent)return;
        var p=e.getPlayer();var a=e.getRightClicked();var i=p.getInventory().getItemInMainHand();
        if(a.hasMetadata("NPC")||!a.isValid()||!n.plain(i))return;
        var mat=i.getType();
        if(a instanceof Chicken c && mat==Material.SHEARS && c.isAdult() && n.use(CHICKEN_SHEARING,p)){
            if(!n.hooks.allow(p,a.getLocation())||!ready(a,CHICKEN_SHEARING,60))return;
            e.setCancelled(true);
            double hp=c.getHealth();
            c.damage(n.num(CHICKEN_SHEARING,"damage",1,0.5,4),p);
            if(c.getHealth()>=hp)return;
            last.put(a,Bukkit.getCurrentTick());n.wear(p);
            c.getWorld().dropItemNaturally(c.getLocation(),new ItemStack(Material.FEATHER));
            c.getWorld().playSound(c.getLocation(),Sound.ENTITY_SHEEP_SHEAR,1,1);
        }else if(a instanceof Chicken c && i.isEmpty() && !p.isSneaking() && n.use(GRAB_CHICKEN,p)){
            if(c.isInsideVehicle()||c.isLeashed()||!c.isEmpty()||!p.isEmpty()||p.isInsideVehicle()||!n.hooks.allow(p,c.getLocation()))return;
            e.setCancelled(true);
            if(!p.addPassenger(c))return;
            riding.put(p.getUniqueId(),c);n.msg(p,"release");
            new BukkitRunnable(){
                public void run(){
                    if(!p.isOnline()||!c.isValid()||c.getVehicle()!=p||riding.get(p.getUniqueId())!=c
                        ||p.isSneaking()||p.isGliding()||!n.use(GRAB_CHICKEN,p)){
                        if(riding.get(p.getUniqueId())==c)off(p);
                        cancel();return;
                    }
                    var v=p.getVelocity();double limit=-n.num(GRAB_CHICKEN,"descent-limit",0.16,0.08,0.5);
                    if(v.getY()<limit&&!p.isFlying()&&!p.isInWater()){
                        p.setVelocity(v.setY(limit)); p.setFallDistance(0);
                    }
                }
            }.runTaskTimer(n,1,1);
        }else if(a instanceof ItemFrame f && mat==Material.SHEARS && !f.getItem().isEmpty()
             && !f.isFixed() && n.use(SHEAR_ITEM_FRAME,p)&&n.hooks.allow(p,f.getLocation())){
            var data=f.getPersistentDataContainer();
            if(!f.isVisible()&&!data.has(hidden))return;
            e.setCancelled(true);
            if(f.isVisible())data.set(hidden,PersistentDataType.BYTE,(byte)1);else data.remove(hidden);
            f.setVisible(!f.isVisible()); n.wear(p);n.msg(p,"frame");
        }else if(a instanceof Tameable pet && (pet instanceof Wolf||pet instanceof Cat) && pet.isTamed()
             && p.equals(pet.getOwner())&&p.isSneaking()&&i.isEmpty()&&n.use(PAT_DOGS,p)){
            e.setCancelled(true);if(!ready(a,PAT_DOGS,12))return;
            last.put(a,Bukkit.getCurrentTick());
            a.getWorld().spawnParticle(Particle.HEART,a.getLocation().add(0,a.getHeight(),0),3,0.18,0.12,0.18);
            a.getWorld().playSound(a.getLocation(),a instanceof Wolf?Sound.ENTITY_WOLF_PANT:Sound.ENTITY_CAT_PURR,0.6f,1);
        }else if(a instanceof org.bukkit.entity.Animals mob && (mat==Material.NAME_TAG||mat==Material.POISONOUS_POTATO)){
            if(mob instanceof Tameable t&&t.isTamed()&&!p.equals(t.getOwner()))return;
            if(!n.hooks.allow(p,a.getLocation()))return;
            if(mat==Material.POISONOUS_POTATO&&!mob.isAdult()&&!mob.getAgeLock()&&n.use(POISON_POTATO_USAGE,p)){
                e.setCancelled(true);mob.setAgeLock(true);n.take(p,i);n.msg(p,"baby");
            }else if(mat==Material.NAME_TAG && i.getItemMeta().hasDisplayName()&&n.use(SILENCE_MOBS,p)){
                String tag=PlainTextComponentSerializer.plainText().serialize(i.getItemMeta().displayName()).trim().toLowerCase(Locale.ROOT);
                if(!Set.of("silence","slience","unsilence","unslience").contains(tag))return;
                boolean silent=!tag.startsWith("un");e.setCancelled(true);
                if(mob.isSilent()==silent)return;
                mob.setSilent(silent);if(n.flag(SILENCE_MOBS,"consume-tag"))n.take(p,i);
                n.msg(p,silent?"silent":"audible");
            }
        }
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void explode(EntityExplodeEvent e){
        if(!(e.getEntity() instanceof Creeper)||!n.active(CONFETTI_CREEPERS,e.getLocation().getWorld())
          ||ThreadLocalRandom.current().nextDouble()>=n.num(CONFETTI_CREEPERS,"chance",0.1,0,1))return;
        var l=e.getLocation();var w=l.getWorld();
        w.spawnParticle(Particle.FIREWORK,l,80,0.3,0.3,0.3,0.22);
        for(Color c:List.of(Color.AQUA,Color.FUCHSIA,Color.YELLOW))
            w.spawnParticle(Particle.DUST,l,22,1,1,1,0,new Particle.DustOptions(c,1.4f));
        w.playSound(l,Sound.ENTITY_FIREWORK_ROCKET_BLAST,1,1.2f);
    }
    private void off(Player p){
        Chicken c=riding.remove(p.getUniqueId());if(c!=null&&c.getVehicle()==p)p.removePassenger(c);
    }
    @EventHandler public void quit(PlayerQuitEvent e){off(e.getPlayer());}
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void tp(PlayerTeleportEvent e){off(e.getPlayer());}
    @EventHandler public void disable(PluginDisableEvent e){if(e.getPlugin()==n)Bukkit.getOnlinePlayers().forEach(this::off);}
}
