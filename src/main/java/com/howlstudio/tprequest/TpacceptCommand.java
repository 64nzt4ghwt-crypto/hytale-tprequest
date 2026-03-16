package com.howlstudio.tprequest;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.UUID;

public class TpacceptCommand extends AbstractPlayerCommand {
    private final TpRequestManager manager;

    public TpacceptCommand(TpRequestManager manager) {
        super("tpaccept", "Accept a pending teleport request. Usage: /tpaccept");
        this.manager = manager;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        UUID myUuid = playerRef.getUuid();
        if (myUuid == null) return;

        TpRequestManager.TpRequest request = manager.acceptRequest(myUuid);
        if (request == null) {
            playerRef.sendMessage(Message.raw("§c[TpRequest] No pending teleport request (or it expired)."));
            return;
        }

        if (request.type() == TpRequestManager.RequestType.TO) {
            // fromPlayer wants to come TO me — teleport them here
            PlayerRef fromRef = Universe.get().getPlayer(request.fromUuid());
            if (fromRef == null) {
                playerRef.sendMessage(Message.raw("§c[TpRequest] §f" + request.fromName() + " §cis no longer online."));
                return;
            }
            // Save their old position for /back
            Transform oldPos = fromRef.getTransform();
            if (oldPos != null) manager.savePosition(request.fromUuid(), oldPos);

            // Teleport them to my current position
            Transform myPos = playerRef.getTransform();
            if (myPos != null) {
                fromRef.updatePosition(world, myPos, playerRef.getHeadRotation());
            }
            playerRef.sendMessage(Message.raw("§a[TpRequest] §fTeleport accepted. §e" + request.fromName() + " §fis on their way."));
            fromRef.sendMessage(Message.raw("§a[TpRequest] §fYour teleport request to §e" + request.toName() + " §fwas accepted!"));

        } else {
            // HERE request — I need to teleport to fromPlayer
            PlayerRef fromRef = Universe.get().getPlayer(request.fromUuid());
            if (fromRef == null) {
                playerRef.sendMessage(Message.raw("§c[TpRequest] §f" + request.fromName() + " §cis no longer online."));
                return;
            }
            // Save my old position for /back
            Transform oldPos = playerRef.getTransform();
            if (oldPos != null) manager.savePosition(myUuid, oldPos);

            Transform targetPos = fromRef.getTransform();
            if (targetPos != null) {
                playerRef.updatePosition(world, targetPos, fromRef.getHeadRotation());
            }
            playerRef.sendMessage(Message.raw("§a[TpRequest] §fTeleporting to §e" + request.fromName() + "§f!"));
            fromRef.sendMessage(Message.raw("§a[TpRequest] §e" + request.toName() + " §faccepted your teleport request!"));
        }
    }
}
