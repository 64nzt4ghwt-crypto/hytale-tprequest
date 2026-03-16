package com.howlstudio.tprequest;

import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * TpRequestPlugin — Player-to-player teleport requests with accept/deny.
 *
 * Commands:
 *   /tpa <player>      — request to teleport TO that player
 *   /tpahere <player>  — request that player teleport TO YOU
 *   /tpaccept          — accept the pending request
 *   /tpdeny            — deny the pending request
 *   /tpback            — return to location before last teleport
 *
 * Requests expire after 60 seconds automatically.
 */
public final class TpRequestPlugin extends JavaPlugin {

    private TpRequestManager manager;
    private ScheduledExecutorService cleaner;

    public TpRequestPlugin(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        System.out.println("[TpRequest] Loading...");

        manager = new TpRequestManager();

        CommandManager cmd = CommandManager.get();
        cmd.register(new TpaCommand(manager));
        cmd.register(new TpahereCommand(manager));
        cmd.register(new TpacceptCommand(manager));
        cmd.register(new TpdenyCommand(manager));
        cmd.register(new TpBackCommand(manager));

        // Clean expired requests every 30 seconds
        cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "tprequest-cleaner");
            t.setDaemon(true);
            return t;
        });
        cleaner.scheduleAtFixedRate(manager::cleanExpired, 30, 30, TimeUnit.SECONDS);

        System.out.println("[TpRequest] Ready! Commands: /tpa /tpahere /tpaccept /tpdeny /tpback");
    }

    @Override
    protected void shutdown() {
        if (cleaner != null) cleaner.shutdownNow();
        System.out.println("[TpRequest] Stopped.");
    }
}
