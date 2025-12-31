package cn.lemwood;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Door;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public class Doubledoor extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("双开门插件已启用！");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockRedstone(BlockRedstoneEvent event) {
        if (!getConfig().getBoolean("enable-redstone", false)) {
            return;
        }

        Block block = event.getBlock();
        if (!Tag.WOODEN_DOORS.isTagged(block.getType())) {
            return;
        }

        BlockData data = block.getBlockData();
        if (!(data instanceof Door)) {
            return;
        }

        Door door = (Door) data;
        // 红石事件触发时，如果是从 0 变为 >0，说明开启；如果是从 >0 变为 0，说明关闭
        boolean shouldBeOpen = event.getNewCurrent() > 0;
        
        // 只有当状态确实发生改变时才同步
        if (door.isOpen() == shouldBeOpen) {
            return;
        }

        Block otherDoorBlock = findMatchingDoor(block, door);
        if (otherDoorBlock != null) {
            Door otherDoorData = (Door) otherDoorBlock.getBlockData();
            if (otherDoorData.isOpen() != shouldBeOpen) {
                otherDoorData.setOpen(shouldBeOpen);
                otherDoorBlock.setBlockData(otherDoorData);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        // 仅处理主手点击，防止双重触发
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        // 如果玩家正在潜行且手中有可放置的物品，原版不会开关门。
        // 但如果玩家空手潜行，原版依然会开关门。
        // 根据配置判断是否在潜行时触发双开逻辑。
        if (event.getPlayer().isSneaking() && !getConfig().getBoolean("allow-sneaking", false)) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null || !Tag.WOODEN_DOORS.isTagged(block.getType())) {
            return;
        }

        BlockData data = block.getBlockData();
        if (!(data instanceof Door)) {
            return;
        }

        Door door = (Door) data;
        Block otherDoorBlock = findMatchingDoor(block, door);

        if (otherDoorBlock != null) {
            Door otherDoorData = (Door) otherDoorBlock.getBlockData();
            // 同步开关状态
            otherDoorData.setOpen(!door.isOpen());
            otherDoorBlock.setBlockData(otherDoorData);
            
            // 播放开门声音 (可选，但为了更好的反馈)
            // block.getWorld().playSound(block.getLocation(), Sound.BLOCK_WOODEN_DOOR_OPEN, 1.0f, 1.0f);
        }
    }

    private Block findMatchingDoor(Block block, Door door) {
        Material type = block.getType();
        BlockFace facing = door.getFacing();
        Door.Hinge hinge = door.getHinge();
        org.bukkit.block.data.Bisected.Half half = door.getHalf();
        boolean allowDifferentMaterials = getConfig().getBoolean("allow-different-materials", true);
        
        // 确定寻找另一扇门的方向
        BlockFace side = (hinge == Door.Hinge.LEFT) ? getRightFace(facing) : getLeftFace(facing);

        Block neighbor = block.getRelative(side);
        // 如果允许不同材质，则只检查是否为木门；否则检查材质是否相同
        boolean isMatch = allowDifferentMaterials ? Tag.WOODEN_DOORS.isTagged(neighbor.getType()) : neighbor.getType() == type;
        
        if (isMatch && neighbor.getBlockData() instanceof Door neighborDoor) {
            // 匹配条件：
            // 1. 相同朝向 (Facing)
            // 2. 不同合页位置 (Hinge)
            // 3. 相同的门分部 (Half: 上/下) - 确保逻辑在同一水平线上，防止错位触发
            if (neighborDoor.getFacing() == facing && 
                neighborDoor.getHinge() != hinge && 
                neighborDoor.getHalf() == half) {
                return neighbor;
            }
        }
        return null;
    }

    private BlockFace getRightFace(BlockFace facing) {
        switch (facing) {
            case NORTH: return BlockFace.EAST;
            case EAST: return BlockFace.SOUTH;
            case SOUTH: return BlockFace.WEST;
            case WEST: return BlockFace.NORTH;
            default: return BlockFace.SELF;
        }
    }

    private BlockFace getLeftFace(BlockFace facing) {
        switch (facing) {
            case NORTH: return BlockFace.WEST;
            case WEST: return BlockFace.SOUTH;
            case SOUTH: return BlockFace.EAST;
            case EAST: return BlockFace.NORTH;
            default: return BlockFace.SELF;
        }
    }
}
