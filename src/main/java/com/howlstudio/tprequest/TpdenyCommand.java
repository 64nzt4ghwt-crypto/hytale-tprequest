package com.howlstudio.tprequest;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.UUID;

public class TpdenyCommand extends AbstractPlayerCommand {
    private final TpRequestManager manager;

    public TpdenyCommand(TpRequestManager manager) {
        super("tpdeny", "Deny a pending teleport request. Usage: /tpdeny");
        this.manager = manager;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        UUID myUuid = playerRef.getUuid();
        if (myUuid == null) return;

        TpRequestManager.TpRequest request = manager.getPendingRequest(myUuid);
        if (request == null) {
            playerRef.sendMessage(Message.raw("§c[TpRequest] No pending teleport request."));
            return;
        }

        manager.denyRequest(myUuid);
        playerRef.sendMessage(Message.raw("§a[TpRequest] §fTeleport request from §e" + request.fromName() + " §fdenied."));

        PlayerRef fromRef = Universe.get().getPlayer(request.fromUuid());
        if (fromRef != null) {
            fromRef.sendMessage(Message.raw("§c[TpRequest] §e" + request.toName() + " §cdenied your teleport request."));
        }
    }
}
