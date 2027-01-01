package lab;
import com.github.sachin.tweakin.Language;
import com.github.sachin.tweakin.gui.PagedGuiHolder;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.util.Vector;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.*;
import net.minecraft.server.network.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.minecraft.core.*;
import io.netty.channel.*;
import io.netty.channel.embedded.EmbeddedChannel;

import com.github.sachin.tweakin.Tweakin;
public class Lab extends JavaPlugin implements Listener{
    World w; ServerLevel level; ServerPlayer sp; Player p;
    final int X=104,Y=80,Z=104;
    Map<String,Integer> packets=new HashMap<>();
    final List<ClientboundSetPlayerInventoryPacket> bucketUpdates = new ArrayList<>();
    List<Entity> mobs=new ArrayList<>();
    boolean boatPacket=false;
    Item traveler;boolean travel;boolean second;
    @EventHandler(priority=EventPriority.MONITOR)public void traveled(EntityPortalEvent e){if(e.getEntity()==traveler){travel=true;log("portal event "+e.getTo());}}
    class Local extends Connection {
        Local(){super(PacketFlow.SERVERBOUND);channel=new EmbeddedChannel();address=new java.net.InetSocketAddress("127.0.0.1",25589);}
        @Override public void send(Packet<?> v, ChannelFutureListener l,boolean flush){count(v);}
        @Override public void send(Packet<?> v,ChannelFutureListener l){count(v);}
        @Override public void send(Packet<?> v){count(v);}
        void count(Packet<?> v){
            if (v instanceof ClientboundSetPlayerInventoryPacket update
                    && update.contents().is(net.minecraft.world.item.Items.WATER_BUCKET)) bucketUpdates.add(update);
            if(v instanceof ClientboundBundlePacket bundle)for(var part:bundle.subPackets())count(part);
            if(boat!=null && v instanceof ClientboundSetEntityMotionPacket m && m.id()==boat.getEntityId() && m.movement().y()>.2)boatPacket=true;
            packets.merge(v.getClass().getSimpleName(),1,Integer::sum);}
        @Override public boolean isConnected(){return true;}
    }
    int count(String key){return packets.getOrDefault("Clientbound"+key+"Packet",0);}
    void log(String msg){getLogger().info("TWNQA "+msg);}
    void ok(boolean c,String why){if(!c)throw new AssertionError(why);}
    int time=0;
    void step(int delay,String name,Runnable action){
        time+=delay;
        Bukkit.getScheduler().runTaskLater(this,()->{
            try{action.run();log("PASS "+name);}catch(Throwable x){log("FAIL "+name+" "+x);x.printStackTrace();}
        },time);
    }
    Block at(int x,int y,int z){return w.getBlockAt(X+x,Y+y,Z+z);}
    Block set(int x,int y,int z,Material m){var b=at(x,y,z);b.setType(m,false);return b;}
    Location loc(int x,int y,int z){return at(x,y,z).getLocation().add(.5,0,.5);}
    void stand(int x,int y,int z){
        if(p.isInsideVehicle())p.leaveVehicle();
        p.closeInventory();sp.setShiftKeyDown(false);
        sp.snapTo(X+x+.5,Y+y,Z+z+.5,0,0);sp.setDeltaMovement(Vec3.ZERO);
        p.setFallDistance(0);p.setGravity(false);p.setInvulnerable(true);
    }
    void hand(Material material){p.getInventory().setItemInMainHand(new ItemStack(material));}
    ItemStack held(){return p.getInventory().getItemInMainHand();}
    void touch(Entity target){new PlayerInteractEntityEvent(p,target,EquipmentSlot.HAND).callEvent();}
    void click(Block b,BlockFace face){
        var pos=new BlockPos(b.getX(),b.getY(),b.getZ());
        var direction=net.minecraft.core.Direction.valueOf(face.name());
        var hit=new BlockHitResult(Vec3.atCenterOf(pos).relative(direction,.5),direction,pos,false);
        sp.gameMode.useItemOn(sp,level,sp.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
    }
    <T extends Entity>T spawn(Location l,Class<T> kind){
        var t=w.spawn(l,kind);mobs.add(t);if(t instanceof LivingEntity a)a.setAI(false);return t;
    }

    Tweakin plugin;
    int guiSlot;
    String first;
    boolean deny;
    int places;
    @EventHandler public void placed(BlockPlaceEvent e) {
        if(e.getPlayer()==p) {
            places++;
            if(deny)e.setCancelled(true);
        }
    }
    void press(int slot,ClickType click) {
        var view=p.getOpenInventory();
        new InventoryClickEvent(view, InventoryType.SlotType.CONTAINER,slot,click,InventoryAction.PICKUP_ALL).callEvent();
    }
    @Override public void onEnable() {
        if(Bukkit.getPort()!=25589||!"127.0.0.1".equals(Bukkit.getIp())||!new java.io.File(".noblecraft-lab").isFile())
            throw new IllegalStateException("Local lab only");
        plugin=Tweakin.getPlugin();
        Bukkit.getPluginManager().registerEvents(this,this);
        step(15,"local player",()->{
            w=Bukkit.getWorlds().getFirst();ok(w.getName().equals("lab-world"),"unexpected world");
            level=((CraftWorld)w).getHandle();
            w.getChunkAt(X>>4,Z>>4).load();
            for(int x=-2;x<=3;x++)for(int z=-2;z<=3;z++) {
                set(x,-1,z,Material.STONE);
                for(int y=0;y<=3;y++)set(x,y,z,Material.AIR);
            }
            var profile=new GameProfile(UUID.nameUUIDFromBytes("PrivateLabTester".getBytes()),"TWN_Lab");
            sp=new ServerPlayer(level.getServer(),level,profile,ClientInformation.createDefault());
            sp.connection=new ServerGamePacketListenerImpl(level.getServer(),new Local(),sp,CommonListenerCookie.createInitial(profile,false));
            sp.snapTo(X+.5,Y,Z+.5,0,0);
            level.getServer().getPlayerList().getPlayersByUUID().put(sp.getUUID(),sp);
            level.getServer().getPlayerList().getPlayers().add(sp);
            sp.moonrise$setRealPlayer(true);level.addNewPlayer(sp);
            sp.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
            p=sp.getBukkitEntity();stand(0,0,0);p.setGameMode(GameMode.SURVIVAL);
            ok(p.isOnline()&&p.isValid(),"player not active");

            p.addAttachment(this,"tweakin.command.*",true);
        });
        step(2,"57 active modules",()->{
            var tweaks=plugin.getTweakManager().getTweakList();
            ok(tweaks.size()==57&&tweaks.stream().allMatch(t->t.registered),"not all modules enabled");
        });
        step(1,"original GUI",()->{
            ok(p.performCommand("tw toggle"),"no command");
            var inv=p.getOpenInventory().getTopInventory();
            ok(inv.getSize()==54,"no menu");
            first=plugin.getTweakManager().getTweakList().getFirst().getName();
            guiSlot=-1;
            var menu=(PagedGuiHolder)inv.getHolder();
            for(int i=0;i<54;i++)if(inv.getItem(i)!=null&&menu.getTweakName(inv.getItem(i))==module(first))guiSlot=i;
            ok(guiSlot>=0,"missing first module");
            ok(inv.getItem(guiSlot).getItemMeta().getDisplayName().contains(Language.name(first)),"menu language");
            press(guiSlot,ClickType.LEFT);
            ok(!plugin.getTweakManager().getGuiMap().get(plugin.getTweakManager().getTweakFromName(first)),"toggle");
            p.closeInventory();
        });
        step(8,"GUI save and reopen",()->{
            ok(!plugin.getTweakManager().getTweakFromName(first).registered,"did not persist");
            p.performCommand("tw toggle "+first);
            ok(plugin.getTweakManager().getTweakFromName(first).registered,"enable");
            p.performCommand("twn");
            press(53,ClickType.LEFT); press(53,ClickType.LEFT);
            var inv=p.getOpenInventory().getTopInventory();
            ok(((PagedGuiHolder)inv.getHolder()).getTweakName(inv.getItem(guiSlot))==plugin.getTweakManager().getTweakList().getLast(),"page 3");
            press(guiSlot,ClickType.RIGHT);
        });
        step(8,"settings and invalid input",()->{
            ok(p.getOpenInventory().getTopInventory().getSize()!=54,"menu did not close");
            p.performCommand("tw set jumpy-boats jump-modifier 0.55");
            p.performCommand("tw set jumpy-boats jump-modifier NaN");
            p.performCommand("tw set jumpy-boats enabled false");
            ok(plugin.getConfig().getDouble("jumpy-boats.jump-modifier")==0.55,"numeric option");
            ok(plugin.getConfig().getBoolean("jumpy-boats.enabled"),"toggle changed");
        });
        step(2,"original NBT format",()->{
            var n=plugin.getNMSHandler().newItem(new ItemStack(Material.COMPASS));
            n.setBoolean("npct",true);n.setInt("npcx",-132);n.setString("npcw","world");n.setDouble("v",1.25);
            var r=plugin.getNMSHandler().newItem(ItemStack.deserializeBytes(n.getItem().serializeAsBytes()));
            ok(r.getBoolean("npct")&&r.getInt("npcx")==-132&&r.getString("npcw").equals("world")&&r.getDouble("v")==1.25,"round trip");
        });
        step(1,"feature chicken-shearing",()->{
            var c=spawn(loc(1,0,1),Chicken.class);c.setAdult();hand(Material.SHEARS);touch(c);
            ok(p.getCooldown(Material.SHEARS)>0&&((org.bukkit.inventory.meta.Damageable)held().getItemMeta()).getDamage()==1,"shears");
            c.remove();
        });
        step(2,"place cancellation",()->{
            p.getInventory().setItemInMainHand(new ItemStack(Material.STONE,3));deny=true;
            try {
                plugin.getNMSHandler().placeItem(p,at(2,0,0).getLocation(),held(),BlockFace.UP,"trowel",true);
                ok(places==1&&held().getAmount()==3&&at(2,0,0).isEmpty(),"cancel event or count "+places);
            } finally { deny=false; }
        });
        step(2,"place consumption",()->{
            var placed=plugin.getNMSHandler().placeItem(p,at(2,0,0).getLocation(),held(),BlockFace.UP,"trowel",true);
            ok(placed&&held().getAmount()==2&&at(2,0,0).getType()==Material.STONE,"placement");
        });
        step(2,"recovery map",()->{
            var map=plugin.getNMSHandler().createMap(p.getLocation(),(byte)2,true);
            ok(map.getType()==Material.FILLED_MAP&&((MapMeta)map.getItemMeta()).hasMapView(),"map");
        });

        step(1,"prepare mechanics",()->{
            stand(0,0,0);
            w.setStorm(false);w.setThundering(false);
            for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
                set(x,-1,z,Material.STONE);
                for(int y=0;y<=4;y++)set(x,y,z,Material.AIR);
            }
            p.getInventory().clear();
        });
        test("anvil-repair",()->{
            Block b=set(2,0,0,Material.DAMAGED_ANVIL);hand(Material.IRON_BLOCK);right(b);
            ok(b.getType()==Material.CHIPPED_ANVIL&&held().isEmpty(),"anvil or cost");
        });
        test("armor-right-click",()->{
            p.getInventory().setHelmet(new ItemStack(Material.IRON_HELMET));hand(Material.GOLDEN_HELMET);
            air();ok(held().getType()==Material.IRON_HELMET&&p.getInventory().getHelmet().getType()==Material.GOLDEN_HELMET,"swap");
        });
        test("better-ladder",()->{
            for(int y=0;y<=2;y++)set(2,y,1,Material.STONE);
            var b=set(2,2,0,Material.LADDER);
            var data=(org.bukkit.block.data.Directional)b.getBlockData();
            data.setFacing(BlockFace.NORTH);b.setBlockData(data,false);
            hand(Material.LADDER);right(b);
            ok(at(2,1,0).getType()==Material.LADDER&&held().isEmpty(),"extension");
        });
        test("better-sign-edit",()->{
            var b=set(1,0,0,Material.OAK_SIGN); sp.setShiftKeyDown(true);int n=count("OpenSignEditor");
            right(b);ok(count("OpenSignEditor")>n,"no editor");
            var sign=(Sign)b.getState();sign.setWaxed(true);sign.update();
            n=count("OpenSignEditor");right(b);ok(count("OpenSignEditor")==n,"waxed sign opened");
        });
        test("burn-vine-tip",()->{
            var b=set(-1,0,1,Material.VINE);hand(Material.FLINT_AND_STEEL);right(b);
            var e=new BlockSpreadEvent(at(-1,0,2),b,b.getState());e.callEvent();
            ok(e.isCancelled()&&durability()==1,"spread or damage");
            new BlockBreakEvent(b,p).callEvent();b.setType(Material.AIR,false);
        });
        test("block-always-drops",()->{
            var b=set(1,0,1,Material.ENDER_CHEST);hand(Material.DIAMOND_PICKAXE);
            int before=drops(Material.ENDER_CHEST);var e=new BlockBreakEvent(b,p);e.callEvent();
            ok(!e.isDropItems()&&drops(Material.ENDER_CHEST)==before+1,"drop count");
        });
        test("cauldron-mud",()->convert(Material.DIRT,Material.MUD));
        test("cauldron-concrete",()->convert(Material.BLUE_CONCRETE_POWDER,Material.BLUE_CONCRETE));
        test("recyclable-wax",()->{
            int n=drops(Material.HONEYCOMB);hand(Material.IRON_AXE);click(set(1,0,1,Material.WAXED_COPPER_BLOCK),BlockFace.UP);
            ok(at(1,0,1).getType()==Material.COPPER_BLOCK&&drops(Material.HONEYCOMB)==n+1,"wax return");
        });
        test("hoe-harvesting",()->{
            for(int x=1;x<=2;x++){set(x,-1,-1,Material.FARMLAND);set(x,0,-1,Material.WHEAT);}
            hand(Material.DIAMOND_HOE);sp.setShiftKeyDown(true);new BlockBreakEvent(at(1,0,-1),p).callEvent();
            ok(at(2,0,-1).isEmpty()&&durability()>=1,"adjacent crop or wear");
        });
        test("better-bone-meal",()->{
            set(2,-1,-2,Material.SAND);var b=set(2,0,-2,Material.CACTUS);
            hand(Material.BONE_MEAL);right(b);ok(at(2,1,-2).getType()==Material.CACTUS&&held().isEmpty(),"cactus growth");
        });
        step(1,"start decay",()->{
            for(int i=0;i<2;i++){var b=set(4+i,1,1,Material.OAK_LEAVES);var data=(org.bukkit.block.data.type.Leaves)b.getBlockData();
                data.setDistance(7);data.setPersistent(i==1);b.setBlockData(data,false);}
            var e=new LeavesDecayEvent(at(4,1,1));e.callEvent();ok(e.isCancelled(),"not scheduled");
        });
        step(23,"feature fast-leaf-decay",()->ok(at(4,1,1).isEmpty()&&!at(5,1,1).isEmpty(),"decay"));
        test("grab-chicken",()->{
            var c=spawn(loc(1,0,2),Chicken.class);c.setAdult();touch(c);
            var slow=org.bukkit.potion.PotionEffectType.SLOW_FALLING;
            ok(c.getVehicle()==p&&p.hasPotionEffect(slow),"chicken pickup");
            right(at(0,-1,1));ok(c.getVehicle()==null&&!p.hasPotionEffect(slow),"chicken release");c.remove();
        });
        test("pat-dogs",()->{
            var dog=spawn(loc(1,0,2),Wolf.class);dog.setOwner(p);dog.setSitting(true);sp.setShiftKeyDown(true);
            var e=new PlayerInteractEntityEvent(p,dog,EquipmentSlot.HAND);e.callEvent();
            ok(e.isCancelled(),"pat"); e=new PlayerInteractEntityEvent(p,dog,EquipmentSlot.HAND);e.callEvent();
            ok(!e.isCancelled(),"cooldown");dog.remove();
        });
        test("poison-potato-usage",()->{
            var pig=spawn(loc(1,0,2),Pig.class);pig.setBaby();hand(Material.POISONOUS_POTATO);touch(pig);
            ok(pig.getAgeLock()&&held().isEmpty(),"age lock or cost");pig.remove();
        });
        test("silence-mobs",()->{
            var cow=spawn(loc(1,0,2),Cow.class);named("Silence");touch(cow);ok(cow.isSilent(),"mute");
            named("Unsilence");touch(cow);ok(!cow.isSilent(),"unmute");cow.remove();
        });
        test("shear-name-tag",()->{
            var cow=spawn(loc(1,0,2),Cow.class);named("TestCow");interactAt(cow);cow.setCustomName("TestCow");
            hand(Material.SHEARS);sp.setShiftKeyDown(true);int n=drops(Material.NAME_TAG);
            interactAt(cow);ok(cow.getCustomName()==null&&drops(Material.NAME_TAG)>n,"name tag not returned");cow.remove();
        });
        test("shear-item-frame",()->{
            set(3,1,3,Material.STONE);var f=spawn(loc(3,1,2),ItemFrame.class);
            f.setItem(new ItemStack(Material.STICK));hand(Material.SHEARS);touch(f);ok(!f.isVisible(),"frame visible");f.remove();
        });
        test("slime-in-bucket",()->{
            var s=spawn(loc(1,0,2),Slime.class);s.setSize(1);s.setCustomName("BucketTest");hand(Material.BUCKET);touch(s);
            ok(!s.isValid()&&custom("slime-in-bucket").isSimilar(held()),"not captured");
            interact(Action.LEFT_CLICK_BLOCK,at(0,-1,2),BlockFace.UP);
            var found=w.getNearbyEntitiesByType(Slime.class,loc(0,0,2),2).stream().filter(a->"BucketTest".equals(a.getCustomName())).findFirst();
            ok(found.isPresent()&&p.getInventory().contains(Material.BUCKET),"release or name");found.get().remove();
        });
        test("confetti-creepers",()->{
            var c=spawn(loc(1,0,2),Creeper.class);var e=new ExplosionPrimeEvent(c,3f,false);e.callEvent();
            ok(e.isCancelled()&&!c.isValid(),"creeper still active");
        });
        test("snowball-knockback",()->{
            var c=spawn(loc(1,0,2),Cow.class);var ball=spawn(loc(0,1,2),Snowball.class);
            ball.setShooter(p);ball.setVelocity(new Vector(1,0,0));new ProjectileHitEvent(ball,c).callEvent();
            ok(c.getVelocity().getX()>0.3,"no knockback");ball.remove();c.remove();
        });
        test("villager-death-message",()->{
            var v=spawn(loc(1,0,2),Villager.class);int n=count("SystemChat");v.setHealth(0);
            ok(count("SystemChat")>n,"death message");
        });
        test("wandering-trader-announcement",()->{
            int n=count("SystemChat");var t=spawn(loc(2,0,2),WanderingTrader.class);
            ok(count("SystemChat")>n,"trader message");t.remove();
        });
        test("water-extinguish",()->{
            var c=spawn(loc(1,0,2),Cow.class);c.setFireTicks(100);
            var potion=spawn(loc(1,1,2),org.bukkit.entity.SplashPotion.class);
            var bottle=new ItemStack(Material.SPLASH_POTION);
            bottle.editMeta(PotionMeta.class,m->m.setBasePotionType(org.bukkit.potion.PotionType.WATER));
            potion.setItem(bottle);new PotionSplashEvent(potion,new HashMap<>()).callEvent();
            ok(c.getFireTicks()<=0,"still on fire");c.remove();potion.remove();
        });
        test("elytra-bombing",()->{
            p.getInventory().setChestplate(new ItemStack(Material.ELYTRA));p.setGliding(true);
            hand(Material.FLINT_AND_STEEL);p.getInventory().setItem(2,new ItemStack(Material.TNT));
            air();var tnt=w.getNearbyEntitiesByType(TNTPrimed.class,p.getLocation(),5);
            int n=tnt.size();tnt.forEach(Entity::remove);p.setGliding(false);
            ok(n==1&&!p.getInventory().contains(Material.TNT)&&p.hasCooldown(Material.TNT),"bomb count "+n);
        });


        test("rotation-wrench",()->{
            var b=set(1,0,2,Material.OAK_LOG);var prev=b.getBlockData();equip("rotation-wrench");right(b);
            ok(!prev.equals(b.getBlockData())&&custom("rotation-wrench").isSimilar(held()),"rotation");
        });
        test("trowel",()->{
            equip("trowel");p.getInventory().setItem(3,new ItemStack(Material.COBBLESTONE,3));
            var b=set(-2,0,0,Material.STONE);right(b);
            ok(at(-2,1,0).getType()==Material.COBBLESTONE&&p.getInventory().getItem(3).getAmount()==2&&custom("trowel").isSimilar(held()),"placement/cost");
        });
        bucketChecks();
        test("infinite-firework",()->{
            equip("infinite-firework");var b=set(0,1,2,Material.STONE);int n=rockets();right(b);
            ok(rockets()>n&&custom("infinite-firework").isSimilar(held()),"rocket or item");
            w.getNearbyEntitiesByType(Firework.class,p.getLocation(),6).forEach(Entity::remove);b.setType(Material.AIR);
        });
        test("bottled-cloud",()->{
            w.getBlockAt(X,196,Z+4).setType(Material.AIR,false);sp.snapTo(X+.5,195,Z+.5,0,0);hand(Material.GLASS_BOTTLE);air();
            var bottle=Arrays.stream(p.getInventory().getContents()).filter(Objects::nonNull).filter(it->custom("bottled-cloud").isSimilar(it)).findFirst().orElseThrow();
            p.getInventory().clear();p.getInventory().setItemInMainHand(bottle);air();
            var cloud=w.getNearbyEntitiesByType(MagmaCube.class,p.getLocation(),10);
            ok(!cloud.isEmpty()&&p.getInventory().contains(Material.GLASS_BOTTLE),"cloud creation");
            hand(Material.STONE);var cube=cloud.iterator().next();touch(cube);ok(!cube.isValid()&&held().isEmpty()&&w.getBlockAt(X,196,Z+4).getType()==Material.STONE,"cloud placement");w.getBlockAt(X,196,Z+4).setType(Material.AIR,false);
        });
        test("better-armorstands",()->{
            armor=spawn(loc(1,0,2),ArmorStand.class);ok(armor.hasArms(),"arms");
        });
        test("armorstand-wand",()->{
            equip("armorstand-wand");air();ok(top().getHolder() instanceof com.github.sachin.tweakin.modules.betterarmorstands.ASGuiHolder,"stand editor");
            p.closeInventory();armor.remove();
        });
        test("noteblock-mob-sounds",()->{
            var b=set(3,0,3,Material.NOTE_BLOCK);set(3,0,4,Material.CREEPER_WALL_HEAD);
            var event=new NotePlayEvent(b,Instrument.PIANO,new Note(5));event.callEvent();ok(event.isCancelled(),"original note not suppressed");
        });
        test("custom-shaped-portals",()->{
            for(int x=1;x<=4;x++)for(int y=0;y<=4;y++)
                set(x,y,-3,(x==1||x==4||y==0||y==4||(x==3&&y==3))?Material.CRYING_OBSIDIAN:Material.AIR);
            hand(Material.FLINT_AND_STEEL);right(at(2,0,-3));
            ok(at(2,1,-3).getType()==Material.NETHER_PORTAL&&at(3,2,-3).getType()==Material.NETHER_PORTAL,"L shape");
        });
        test("nether-portal-coords",()->{
            var b=set(2,1,-3,Material.NETHER_PORTAL);hand(Material.COMPASS);right(b);
            var tags=plugin.getNMSHandler().newItem(held());
            ok(tags.hasKey("npct")&&tags.getInt("npcx")==b.getX()/8&&tags.getInt("npcz")==b.getZ()/8,"portal target "+Bukkit.getWorlds());
            sp.setShiftKeyDown(true);air();ok(!plugin.getNMSHandler().newItem(held()).hasKey("npct"),"clear");
        });
        test("compass-work-everywhere",()->{
            var dest=new Location(Bukkit.getWorlds().stream().filter(v->v.getEnvironment()==World.Environment.NETHER).findFirst().orElseThrow(),17,80,19);
            hand(Material.COMPASS);p.addAttachment(this,"tweakin.compasstrack",true);
            new PlayerPortalEvent(p,p.getLocation(),dest,PlayerTeleportEvent.TeleportCause.NETHER_PORTAL).callEvent();
            ok(((CompassMeta)held().getItemMeta()).hasLodestone(),"nether lodestone");
        });
        test("swing-through-grass",()->{
            var grass=set(0,0,1,Material.SHORT_GRASS);var cow=spawn(loc(0,0,2),Cow.class);
            cow.setAdult();p.setRotation(0,16);hand(Material.DIAMOND_SWORD);double hp=cow.getHealth();
            interact(Action.LEFT_CLICK_BLOCK,grass,BlockFace.UP);
            ok(cow.getHealth()<hp,"attack");cow.remove();grass.setType(Material.AIR);
        });
        test("lava-bucket-trash-can",()->{
            hand(Material.LAVA_BUCKET);p.setItemOnCursor(new ItemStack(Material.DIRT,4));
            var e=new InventoryClickEvent(p.getOpenInventory(),InventoryType.SlotType.QUICKBAR,36,ClickType.RIGHT,InventoryAction.SWAP_WITH_CURSOR);
            e.callEvent();ok(e.isCancelled()&&p.getItemOnCursor().isEmpty()&&held().getType()==Material.LAVA_BUCKET,"trash");
        });
        step(1,"open table",()->{stand(0,0,0);equip("crafting-table-on-stick");press(36,ClickType.SHIFT_RIGHT);});
        step(3,"feature crafting-table-on-stick",()->{ok(top().getType()==InventoryType.WORKBENCH,"no workbench");p.closeInventory();});
        step(1,"open shulker",()->{
            stand(0,0,0);hand(Material.SHULKER_BOX);p.getInventory().setItem(12,new ItemStack(Material.SHULKER_BOX));press(36,ClickType.SHIFT_RIGHT);
        });
        step(3,"feature shulker-box-preview",()->{
            ok(top().getSize()==27,"shulker menu");top().setItem(0,new ItemStack(Material.DIAMOND,7));p.closeInventory();
            var box=(ShulkerBox)((BlockStateMeta)held().getItemMeta()).getBlockState();
            ok(box.getInventory().getItem(0).getAmount()==7&&p.getInventory().getItem(12)!=null,"save or duplicate removal");
        });
        test("lapis-in-table",()->{
            var b=set(-1,0,0,Material.ENCHANTING_TABLE);right(b);ok(top().getType()==InventoryType.ENCHANTING,"open");
            top().setItem(1,new ItemStack(Material.LAPIS_LAZULI,5));top().setItem(0,new ItemStack(Material.IRON_PICKAXE));
            p.closeInventory();ok(!p.getInventory().contains(Material.LAPIS_LAZULI),"duplicated lapis");right(b);
            ok(top().getItem(1).getAmount()==5&&top().getItem(0).getType()==Material.IRON_PICKAXE,"storage");
            top().clear();p.closeInventory();
        });
        test("lectern-page-reset",()->{
            var b=set(-1,0,1,Material.LECTERN);var l=(Lectern)b.getState();var book=new ItemStack(Material.WRITTEN_BOOK);
            book.editMeta(BookMeta.class,m->{m.setTitle("Test");m.setAuthor("Lab");m.addPage("one","two","three");});
            l.getInventory().setItem(0,book);l=(Lectern)b.getState();l.setPage(2);l.update(true);
            ok(((Lectern)b.getState()).getPage()==2,"page setup");
            click(b,BlockFace.UP);ok(top().getType()==InventoryType.LECTERN,"open");p.closeInventory();
            ok(((Lectern)b.getState()).getPage()==0,"reset");
        });
        step(1,"anvil input",()->{
            stand(0,0,0);var inv=p.openAnvil(null,true).getTopInventory();
            inv.setItem(0,new ItemStack(Material.DIAMOND_CHESTPLATE));inv.setItem(1,new ItemStack(Material.ELYTRA));
        });
        step(4,"feature armored-elytra",()->{
            var result=top().getItem(2);
            ok(result!=null&&custom("armored-elytra").isSimilar(result)&&result.getItemMeta().hasAttributeModifiers(),"combined elytra "+result);
            var tags=plugin.getNMSHandler().newItem(result);
            var chest=com.github.sachin.tweakin.utils.InventoryUtils.deserializeItem(tags.getString("armored-elytra-chestplate"));
            var wings=com.github.sachin.tweakin.utils.InventoryUtils.deserializeItem(tags.getString("armored-elytra-elytra"));
            ok(chest.getType()==Material.DIAMOND_CHESTPLATE&&wings.getType()==Material.ELYTRA,"armor recovery");
            p.closeInventory();
        });
        step(1,"grindstone input",()->{
            stand(0,0,0);var inv=p.openGrindstone(null,true).getTopInventory();var sword=new ItemStack(Material.IRON_SWORD);
            sword.addEnchantment(org.bukkit.enchantments.Enchantment.SHARPNESS,2);inv.setItem(0,sword);
            p.setItemOnCursor(new ItemStack(Material.BOOK));press(1,ClickType.LEFT);
        });
        step(4,"feature better-grindstone",()->{
            var out=top().getItem(2);ok(out!=null&&out.getItemMeta() instanceof EnchantmentStorageMeta m&&m.getStoredEnchantLevel(org.bukkit.enchantments.Enchantment.SHARPNESS)==2,"book "+out);
            p.closeInventory();
        });
        step(1,"cartography input",()->{
            stand(0,0,0);p.setLastDeathLocation(p.getLocation());var inv=p.openCartographyTable(null,true).getTopInventory();
            inv.setItem(1,new ItemStack(Material.MAP));p.setItemOnCursor(new ItemStack(Material.RECOVERY_COMPASS));press(0,ClickType.LEFT);
        });
        step(4,"feature better-recovery-compass",()->{
            var result=top().getItem(2);ok(result!=null&&result.getType()==Material.FILLED_MAP&&((MapMeta)result.getItemMeta()).hasMapView(),"cartography");p.closeInventory();
        });
        test("mini-blocks",()->{
            var m=(com.github.sachin.tweakin.modules.miniblocks.MiniBlocksTweak)plugin.getTweakManager().getTweakFromName("mini-blocks");
            ok(m.getRecipeMap().size()==196,"count");
            for(var recipe:m.getRecipeMap().values())ok(Bukkit.getRecipe(recipe.getKey())!=null&&recipe.getResult().getType()==Material.PLAYER_HEAD,"recipe "+recipe.getKey());
        });
        test("more-recipes",()->{
            int n=0,invalid=0;
            for(var holder:level.getServer().getRecipeManager().getRecipes()){
                try {
                    var recipe=holder.toBukkitRecipe();
                    if(recipe instanceof Keyed k&&k.getKey().getNamespace().equals("tweakin-n")&&recipe.getResult().getType()!=Material.PLAYER_HEAD)n++;
                }catch(Exception ex){invalid++;if(invalid<=5)log("INVALID "+holder.id()+" "+ex);}
            }
            log("non-head recipes "+n);
            var bed=Bukkit.getRecipe(new NamespacedKey(plugin,"universal-dyeing_red_dye_red_bed_sorounded")).getResult();
            ok(bed.getType()==Material.RED_BED&&bed.getAmount()==8&&bed.getMaxStackSize()>=8,"bed output");
            ItemStack[] grid=new ItemStack[9];
            for(int i=0;i<9;i++)grid[i]=new ItemStack(i==4?Material.RED_DYE:Material.WHITE_BED);
            var craft=Bukkit.craftItem(grid,w);
            ok(craft.getType()==Material.RED_BED&&craft.getAmount()==8,"bed crafting "+craft);
            ok(n>=600&&invalid==0,"registered count "+n+" invalid "+invalid);
        });
        test("mob-heads",()->{
            int n=drops(Material.PLAYER_HEAD);var cow=spawn(loc(1,0,2),Cow.class);cow.setAdult();cow.damage(200,p);
            ok(drops(Material.PLAYER_HEAD)==n+1,"head drop");
        });
        step(1,"prepare lightning",()->{
            stand(0,0,0);hand(Material.TRIDENT);held().addEnchantment(org.bukkit.enchantments.Enchantment.CHANNELING,1);
            held().editMeta(org.bukkit.inventory.meta.Damageable.class,d->d.setDamage(12));
            tri=spawn(loc(0,3,1),Trident.class);tri.setShooter(p);tri.setItem(held().clone());tri.setGravity(false);
            new ProjectileLaunchEvent(tri).callEvent();
        });
        step(3,"feature storm-channeling",()->{
            int wear=((org.bukkit.inventory.meta.Damageable)tri.getItem().getItemMeta()).getDamage();
            boolean storm=w.hasStorm()&&w.isThundering();w.setThundering(false);w.setStorm(false);tri.remove();
            ok(storm&&wear==112,"thunder "+storm+" wear "+wear);
        });


        test("auto-recipe-unlock",()->{
            var key=NamespacedKey.minecraft("crafting_table");
            p.undiscoverRecipe(key);
            var auto=(com.github.sachin.tweakin.modules.autorecipeunlock.AutoRecipeUnlockTweak)module("auto-recipe-unlock");
            auto.onPlayerJoin(join());ok(p.hasDiscoveredRecipe(key),"no recipe");
        });
        test("broadcast-sound-nerf",()->{
            var ch=(EmbeddedChannel)sp.connection.connection.channel;
            var sound=(com.github.sachin.tweakin.modules.bossspawnsounds.BroadCastSoundTweak)module("broadcast-sound-nerf");
            if(ch.pipeline().get("packet_handler")==null)ch.pipeline().addLast("packet_handler",new ChannelDuplexHandler());
            sound.join(join());
            var far=new ClientboundLevelEventPacket(1023,new BlockPos(X+55,Y,Z),0,true);
            var near=new ClientboundLevelEventPacket(1023,new BlockPos(X+5,Y,Z),0,true);
            var normal=new ClientboundLevelEventPacket(1001,new BlockPos(X+55,Y,Z),0,true);
            ch.writeOutbound(far,near,normal);
            ok(ch.readOutbound()==near&&ch.readOutbound()==normal&&ch.readOutbound()==null,"distance filter");
        });
        step(1,"start HUD and bridging",()->{
            stand(0,0,0);actionBars=count("SetActionBarText")+count("SystemChat");
            ((com.github.sachin.tweakin.modules.coordinatehud.CoordinateHUDTweak)module("coordinate-hud")).onJoin(join());
            ((com.github.sachin.tweakin.modules.reacharound.ReachAroundTweak)module("reach-around")).onJoin(join());
        });
        step(8,"feature coordinate-hud",()->ok(count("SetActionBarText")+count("SystemChat")>actionBars,"no hud "+packets.keySet()));
        test("reach-around",()->{
            for(int i=1;i<=5;i++){set(0,-1,i,Material.AIR);set(0,-2,i,Material.AIR);set(0,0,i,Material.AIR);set(0,1,i,Material.AIR);}
            set(0,-1,0,Material.STONE);hand(Material.COBBLESTONE);
            var bridge=(com.github.sachin.tweakin.modules.reacharound.ReachAroundTweak)module("reach-around");
            Location target=null;
            for(int pitch=30;pitch<90&&target==null;pitch++){p.setRotation(0,pitch);target=bridge.getPlayerReachAroundTarget(p);}
            ok(target!=null,"no reachable edge");air();ok(target.getBlock().getType()==Material.COBBLESTONE&&held().isEmpty(),"bridge");
        });
        step(1,"prepare pathfinding",()->{
            stand(0,0,0);p.getInventory().clear();
            for(int x=-10;x<=12;x++)for(int z=-4;z<=4;z++){
                set(x,-1,z,Material.STONE);for(int y=0;y<=3;y++)set(x,y,z,Material.AIR);
            }
            var cfg=module("animal-flee").getConfig();log("flee permissions "+cfg.getBoolean("check-permissions"));
            cow=w.spawn(loc(2,0,0),Cow.class);cow.setAdult();mobs.add(cow);
            cow.setAware(false);
            merchant=w.spawn(loc(-5,0,0),Villager.class);mobs.add(merchant);hand(Material.EMERALD_BLOCK);
        });
        step(5,"cow damage event",()->{
            cow.setAware(true);cowTarget=0;
            var event=new EntityDamageByEntityEvent(p,cow,EntityDamageEvent.DamageCause.ENTITY_ATTACK,1.0);
            event.callEvent();
            log("cow type "+cow.getType()+" cancelled "+event.isCancelled()+" active "+module("animal-flee").registered+" ai "+cow.hasAI());
        });
        step(15,"feature animal-flee",()->{
            var path=cow.getPathfinder().getCurrentPath();
            ok(cowTarget>=7&&cow.getX()>X+3,"escape direction "+path+" x "+cow.getX()+" goal "+cowTarget);
        });
        step(27,"feature villager-follow-emerald",()->{
            double dist=merchant.getLocation().distance(p.getLocation());
            ok(dist<4.7,"villager distance "+dist);
        });
        step(1,"cleanup mobs",()->{cow.remove();merchant.remove();hand(Material.AIR);});
        step(1,"permission denied",()->{
            var a=p.addAttachment(this,"tweakin.command.toggle",false);
            boolean active=module("jumpy-boats").registered;
            p.performCommand("tw toggle jumpy-boats");p.removeAttachment(a);
            ok(module("jumpy-boats").registered==active,"toggle permission ignored");
            p.performCommand("tw set fast-leaf-decay duration 0");
            p.performCommand("tw set infinite-firework min-flight 8");
            ok(module("fast-leaf-decay").getConfig().getInt("duration")==1&&module("infinite-firework").getConfig().getInt("min-flight")==1,"unsafe range");
        });
        step(1,"blacklisted world",()->{
            var cfg=module("anvil-repair").getConfig();var original=cfg.getStringList("black-list-worlds");
            try {
                cfg.set("black-list-worlds",List.of(w.getName()));hand(Material.IRON_BLOCK);
                var b=set(1,0,0,Material.CHIPPED_ANVIL);right(b);
                ok(b.getType()==Material.CHIPPED_ANVIL&&held().getAmount()==1,"world filter");
            }finally{cfg.set("black-list-worlds",original);}
        });
        step(1,"cancelled interactions",()->{
            hand(Material.IRON_BLOCK);var b=set(2,0,1,Material.CHIPPED_ANVIL);
            var event=new PlayerInteractEvent(p,Action.RIGHT_CLICK_BLOCK,held(),b,BlockFace.UP,EquipmentSlot.HAND);
            event.setCancelled(true);event.callEvent();
            ok(b.getType()==Material.CHIPPED_ANVIL&&!held().isEmpty(),"anvil changed after cancel");
        });
        step(1,"shulker drag protection",()->{
            stand(0,0,0);hand(Material.SHULKER_BOX);press(36,ClickType.SHIFT_RIGHT);
        });
        step(3,"shulker nested drag",()->{
            var box=new ItemStack(Material.SHULKER_BOX);
            var drag=new InventoryDragEvent(p.getOpenInventory(),null,box,false,Map.of(0,box));
            drag.callEvent();p.closeInventory();ok(drag.isCancelled(),"nested box drag not blocked");
        });

        step(1,"board",()->{
            boat=spawn(loc(-1,0,0),org.bukkit.entity.boat.OakBoat.class);
            ok(boat.addPassenger(p),"boarding");
        });
        step(22,"feature jumpy-boats",()->{
            log("boat " + boat.getStatus()+" ground "+boat.isOnGround()+" vehicle "+p.getVehicle()+" input "+p.getCurrentInput().isJump());
            sp.connection.handlePlayerInput(new ServerboundPlayerInputPacket(new net.minecraft.world.entity.player.Input(false,false,false,false,true,false,false)));
            ok(boat.getVelocity().getY()>.4,"jump "+boat.getVelocity());
            ok(boatPacket,"no velocity packet");
            boat.setVelocity(new Vector());
            sp.connection.handlePlayerInput(new ServerboundPlayerInputPacket(new net.minecraft.world.entity.player.Input(false,false,false,false,false,false,false)));
            sp.connection.handlePlayerInput(new ServerboundPlayerInputPacket(new net.minecraft.world.entity.player.Input(false,false,false,false,true,false,false)));
            ok(boat.getVelocity().getY()<.1,"cooldown");
            sp.connection.handlePlayerInput(new ServerboundPlayerInputPacket(new net.minecraft.world.entity.player.Input(false,false,false,false,false,false,false)));
        });
        step(3,"water board",()->{
            p.leaveVehicle();boat.remove();
            for(int x=-2;x<=0;x++)for(int z=0;z<=2;z++)set(x,-1,z,Material.WATER);
            boat=spawn(loc(-1,0,1).subtract(0,0.2,0),org.bukkit.entity.boat.OakBoat.class);
            boatPacket=false;
            ok(boat.addPassenger(p),"water boarding");
        });
        step(14,"boat water jump",()->{
            log("water "+boat.getStatus()+" vehicle "+p.getVehicle());
            sp.connection.handlePlayerInput(new ServerboundPlayerInputPacket(new net.minecraft.world.entity.player.Input(false,false,false,false,true,false,false)));
            ok(boat.getVelocity().getY()>.4&&boatPacket,"water jump "+boat.getVelocity());
        });
        step(1,"poses after reload",()->{
            var armor=(com.github.sachin.tweakin.modules.betterarmorstands.BetterArmorStandTweak)plugin.getTweakManager().getTweakFromName("better-armorstands");
            ok(armor.getPoseManager().getPoses().size()==22,"preset loss");
        });
        step(2,"leave boat",()->{p.leaveVehicle();mobs.forEach(Entity::remove);stand(0,0,0);});
        step(5,"disable all 57",()->{
            var manager=plugin.getTweakManager();
            manager.getTweakList().forEach(t->manager.getGuiMap().put(t,false));
            manager.reload();
            ok(manager.getTweakList().stream().noneMatch(t->t.registered||t.shouldEnable()),"still active");
        });
        step(5,"disabled listeners and recipes",()->{
            var listeners=HandlerList.getRegisteredListeners(plugin).stream().map(l->l.getListener().getClass().getName()).filter(n->n.contains(".modules.")).distinct().toList();
            ok(listeners.isEmpty(),"remaining listeners "+listeners);
            var r=level.getServer().getRecipeManager().getRecipes().stream().filter(h->h.id().toString().contains("/ tweakin-n:")).toList();
            ok(r.isEmpty(),"remaining recipes "+r.size()+" "+(r.isEmpty()?"":r.getFirst().id()));
        });
        step(1,"disabled behavior",()->{
            var b=set(2,0,0,Material.DAMAGED_ANVIL);hand(Material.IRON_BLOCK);right(b);
            ok(b.getType()==Material.DAMAGED_ANVIL&&!held().isEmpty(),"disabled anvil");
            var c=spawn(loc(1,0,2),Chicken.class);c.setAdult();hand(Material.SHEARS);touch(c);
            ok(durability()==0,"disabled shearing");c.remove();
            ok(sp.connection.connection.channel.pipeline().get("tweakin_n_boss_sounds")==null,"sound handler");
        });
        step(1,"remove player",()->cleanup());
        step(5,"re-enable all 57",()->{
            var manager=plugin.getTweakManager();
            manager.getTweakList().forEach(t->manager.getGuiMap().put(t,true));
            manager.reload();
            ok(manager.getTweakList().stream().allMatch(t->t.registered&&t.shouldEnable()),"not restored");
            int count=0;var iter=Bukkit.recipeIterator();while(iter.hasNext()){iter.next();count++;}
            log("recipes after re-enable "+count);
        });
    }

