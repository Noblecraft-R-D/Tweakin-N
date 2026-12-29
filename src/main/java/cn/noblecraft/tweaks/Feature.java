package cn.noblecraft.tweaks;
enum Feature {
    CHICKEN_SHEARING("chicken-shearing", "剪刀拔毛"),
    GRAB_CHICKEN("grab-chicken", "滑翔鸡"),
    JUMPY_BOATS("jumpy-boats", "跳船"),
    ANVIL_REPAIR("anvil-repair", "铁块修复铁砧"),
    CAULDRON_CONCRETE("cauldron-concrete", "炼药锅固化混凝土"),
    CAULDRON_MUD("cauldron-mud", "炼药锅制作泥巴"),
    LECTERN_PAGE_RESET("lectern-page-reset", "讲台书页重置"),
    HOE_HARVESTING("hoe-harvesting", "潜行范围收割"),
    SHEAR_ITEM_FRAME("shear-item-frame", "剪刀切换展示框显隐"),
    PAT_DOGS("pat-dogs", "拍拍猫狗"),
    LAVA_BUCKET_TRASH_CAN("lava-bucket-trash-can", "岩浆桶永久销毁物品"),
    CONFETTI_CREEPERS("confetti-creepers", "盛典苦力怕"),
    SILENCE_MOBS("silence-mobs", "命名牌静音"),
    POISON_POTATO_USAGE("poison-potato-usage", "永远是宝宝"),
    CUSTOM_SHAPED_PORTALS("custom-shaped-portals", "异形下界传送门"),
    NOTEBLOCK_MOB_SOUNDS("noteblock-mob-sounds", "怪物音符盒"),
    BETTER_LADDER("better-ladder", "梯子向下延伸"),
    LAPIS_IN_TABLE("lapis-in-table", "附魔台存物"),
    BETTER_SIGN_EDIT("better-sign-edit", "告示牌编辑"),
    STORM_CHANNELING("storm-channeling", "求雨仪式");
    final String key, title;
    Feature(String key, String title) {this.key=key; this.title=title;}
    String path(){return "modules."+key+".";}
}
