package ru.orange.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Выбирает ближайшую живую цель и включает для неё штатный контур Minecraft.
 * Изменение применяется только к клиентской копии сущности.
 */
public final class TargetManager {
    private static final Map<Player, Boolean> PREVIOUS_GLOW = new IdentityHashMap<>();
    private static Player target;

    private TargetManager() {}

    public static void tick(Minecraft client) {
        if (client.level == null || client.player == null || !ClientConfig.targetEspEnabled) {
            clear();
            return;
        }

        Player next = null;
        double bestDistanceSquared = ClientConfig.range * ClientConfig.range;

        for (Player candidate : client.level.players()) {
            if (candidate == client.player || !candidate.isAlive() || candidate.isSpectator()) {
                continue;
            }

            double distanceSquared = client.player.distanceToSqr(candidate);
            if (distanceSquared < bestDistanceSquared) {
                bestDistanceSquared = distanceSquared;
                next = candidate;
            }
        }

        if (target != next) {
            restore(target);
            target = next;
        }

        if (target == null || !ClientConfig.targetHighlight) {
            restore(target);
        } else {
            // Сохраняем исходное состояние каждый раз перед первым включением контура.
            PREVIOUS_GLOW.putIfAbsent(target, target.isCurrentlyGlowing());
            target.setGlowingTag(true);
        }
    }

    private static void restore(Player player) {
        if (player == null) return;
        Boolean previous = PREVIOUS_GLOW.remove(player);
        if (previous != null) player.setGlowingTag(previous);
    }

    public static Player getTarget() {
        return target;
    }

    public static void clear() {
        restore(target);
        target = null;
        for (Map.Entry<Player, Boolean> entry : PREVIOUS_GLOW.entrySet()) {
            entry.getKey().setGlowingTag(entry.getValue());
        }
        PREVIOUS_GLOW.clear();
    }
}
