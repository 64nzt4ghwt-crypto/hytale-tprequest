package com.howlstudio.tprequest;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.NameMatching;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.UUID;

/** /tpa <player> — request to teleport TO that player */
public class TpaCommand extends AbstractPlayerCommand {
    private final TpRequestManager manager;

    public TpaCommand(TpRequestManager manager) {
        super("tpa", "Request to teleport to a player. Usage: /tpa <player>");
        this.manager = manager;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        UUID fromUuid = playerRef.getUuid();
        String fromName = playerRef.getUsername() != null ? playerRef.getUsername() : "Someone";

        String input = ctx.getInputString().trim();
        String[] parts = input.split("\\s+");
        if (parts.length < 2) { playerRef.sendMessage(Message.raw("§cUsage: /tpa <player>")); return; }

        String targetName = parts[1];
        if (targetName.equalsIgnoreCase(fromName)) {
            playerRef.sendMessage(Message.raw("§cYou can't teleport to yourself."));
            return;
        }

        PlayerRef targetRef = Universe.get().getPlayerByUsername(targetName, NameMatching.EXACT);
        if (targetRef == null) {
            playerRef.sendMessage(Message.raw("§c[TpRequest] Player not found: §f" + targetName));
            return;
        }

        UUID toUuid = targetRef.getUuid();
        if (toUuid == null) return;

        manager.sendRequest(fromUuid, fromName, toUuid, targetName, TpRequestManager.RequestType.TO);

        playerRef.sendMessage(Message.raw("§a[TpRequest] §fTeleport request sent to §e" + targetName + "§f. Expires in 60s."));
        targetRef.sendMessage(Message.raw("§6[TpRequest] §e" + fromName + " §fwants to teleport to you."));
        targetRef.sendMessage(Message.raw("§7  /tpaccept §fto allow, §7/tpdeny §fto deny."));
    }
}