    // Use the server's item-use path. A manually fired PlayerInteractEvent
    // cannot detect vanilla replacing the used water bucket with an empty one.
    private ItemStack infiniteBucket;
    private boolean cancelPour;
    @EventHandler(priority = EventPriority.HIGH)
    public void protectPour(PlayerBucketEmptyEvent event) {
        if (cancelPour && event.getPlayer() == p) event.setCancelled(true);
    }

    private void pour(InteractionHand hand) {
        bucketUpdates.clear();
        sp.gameMode.useItem(sp, level, sp.getItemInHand(hand), hand);
    }

    private void checkBucketUpdate(int expectedSlot) {
        ok(bucketUpdates.size()==1, "expected one immediate water bucket update, got "+bucketUpdates.size());
        var update=bucketUpdates.getFirst();
        ok(update.slot()==expectedSlot, "wrong client inventory slot "+update.slot());
        ok(org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(update.contents()).equals(infiniteBucket),
                "client received a different bucket");
    }

    private void checkBucket(EquipmentSlot slot) {
        var actual = p.getInventory().getItem(slot);
        ok(actual.equals(infiniteBucket), "lost bucket or its metadata in " + slot + ": " + actual.getType());
        ok(Arrays.stream(p.getInventory().getContents()).filter(Objects::nonNull)
                .filter(i -> i.getType()==Material.BUCKET || i.getType()==Material.WATER_BUCKET)
                .mapToInt(ItemStack::getAmount).sum()==1, "missing or extra bucket");
    }

