package io.github.hsdhdxhhx.doubledoorsync;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Door;
import org.bukkit.block.data.type.Gate;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class DoorSyncListener implements Listener {

    private static final BlockFace[] EMPTY_FACES = new BlockFace[0];

    private final DoubleDoorSyncPlugin plugin;

    public DoorSyncListener(DoubleDoorSyncPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) {
            return;
        }

        Player player = event.getPlayer();
        if (!player.hasPermission("doubledoorsync.use")) {
            return;
        }
        if (!plugin.isSyncEnabled(player.getUniqueId())) {
            return;
        }
        if (plugin.isIgnoreWhileSneaking() && player.isSneaking()) {
            return;
        }

        Material type = clickedBlock.getType();
        if (type == Material.IRON_DOOR || type == Material.IRON_TRAPDOOR) {
            return;
        }

        BlockData blockData = clickedBlock.getBlockData();
        if (blockData instanceof Door door && plugin.isSyncDoors()) {
            boolean wasOpen = door.isOpen();
            plugin.getServer().getScheduler().runTask(plugin, () -> syncDoor(clickedBlock, type, wasOpen));
        } else if (blockData instanceof TrapDoor trapDoor && plugin.isSyncTrapdoors()) {
            boolean wasOpen = trapDoor.isOpen();
            plugin.getServer().getScheduler().runTask(plugin, () -> syncTrapdoor(clickedBlock, type, wasOpen));
        } else if (blockData instanceof Gate gate && plugin.isSyncFenceGates()) {
            boolean wasOpen = gate.isOpen();
            plugin.getServer().getScheduler().runTask(plugin, () -> syncGate(clickedBlock, type, wasOpen));
        }
    }

    private void syncDoor(Block clickedBlock, Material expectedType, boolean wasOpen) {
        if (clickedBlock.getType() != expectedType) {
            return;
        }
        if (!(clickedBlock.getBlockData() instanceof Door currentDoor)) {
            return;
        }

        boolean isOpen = currentDoor.isOpen();
        if (isOpen == wasOpen) {
            return;
        }

        BlockFace pairFace = getPairedDoorFace(currentDoor.getFacing(), currentDoor.getHinge());
        if (pairFace == null) {
            return;
        }

        Block neighbor = clickedBlock.getRelative(pairFace);
        if (neighbor.getType() != expectedType) {
            return;
        }
        if (!(neighbor.getBlockData() instanceof Door neighborDoor)) {
            return;
        }
        if (neighborDoor.getFacing() != currentDoor.getFacing()) {
            return;
        }
        if (neighborDoor.getHalf() != currentDoor.getHalf()) {
            return;
        }
        if (neighborDoor.getHinge() == currentDoor.getHinge()) {
            return;
        }

        if (neighborDoor.isOpen() != isOpen) {
            neighborDoor.setOpen(isOpen);
            neighbor.setBlockData(neighborDoor, true);
        }

        BlockFace otherHalfFace = neighborDoor.getHalf() == Bisected.Half.BOTTOM ? BlockFace.UP : BlockFace.DOWN;
        Block otherHalfBlock = neighbor.getRelative(otherHalfFace);
        if (otherHalfBlock.getType() == expectedType && otherHalfBlock.getBlockData() instanceof Door otherHalfDoor) {
            if (otherHalfDoor.isOpen() != isOpen) {
                otherHalfDoor.setOpen(isOpen);
                otherHalfBlock.setBlockData(otherHalfDoor, true);
            }
        }
    }

    private void syncTrapdoor(Block clickedBlock, Material expectedType, boolean wasOpen) {
        if (clickedBlock.getType() != expectedType) {
            return;
        }
        if (!(clickedBlock.getBlockData() instanceof TrapDoor currentTrapdoor)) {
            return;
        }

        boolean isOpen = currentTrapdoor.isOpen();
        if (isOpen == wasOpen) {
            return;
        }

        for (BlockFace face : getPerpendicularFaces(currentTrapdoor.getFacing())) {
            Block neighbor = clickedBlock.getRelative(face);
            if (neighbor.getType() != expectedType) {
                continue;
            }
            if (!(neighbor.getBlockData() instanceof TrapDoor neighborTrapdoor)) {
                continue;
            }
            if (neighborTrapdoor.getFacing() != currentTrapdoor.getFacing()) {
                continue;
            }
            if (neighborTrapdoor.getHalf() != currentTrapdoor.getHalf()) {
                continue;
            }
            if (neighborTrapdoor.isOpen() != isOpen) {
                neighborTrapdoor.setOpen(isOpen);
                neighbor.setBlockData(neighborTrapdoor, true);
            }
        }
    }

    private void syncGate(Block clickedBlock, Material expectedType, boolean wasOpen) {
        if (clickedBlock.getType() != expectedType) {
            return;
        }
        if (!(clickedBlock.getBlockData() instanceof Gate currentGate)) {
            return;
        }

        boolean isOpen = currentGate.isOpen();
        if (isOpen == wasOpen) {
            return;
        }

        for (BlockFace face : getPerpendicularFaces(currentGate.getFacing())) {
            Block neighbor = clickedBlock.getRelative(face);
            if (neighbor.getType() != expectedType) {
                continue;
            }
            if (!(neighbor.getBlockData() instanceof Gate neighborGate)) {
                continue;
            }
            if (neighborGate.getFacing() != currentGate.getFacing()) {
                continue;
            }
            if (neighborGate.isOpen() != isOpen) {
                neighborGate.setOpen(isOpen);
                neighbor.setBlockData(neighborGate, true);
            }
        }
    }

    private static BlockFace getPairedDoorFace(BlockFace facing, Door.Hinge hinge) {
        return switch (facing) {
            case NORTH -> hinge == Door.Hinge.LEFT ? BlockFace.EAST : BlockFace.WEST;
            case SOUTH -> hinge == Door.Hinge.LEFT ? BlockFace.WEST : BlockFace.EAST;
            case EAST -> hinge == Door.Hinge.LEFT ? BlockFace.SOUTH : BlockFace.NORTH;
            case WEST -> hinge == Door.Hinge.LEFT ? BlockFace.NORTH : BlockFace.SOUTH;
            default -> null;
        };
    }

    private static BlockFace[] getPerpendicularFaces(BlockFace facing) {
        return switch (facing) {
            case NORTH, SOUTH -> new BlockFace[]{BlockFace.EAST, BlockFace.WEST};
            case EAST, WEST -> new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH};
            default -> EMPTY_FACES;
        };
    }
}
