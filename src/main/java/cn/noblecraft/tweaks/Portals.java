package cn.noblecraft.tweaks;

import java.util.*;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Orientable;

import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.PortalCreateEvent;
import org.bukkit.inventory.EquipmentSlot;
import static cn.noblecraft.tweaks.Feature.CUSTOM_SHAPED_PORTALS;
import static cn.noblecraft.tweaks.Shape.Cell.*;

final class Portals implements Listener {
    private final TweakinN n;
    private final Feature f=CUSTOM_SHAPED_PORTALS;
    Portals(TweakinN n){this.n=n;}
    private Block at(Block origin,Axis a,Shape.Point pt){
        int y=origin.getY()+pt.y(),x=origin.getX()+(a==Axis.X?pt.x():0),z=origin.getZ()+(a==Axis.Z?pt.x():0);
        World w=origin.getWorld();
        if(y<w.getMinHeight()||y>=w.getMaxHeight()||!w.isChunkLoaded(x>>4,z>>4))return null;
        return w.getBlockAt(x,y,z);
    }
    private Set<Shape.Point> scan(Block start,Axis a,boolean lit){
        return Shape.flood(pt->{
            Block b=at(start,a,pt);if(b==null)return INVALID;
            if(b.getType()==Material.OBSIDIAN)return FRAME;
            if(lit)return b.getType()==Material.NETHER_PORTAL&&((Orientable)b.getBlockData()).getAxis()==a?INSIDE:INVALID;
            return b.isEmpty()?INSIDE:INVALID;
        },n.integer(f,"max-width",20,1,32),n.integer(f,"max-height",40,2,48),n.integer(f,"max-area",256,2,640));
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void light(PlayerInteractEvent e){
        var p=e.getPlayer();Block hit=e.getClickedBlock();
        if(e.getHand()!=EquipmentSlot.HAND||e.getAction()!=Action.RIGHT_CLICK_BLOCK||e.useInteractedBlock()==Event.Result.DENY
          ||e.useItemInHand()==Event.Result.DENY||!p.isSneaking()||hit==null||hit.getType()!=Material.OBSIDIAN||!n.use(f,p))return;
        var held=p.getInventory().getItemInMainHand();var w=p.getWorld();
        if(held.getType()!=Material.FLINT_AND_STEEL||!n.plain(held)||!n.hooks.block(p,hit)
          ||(w.getEnvironment()!=World.Environment.NORMAL&&w.getEnvironment()!=World.Environment.NETHER))return;
        Block start=hit.getRelative(e.getBlockFace());
        if(!start.isEmpty())return;
        for(Axis axis:List.of(Axis.X,Axis.Z)){
            Set<Shape.Point> cells=scan(start,axis,false);
            if(cells.isEmpty())continue;
            e.setCancelled(true);
            var data=(Orientable)Material.NETHER_PORTAL.createBlockData();data.setAxis(axis);
            var targets=new ArrayList<BlockState>();var eventStates=new ArrayList<BlockState>();
            for(var cell:cells){
                Block b=at(start,axis,cell);
                if(b==null||!n.hooks.block(p,b)){n.msg(p,"blocked");return;}
                targets.add(b.getState());
                var proposed=b.getState();proposed.setBlockData(data);eventStates.add(proposed);
            }
            if(!new BlockIgniteEvent(start,BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL,p).callEvent())return;
            if(!new PortalCreateEvent(eventStates,w,p,PortalCreateEvent.CreateReason.FIRE).callEvent())return;
            if(eventStates.size()!=targets.size()||!cells.equals(scan(start,axis,false)))return;
            for(int k=0;k<targets.size();k++){
                if(!eventStates.get(k).getBlock().equals(targets.get(k).getBlock())||
                   !eventStates.get(k).getBlockData().equals(data))return;
            }
            int changed=0;
            try{
                for(var old:targets){old.getBlock().setBlockData(data,false);changed++;}
            }catch(RuntimeException failure){
                for(int k=0;k<changed;k++)targets.get(k).update(true,false);
                throw failure;
            }
            for(var old:targets)n.hooks.record(p,old,old.getBlock());
            n.wear(p);n.msg(p,"portal");w.playSound(start.getLocation(),Sound.ITEM_FLINTANDSTEEL_USE,1,1);return;
        }
    }
    // Preserve closed, non-vanilla frames. A breach or invalid block restores normal physics.
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void physics(BlockPhysicsEvent e){
        var b=e.getBlock();
        if(b.getType()!=Material.NETHER_PORTAL||!n.active(f,b.getWorld()))return;
        Axis axis=((Orientable)b.getBlockData()).getAxis();
        var cells=scan(b,axis,true);
        if(cells.isEmpty())return;
        var xs=cells.stream().mapToInt(Shape.Point::x).summaryStatistics();
        var ys=cells.stream().mapToInt(Shape.Point::y).summaryStatistics();
        int width=xs.getMax()-xs.getMin()+1,height=ys.getMax()-ys.getMin()+1;
        if(width*height!=cells.size()||width<2||height<3||width>21||height>21)e.setCancelled(true);
    }
}