    private void aimDown() {
        stand(0,2,0);
        sp.snapTo(X+.5,Y+2,Z+.5,0,90);
        set(0,1,0,Material.AIR);
        set(0,0,0,Material.STONE);
    }

    // The local test player has no ticking network connection. Advance its
    // vanilla cooldown tracker as a connected player would on each tick.
    private void finishBucketCooldown() {
        ok(p.getCooldown(Material.WATER_BUCKET)==10, "wrong initial cooldown");
        for (int i=0; i<9; i++) sp.getCooldowns().tick();
        ok(p.getCooldown(Material.WATER_BUCKET)==1, "cooldown expired early");
        sp.getCooldowns().tick();
        ok(!p.hasCooldown(Material.WATER_BUCKET), "cooldown did not expire");
    }

    void bucketChecks() {
        step(1,"infinite water anvil input",()->{
            stand(0,0,0);
            p.getInventory().clear();
            p.setLevel(30);
            var book=new ItemStack(Material.ENCHANTED_BOOK);
            book.editMeta(EnchantmentStorageMeta.class,
                    m->m.addStoredEnchant(org.bukkit.enchantments.Enchantment.INFINITY,1,true));
            var anvil=p.openAnvil(null,true).getTopInventory();
            anvil.setItem(0,new ItemStack(Material.WATER_BUCKET));
            anvil.setItem(1,book);
        });
        step(3,"infinite water anvil pickup",()->{
            var result=top().getItem(2);
            ok(result!=null && custom("infinity-water-bucket").isSimilar(result),"anvil did not create a tagged bucket");
            sp.containerMenu.clicked(2,0,net.minecraft.world.inventory.ContainerInput.PICKUP,sp);
            infiniteBucket=p.getItemOnCursor().clone();
            ok(custom("infinity-water-bucket").isSimilar(infiniteBucket),"anvil pickup lost marker");
            ok(p.getLevel()==28,"anvil cost");
            ok(infiniteBucket.containsEnchantment(org.bukkit.enchantments.Enchantment.INFINITY), "missing enchantment");
            p.setItemOnCursor(null);
            p.closeInventory();
            p.getInventory().setHeldItemSlot(6);
            p.getInventory().setItemInMainHand(infiniteBucket.clone());
        });
        step(1,"feature infinity-water-bucket",()->{
            aimDown();
            pour(InteractionHand.MAIN_HAND);
            ok(at(0,1,0).getType()==Material.WATER,"main hand did not pour");
            checkBucket(EquipmentSlot.HAND);
            checkBucketUpdate(6);
            ok(p.getCooldown(Material.WATER_BUCKET)==10,"no cooldown");
            set(0,1,0,Material.AIR);
            pour(InteractionHand.MAIN_HAND);
            ok(at(0,1,0).isEmpty(),"poured during cooldown");
            ok(bucketUpdates.isEmpty(),"corrected an unused bucket");
            checkBucket(EquipmentSlot.HAND);
            p.getInventory().setHeldItemSlot(0);
            hand(Material.STICK);
        });
        step(1,"infinite water second pour",()->{
            ok(held().getType()==Material.STICK && bucketUpdates.isEmpty(),"late update after slot switch");
            p.getInventory().setHeldItemSlot(6);
            finishBucketCooldown();
            pour(InteractionHand.MAIN_HAND);
            ok(at(0,1,0).getType()==Material.WATER,"second pour failed");
            checkBucket(EquipmentSlot.HAND);
            checkBucketUpdate(6);
            set(0,1,0,Material.AIR);
        });
        step(1,"infinite water offhand and waterlogging",()->{
            finishBucketCooldown();
            aimDown();
            p.getInventory().setItemInOffHand(held().clone());
            hand(Material.STICK);
            var slab=set(0,0,0,Material.OAK_SLAB);
            pour(InteractionHand.OFF_HAND);
            ok(((org.bukkit.block.data.Waterlogged)slab.getBlockData()).isWaterlogged(),"slab is dry");
            ok(held().getType()==Material.STICK,"wrong hand changed");
            checkBucket(EquipmentSlot.OFF_HAND);
            checkBucketUpdate(40);
        });
        step(1,"infinite water protected target",()->{
            finishBucketCooldown();
            aimDown();
            p.getInventory().setItemInMainHand(p.getInventory().getItemInOffHand().clone());
            p.getInventory().setItemInOffHand(null);
            cancelPour=true;
            try {pour(InteractionHand.MAIN_HAND);} finally {cancelPour=false;}
            ok(at(0,1,0).isEmpty() && !p.hasCooldown(Material.WATER_BUCKET),"cancelled pour changed state");
            ok(bucketUpdates.isEmpty(),"corrected a cancelled pour");
            checkBucket(EquipmentSlot.HAND);
        });
        step(1,"infinite water cauldron",()->{
            var cauldron=set(0,0,0,Material.CAULDRON);
            bucketUpdates.clear();
            click(cauldron,BlockFace.UP);
            ok(cauldron.getType()==Material.WATER_CAULDRON,"cauldron not filled");
            checkBucket(EquipmentSlot.HAND);
            checkBucketUpdate(6);
        });
        step(1,"ordinary water bucket",()->{
            finishBucketCooldown();
            aimDown();
            hand(Material.WATER_BUCKET);
            pour(InteractionHand.MAIN_HAND);
            ok(held().getType()==Material.BUCKET && at(0,1,0).getType()==Material.WATER,"ordinary bucket changed");
            ok(bucketUpdates.isEmpty(),"ordinary bucket received a refill packet");
            p.getInventory().setHeldItemSlot(0);
            set(0,1,0,Material.AIR);
            set(0,0,0,Material.AIR);
            stand(0,0,0);
        });
    }

