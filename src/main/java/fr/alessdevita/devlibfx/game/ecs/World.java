package fr.alessdevita.devlibfx.game.ecs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Minimal ECS World:
 * - entities are long ids
 * - components are stored by type -> (entityId -> component)
 *
 * This is intentionally dependency-free and "good enough" for JavaFX games/tools.
 */
public class World {

    private final AtomicLong nextId = new AtomicLong(1L);
    private final Set<Long> alive = new HashSet<>();
    private final Map<Class<?>, Map<Long, Object>> stores = new HashMap<>();
    private final Map<Class<?>, Object> resources = new HashMap<>();

    public Entity create() {
        long id = nextId.getAndIncrement();
        alive.add(id);
        return new Entity(id);
    }

    public boolean isAlive(long entityId) {
        return alive.contains(entityId);
    }

    public void destroy(long entityId) {
        if (!alive.remove(entityId)) return;
        for (Map<Long, Object> m : stores.values()) {
            m.remove(entityId);
        }
    }

    public void clear() {
        alive.clear();
        stores.clear();
        resources.clear();
    }

    public <T extends Component> void put(long entityId, T component) {
        Objects.requireNonNull(component, "component");
        if (!alive.contains(entityId)) throw new IllegalArgumentException("entity not alive: " + entityId);
        stores.computeIfAbsent(component.getClass(), k -> new HashMap<>()).put(entityId, component);
    }

    public <T extends Component> void remove(long entityId, Class<T> type) {
        Objects.requireNonNull(type, "type");
        Map<Long, Object> m = stores.get(type);
        if (m != null) m.remove(entityId);
    }

    @SuppressWarnings("unchecked")
    public <T extends Component> T get(long entityId, Class<T> type) {
        Objects.requireNonNull(type, "type");
        Map<Long, Object> m = stores.get(type);
        if (m == null) return null;
        return (T) m.get(entityId);
    }

    public <T extends Component> boolean has(long entityId, Class<T> type) {
        return get(entityId, type) != null;
    }

    /**
     * Iterates entity ids that have ALL specified component types.
     */
    public Iterable<Long> entitiesWith(Class<? extends Component>... types) {
        if (types == null || types.length == 0) return Collections.unmodifiableSet(alive);

        // Choose the smallest store as base for filtering.
        List<Class<? extends Component>> list = new ArrayList<>();
        Collections.addAll(list, types);
        list.sort(Comparator.comparingInt(t -> stores.getOrDefault(t, Map.of()).size()));

        Map<Long, Object> base = stores.get(list.get(0));
        if (base == null || base.isEmpty()) return List.of();

        List<Long> result = new ArrayList<>();
        for (Long id : base.keySet()) {
            if (!alive.contains(id)) continue;
            boolean ok = true;
            for (int i = 1; i < list.size(); i++) {
                Map<Long, Object> m = stores.get(list.get(i));
                if (m == null || !m.containsKey(id)) {
                    ok = false;
                    break;
                }
            }
            if (ok) result.add(id);
        }
        return result;
    }

    /**
     * Resource = singleton component not attached to an entity.
     */
    public <T> void putResource(Class<T> type, T value) {
        Objects.requireNonNull(type, "type");
        resources.put(type, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getResource(Class<T> type) {
        Objects.requireNonNull(type, "type");
        return (T) resources.get(type);
    }
}

