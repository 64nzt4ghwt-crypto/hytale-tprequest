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

/** /tpahere <player> — request that player to teleport HERE */
public class TpahereCommand extends AbstractPlayerCommand {
    private final TpRequestManager manager;

    public TpahereCommand(TpRequestManager manager) {
        super("tpahere", "Request a player to teleport to you. Usage: /tpahere <player>");
        this.manager = manager;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        UUID fromUuid = playerRef.getUuid();
        String fromName = playerRef.getUsername() != null ? playerRef.getUsername() : "Someone";

        String input = ctx.getInputString().trim();
        String[] parts = input.split("\\s+");
        if (parts.length < 2) { playerRef.sendMessage(Message.raw("§cUsage: /tpahere <player>")); return; }

        String targetName = parts[1];
        PlayerRef targetRef = Universe.get().getPlayerByUsername(targetName, NameMatching.EXACT);
        if (targetRef == null) {
            playerRef.sendMessage(Message.raw("§c[TpRequest] Player not found: §f" + targetName));
            return;
        }

        UUID toUuid = targetRef.getUuid();
        if (toUuid == null) return;

        // Stored in target's slot — target is the one accepting
        manager.sendRequest(fromUuid, fromName, toUuid, targetName, TpRequestManager.RequestType.HERE);

        playerRef.sendMessage(Message.raw("§a[TpRequest] §fRequested §e" + targetName + " §fto teleport to you."));
        targetRef.sendMessage(Message.raw("§6[TpRequest] §e" + fromName + " §frequests you to teleport to them."));
        targetRef.sendMessage(Message.raw("§7  /tpaccept §fto teleport, §7/tpdeny §fto decline."));
    }
}
