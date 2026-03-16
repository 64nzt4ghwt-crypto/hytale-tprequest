package com.howlstudio.tprequest;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.UUID;

/** /tpback — return to your position before last teleport */
public class TpBackCommand extends AbstractPlayerCommand {
    private final TpRequestManager manager;

    public TpBackCommand(TpRequestManager manager) {
        super("tpback", "Return to your previous location before last teleport. Usage: /tpback");
        this.manager = manager;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        UUID myUuid = playerRef.getUuid();
        if (myUuid == null) return;

        Transform last = manager.getLastPosition(myUuid);
        if (last == null) {
            playerRef.sendMessage(Message.raw("§c[TpRequest] No previous location saved."));
            return;
        }

        Transform current = playerRef.getTransform();
        manager.savePosition(myUuid, current); // swap — can go back and forth
        playerRef.updatePosition(world, last, playerRef.getHeadRotation());
        playerRef.sendMessage(Message.raw("§a[TpRequest] §fReturned to previous location."));
    }
}
