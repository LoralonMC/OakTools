package dev.oakheart.oaktools.events;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

/**
 * A protection probe, not a break: OakTools fires this to ask protection plugins whether the
 * player may break a block, reads {@link #isCancelled()}, and never breaks the block through it.
 *
 * <p>It deliberately has no handler list of its own, so every {@link BlockBreakEvent} listener
 * still receives it and a protection plugin answers it exactly as it would a real break. A
 * listener that counts breaks (quests, statistics, logging) should skip it: test
 * {@code event instanceof ProbeBlockBreakEvent}, or, with no OakTools dependency, accept only
 * {@code event.getClass() == BlockBreakEvent.class}, which also skips other plugins' fakes.
 */
public class ProbeBlockBreakEvent extends BlockBreakEvent {

    public ProbeBlockBreakEvent(@NotNull Block block, @NotNull Player player) {
        super(block, player);
    }
}
