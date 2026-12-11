package edu.course.minispring.scope;

import java.util.HashMap;
import java.util.Map;

/**
 * 职责：成功创建后缓存同名 Bean 的最终对外对象；失败不写入缓存。
 * 对应任务书：4.3、T02、T07。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class SingletonScope implements Scope {
    private final Map<String, Object> cache = new HashMap<>();

    /**
     * 4.3 / T02、T07：命中缓存则复用最终暴露对象；否则先完成创建，再写入缓存。
     * 创建时可能递归写入同一 Map，故不使用 computeIfAbsent；异常时不缓存半成品。
     */
    public Object get(String name, java.util.function.Supplier<Object> creator) {
        // Supplier<Object> 不是已经创建好的 Bean，而是“需要时调用 get()”的
        // 创建动作。只有缓存未命中才执行，体现 singleton 的按需创建。
        // 构造 A 时可能递归构造 B 并写入同一 Map；在 computeIfAbsent 的回调里
        // 修改 Map 会触发 ConcurrentModificationException，所以显式分两步。
        if (cache.containsKey(name))
            return cache.get(name);
        Object result = creator.get(); // 异常会直接退出，不会把失败对象放入缓存。
        cache.put(name, result);
        return result;
    }

    public void clear() {
        cache.clear();
    }
}