    void test(String name,Runnable action){
        step(1,"feature "+name,()->{
            stand(0,0,0);p.getInventory().clear();
            try {action.run();}finally{sp.setShiftKeyDown(false);}
        });
    }
    void interact(Action a,Block b,BlockFace face){
        new PlayerInteractEvent(p,a,held().isEmpty()?null:held(),b,face,EquipmentSlot.HAND).callEvent();
    }
    void right(Block b){interact(Action.RIGHT_CLICK_BLOCK,b,BlockFace.UP);}
    void air(){interact(Action.RIGHT_CLICK_AIR,null,BlockFace.SELF);}
    void interactAt(Entity target){new PlayerInteractAtEntityEvent(p,target,new Vector(),EquipmentSlot.HAND).callEvent();}
    void named(String name){hand(Material.NAME_TAG);held().editMeta(m->m.setDisplayName(name));}
    int durability(){return ((org.bukkit.inventory.meta.Damageable)held().getItemMeta()).getDamage();}
    int drops(Material mat){return w.getNearbyEntitiesByType(Item.class,loc(0,0,0),8).stream()
        .map(Item::getItemStack).filter(it->it.getType()==mat).mapToInt(ItemStack::getAmount).sum();}
    void convert(Material a,Material b){
        var cauldron=set(3,0,1,Material.WATER_CAULDRON);int before=drops(b);
        var i=w.dropItem(loc(3,0,1),new ItemStack(a,5));i.setThrower(p.getUniqueId());
        new io.papermc.paper.event.entity.EntityInsideBlockEvent(i,cauldron).callEvent();
        ok(!i.isValid()&&drops(b)==before+5,"conversion count");
    }
    com.github.sachin.tweakin.TweakItem custom(String name){return (com.github.sachin.tweakin.TweakItem)plugin.getTweakManager().getTweakFromName(name);}
    void equip(String name){p.getInventory().setItemInMainHand(custom(name).getItem().clone());}


    ArmorStand armor; Trident tri;
    Inventory top(){return p.getOpenInventory().getTopInventory();}
    int rockets(){return w.getNearbyEntitiesByType(Firework.class,p.getLocation(),6).size();}


    double cowTarget;
    @EventHandler public void path(com.destroystokyo.paper.event.entity.EntityPathfindEvent e){
        if(e.getEntity()==cow) {cowTarget=Math.max(cowTarget,e.getLoc().getX()-X);log("cow target "+e.getLoc());}
    }
    Villager merchant; Cow cow; int actionBars;
    com.github.sachin.tweakin.BaseTweak module(String name){return plugin.getTweakManager().getTweakFromName(name);}
    PlayerJoinEvent join(){return new PlayerJoinEvent(p,"");}

    Boat boat;
    void cleanup(){
        if(sp!=null){
            var list=level.getServer().getPlayerList();
            list.getPlayersByUUID().remove(sp.getUUID());list.getPlayers().remove(sp);
            if(sp.getBukkitEntity().isValid())level.removePlayerImmediately(sp,net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            sp=null;
        }
    }
    public void onDisable(){cleanup();}
}
