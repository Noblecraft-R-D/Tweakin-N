package cn.noblecraft.tweaks;

final class Rules {
    // On Paper 26.3 a player-controlled grounded boat may report isOnGround() == false.
    static boolean canJump(org.bukkit.entity.Boat.Status status,boolean grounded){
        return switch(status){
            case ON_LAND, IN_WATER -> true;
            case IN_AIR -> grounded;
            default -> false;
        };
    }
    static String convert(String material){
        if(material.equals("DIRT"))return "MUD";
        return material.endsWith("_CONCRETE_POWDER")?material.substring(0,material.length()-7):null;
    }
    static boolean inBand(double y,int low,int high){return y>=low&&y<high+1.0;}
    static boolean confirm(int slot,int last,int age,int limit,boolean same){
        return slot==last&&same&&age>0&&age<=limit;
    }
}
