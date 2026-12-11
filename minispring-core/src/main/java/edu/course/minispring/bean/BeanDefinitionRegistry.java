package edu.course.minispring.bean;

import edu.course.minispring.scope.ScopeType;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 职责：按名称保存唯一 Bean 定义，提供精确名称和可赋值类型候选查询。
 * 对应任务书：3.1、4.1、T01、T05—T06。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class BeanDefinitionRegistry {
    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    /**
     * 任务书 3.1 / T01：只保存定义，不实例化；先拒绝空名、重名和不可实例化的类型。
     * 重名在登记当下报错，避免后续查找结果取决于注册顺序。
     */
    public void register(String name, Class<?> type, ScopeType scope) {
        // 此处只保存元数据；构造器、@Init 和代理均留到首次获取时处理。
        Objects.requireNonNull(name);
        Objects.requireNonNull(type);
        Objects.requireNonNull(scope);
        if (name.isBlank() || definitions.containsKey(name))
            throw new IllegalArgumentException("Bean 名称无效或重复: " + name);
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers()))
            throw new IllegalArgumentException("Bean 必须是具体类: " + type);
        definitions.put(name, new BeanDefinition(name, type, scope));
    }

    /** 4.1 / T01：名称必须精确匹配，未注册时立即报缺失，不自动发现类。 */
    public BeanDefinition byName(String name) {
        BeanDefinition result = definitions.get(name);
        if (result == null)
            throw new IllegalArgumentException("缺失 Bean: " + name);
        return result;
    }

    /** 4.1 / T05：返回实现类可赋值给请求类型的所有候选；歧义由工厂判定。 */
    public List<BeanDefinition> byType(Class<?> type) {
        return definitions.values().stream().filter(d -> type.isAssignableFrom(d.type())).toList();
    }
}
