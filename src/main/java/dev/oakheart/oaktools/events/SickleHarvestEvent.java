package dev.oakheart.oaktools.events;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Called once per crop harvested by the Sickle, including the radius crops that
 * are cleared directly (setType/replant) and therefore never fire a
 * real BlockBreakEvent (only protection probes, as {@link ProbeBlockBreakEvent}). Purely informational - fired after the harvest, not
 * cancellable - so downstream systems (e.g. quest objectives) can credit a
 * sickle sweep the same as a hand harvest.
 *
 * Also fired for the initially clicked crop. The Sickle cancels that crop's
 * BlockBreakEvent and harvests/replants it itself, so a listener that ignores
 * cancelled breaks would otherwise never credit it. Count this event, not the
 * cancelled BlockBreakEvent, or the clicked crop is counted twice.
 */
public class SickleHarvestEvent extends PlayerEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Block block;
    private final Material crop;

    public SickleHarvestEvent(@NotNull Player player, @NotNull Block block, @NotNull Material crop) {
        super(player);
        this.block = block;
        this.crop = crop;
    }

    /** The harvested crop block (already cleared/replanted by the time this fires). */
    public Block getBlock() {
        return block;
    }

    /** The crop material that was harvested (e.g. WHEAT). */
    public Material getCrop() {
        return crop;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
