package pl.utility;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class LogoutSpots {
    public record Spot(String name, Box box) {}

    public static final Map<UUID, Spot> spots = new LinkedHashMap<>();
    private static final Map<UUID, Spot> seen = new HashMap<>();
    private static ClientWorld lastWorld;

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null || mc.getNetworkHandler() == null) {
            seen.clear();
            spots.clear();
            lastWorld = null;
            return;
        }
        if (mc.world != lastWorld) {
            seen.clear();
            spots.clear();
            lastWorld = mc.world;
        }
        if (!Config.logoutSpots) {
            seen.clear();
            spots.clear();
            return;
        }
        Set<UUID> now = new HashSet<>();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            now.add(p.getUuid());
            seen.put(p.getUuid(), new Spot(p.getName().getString(), p.getBoundingBox()));
            spots.remove(p.getUuid());
        }
        Iterator<Map.Entry<UUID, Spot>> it = seen.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Spot> e = it.next();
            if (!now.contains(e.getKey())) {
                // zniknal z listy graczy = wylogowal sie (a nie tylko wyszedl poza zasieg)
                if (mc.getNetworkHandler().getPlayerListEntry(e.getKey()) == null) {
                    spots.put(e.getKey(), e.getValue());
                }
                it.remove();
            }
        }
    }
}
