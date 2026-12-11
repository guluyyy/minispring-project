package edu.course.minispring.bean;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.aop.TraceSink;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.ScopeType;
import edu.course.minispring.scope.SingletonScope;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 职责：执行按需创建、构造器依赖递归、循环检测、生命周期、作用域选择和代理包装；内部递归不计外部访问次数。
 * 对应任务书：4.1—4.4、T01—T11、T13。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class DefaultBeanFactory implements BeanFactory {
    private final BeanDefinitionRegistry registry;
    private final ProxyFactory proxyFactory;
    private final SingletonScope singletons = new SingletonScope();
    private final PrototypeScope prototypes = new PrototypeScope();
    private final List<String> creating = new ArrayList<>();
    private final List<Object> initializedTargets = new ArrayList<>();

    public DefaultBeanFactory(BeanDefinitionRegistry registry, TraceSink sink) {
        this.registry = registry;
        this.proxyFactory = new ProxyFactory(sink);
    }

    /**
     * 按精确名称获取 Bean。创建路径在作用域策略之前检查：若 A 的构造器请求 B，
     * B 又请求 A，即使 A 尚未写入单例缓存，也能报告完整的 A→B→A 路径。
     * 对应 T01、T02、T03、T07；此内部方法不负责外部访问统计。
     */
    public Object getBean(String name) {
        // Registry 只接受显式登记的名称；这里不会因为缺少依赖就擅自 new 一个类。
        BeanDefinition definition = registry.byName(name);
        // creating 保存“当前线程正在创建的路径”，例如 [a,b]。再次请求 a 时，
        // 可以报 a -> b -> a；单例尚未放入缓存时尤其需要这个检查。
        if (creating.contains(name))
            throw new IllegalStateException("循环依赖: " + String.join(" -> ", creating) + " -> " + name);
        // 作用域是策略对象：工厂只提供创建动作，由策略决定缓存还是重新调用。
        Scope scope = definition.scope() == ScopeType.SINGLETON ? singletons : prototypes;
        // () -> create(definition) 是 Supplier lambda，传递“以后才执行”的动作。
        // 缓存命中时不会创建；prototype 则每次执行这个动作。
        return scope.get(name, () -> create(definition));
    }

    /**
     * 先按注册的实现类寻找可赋值候选，再检查最终暴露对象是否仍属于请求类型。
     * JDK 代理只实现接口，因此请求已代理 Bean 的具体实现类会得到明确错误。
     * 对应 T01、T05、T11。
     */
    public <T> T getBean(Class<T> type) {
        // isAssignableFrom 的方向是：请求类型 <- 已注册实现类。
        // 例如 VenueOperations.class 可以接收 VenueService.class，反过来不行。
        List<BeanDefinition> matches = registry.byType(type);
        if (matches.isEmpty())
            throw new IllegalArgumentException("缺失 Bean 类型: " + type.getName());
        if (matches.size() > 1)
            throw new IllegalArgumentException("Bean 类型歧义: " + type.getName());
        Object object = getBean(matches.get(0).name());
        // 候选按“实现类”筛出，但增强后对外对象可能是 JDK 接口代理。
        // type.isInstance 再检查最终对象，避免 ClassCastException 含糊地泄漏。
        if (!type.isInstance(object))
            throw new IllegalStateException("代理不能转换为实现类，请使用业务接口: " + type.getName());
        return type.cast(object);
    }

    /**
     * 统一创建流程：唯一 public 构造器 → 逐参数解析已注册依赖 → 实例化 → @Init
     * → 可选 JDK 代理 → 保存单例原始目标以便销毁。实例仅在整个流程成功后由 Scope
     * 缓存；finally 总是清除创建路径，保证失败后可重试。对应 T04—T08、T11。
     */
    private Object create(BeanDefinition definition) {
        // 入栈和 finally 退栈必须成对；构造、初始化、代理任一步失败都要复位。
        String name = definition.name();
        creating.add(name);
        try {
            // getConstructors() 只返回 public 构造器，符合任务书“恰好一个”的规则。
            // 不使用 getDeclaredConstructors()，避免把私有构造器也算进来。
            Constructor<?>[] constructors = definition.type().getConstructors();
            if (constructors.length != 1)
                throw new IllegalStateException("Bean 必须恰好有一个 public 构造器: " + name);
            Constructor<?> constructor = constructors[0];
            Parameter[] parameters = constructor.getParameters();
            Object[] args = new Object[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                // Parameter 保留参数类型和运行时注解。Qualifier 存在时按名称查找，
                // 否则按类型查找；两个分支最终都递归通过本工厂取得依赖。
                Parameter parameter = parameters[i];
                Class<?> type = parameter.getType();
                Qualifier qualifier = parameter.getAnnotation(Qualifier.class);
                if (type.isPrimitive() || type == String.class || type == Optional.class)
                    throw new IllegalStateException("不支持值或可选依赖: " + type);
                if (qualifier != null) {
                    BeanDefinition chosen = registry.byName(qualifier.value());
                    // 名称正确仍不够：选中的实现类必须能赋给当前构造器参数。
                    if (!type.isAssignableFrom(chosen.type()))
                        throw new IllegalStateException("Qualifier 类型不兼容: " + qualifier.value());
                    args[i] = getBean(chosen.name());
                } else
                    args[i] = getBean(type);
            }
            // newInstance(args) 的实参由容器解析，而不是业务模块自己 new 依赖。
            Object target = constructor.newInstance(args);
            // @Init 作用于原始目标；代理只负责对外调用，不代替目标生命周期。
            callLifecycle(target, Init.class);
            Object exposed = proxyFactory.wrap(target);
            // 缓存中是 exposed（可能为代理）；销毁列表中必须保留 target 本体。
            if (definition.scope() == ScopeType.SINGLETON)
                initializedTargets.add(target);
            return exposed;
        } catch (InvocationTargetException e) {
            // 构造器内部抛出的异常会被反射包装，保留根因便于定位业务构造失败。
            throw new IllegalStateException("创建 Bean 失败: " + name, e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("创建 Bean 失败: " + name, e);
        } finally {
            creating.remove(creating.size() - 1);
        }
    }

    /**
     * 只接受 public 无参 void 生命周期方法；在原始目标上调用，绝不在代理上调用。
     * 对应 @Init、@Destroy 及 T08。
     */
    private void callLifecycle(Object target, Class<? extends Annotation> annotation)
            throws InvocationTargetException, IllegalAccessException {
        // Class<? extends Annotation> 表示“某一种注解类型”，同一段逻辑可处理
        // @Init 和 @Destroy；getMethods() 仅遍历 public 方法。
        for (Method method : target.getClass().getMethods())
            if (method.isAnnotationPresent(annotation)) {
                if (method.getParameterCount() != 0 || method.getReturnType() != void.class
                        || !Modifier.isPublic(method.getModifiers()))
                    throw new IllegalStateException("生命周期方法必须是 public 无参 void: " + method);
                method.invoke(target);
            }
    }

    /**
     * 逆成功初始化顺序清理单例目标。一个 @Destroy 失败仍尝试其余目标，
     * 最后用受抑异常报告；prototype 不进入此列表。对应 T08。
     */
    public void destroy() {
        // 若 B 初始化时先创建 A，完成顺序是 A、B，销毁必须反过来先 B 后 A。
        RuntimeException failures = null;
        for (int i = initializedTargets.size() - 1; i >= 0; i--)
            try {
                callLifecycle(initializedTargets.get(i), Destroy.class);
            } catch (Exception e) {
                // addSuppressed 收集所有失败，但不阻止后续 Bean 的 @Destroy。
                if (failures == null)
                    failures = new IllegalStateException("销毁 Bean 失败");
                failures.addSuppressed(e);
            }
        initializedTargets.clear();
        singletons.clear();
        if (failures != null)
            throw failures;
    }
}
