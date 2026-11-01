package dev.oakheart.oaktools.events;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * A protection probe, not a placement. See {@link ProbeBlockBreakEvent}: same purpose, same
 * shared handler list, and placement counters should skip it the same way.
 */
public class ProbeBlockPlaceEvent extends BlockPlaceEvent {

    public ProbeBlockPlaceEvent(@NotNull Block placed, @NotNull BlockState replaced, @NotNull Block against,
                                @NotNull ItemStack item, @NotNull Player player, boolean canBuild,
                                @NotNull EquipmentSlot hand) {
        super(placed, replaced, against, item, player, canBuild, hand);
    }
}
