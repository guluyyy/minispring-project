package edu.course.minispring.context;

import edu.course.minispring.annotation.Component;
import edu.course.minispring.aop.ListTraceSink;
import edu.course.minispring.aop.TraceSink;
import edu.course.minispring.bean.BeanDefinitionRegistry;
import edu.course.minispring.bean.DefaultBeanFactory;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.metrics.MetricsBeanFactory;
import edu.course.minispring.scope.ScopeType;
import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;

/**
 * 职责：容器外观与状态入口；NEW 登记、RUNNING 获取、CLOSED 拒绝获取，负责关闭和限定目录扫描。
 * 对应任务书：3.1—3.2、4.1、4.5、T01、T08、T12—T13。
 * 边界：仅承担本类所述职责；与其他组件通过接口或构造器协作。
 */
public final class MiniApplicationContext implements AutoCloseable {
    private enum State {
        NEW, RUNNING, CLOSED
    }

    private State state = State.NEW;
    private final BeanDefinitionRegistry registry = new BeanDefinitionRegistry();
    private final DefaultBeanFactory factory;
    private final MetricsBeanFactory metrics;

    public MiniApplicationContext() {
        this(new ListTraceSink());
    }

    public MiniApplicationContext(TraceSink sink) {
        factory = new DefaultBeanFactory(registry, sink);
        metrics = new MetricsBeanFactory(factory);
    }

    /**
     * 仅在 NEW 状态保存 BeanDefinition，不调用构造器；真正创建由首次 getBean 触发。
     * 对应 3.1、T01—T02。
     */
    public void register(String name, Class<?> type, ScopeType scope) {
        require(State.NEW);
        registry.register(name, type, scope);
    }

    /** 切换到 RUNNING；不预创建单例。对应 4.1、T02。 */
    public void start() {
        require(State.NEW);
        state = State.RUNNING;
    }

    public Object getBean(String name) {
        require(State.RUNNING);
        // 只有应用显式调用 Context 才经过统计装饰器；工厂内部解析依赖不经过它。
        return metrics.getBean(name);
    }

    public <T> T getBean(Class<T> type) {
        require(State.RUNNING);
        return metrics.getBean(type);
    }

    /** 返回不可变统计快照；读取快照本身不计数。对应 4.5、T12—T13。 */
    public BeanAccessStats getBeanAccessStats() {
        return metrics.snapshot();
    }

    private void require(State expected) {
        if (state != expected)
            throw new IllegalStateException("容器状态为 " + state + "，要求 " + expected);
    }

    /** 幂等关闭：先拒绝后续获取，再逆序销毁成功创建的单例。对应 T08。 */
    public void close() {
        if (state == State.CLOSED)
            return;
        state = State.CLOSED;
        factory.destroy();
    }

    /**
     * 进阶选做 B：仅递归扫描普通编译目录中的 .class，识别直接标记 @Component
     * 的具体类，并按类名首字母小写注册为 singleton。扫描只产生定义，
     * 后续 DI、初始化与代理仍经过同一个 DefaultBeanFactory；不支持 JAR 扫描。
     */
    public void scan(String packageName) {
        // packageName 是 Java 包名，ClassLoader 查询资源时需要用 / 分隔路径。
        // 扫描仅在 NEW 状态可用，否则运行中的定义集合会突然变化。
        require(State.NEW);
        String path = packageName.replace('.', '/');
        try {
            // 同一包可能出现在多个编译输出目录中，所以用 Enumeration 逐个处理。
            // 这里不是 Spring 的组件扫描器，只支持普通文件系统目录。
            Enumeration<URL> roots = Thread.currentThread().getContextClassLoader().getResources(path);
            while (roots.hasMoreElements()) {
                URL root = roots.nextElement();
                // JAR 的协议是 jar，不在任务书限定的扫描范围内。
                if (!root.getProtocol().equals("file"))
                    continue;
                Path base = Paths.get(root.toURI());
                // Files.walk 返回需要关闭的 Stream；try-with-resources 保证句柄释放。
                try (var files = Files.walk(base)) {
                    for (Path file : files.filter(p -> p.toString().endsWith(".class")).toList()) {
                        // 相对路径转换成全限定类名：sub/Foo.class -> 包名.sub.Foo。
                        String suffix = base.relativize(file).toString().replace(File.separatorChar, '.');
                        String className = packageName + "." + suffix.substring(0, suffix.length() - 6);
                        // 第二个参数 false：加载类元数据但不触发静态初始化；扫描阶段
                        // 不应产生业务副作用，也不应该创建 Bean 实例。
                        Class<?> type = Class.forName(className, false,
                                Thread.currentThread().getContextClassLoader());
                        // 只识别类上直接标记的 @Component，且过滤接口和抽象类。
                        if (type.isAnnotationPresent(Component.class) && !type.isInterface()
                                && !Modifier.isAbstract(type.getModifiers())) {
                            String simple = type.getSimpleName();
                            // 复用显式 register：扫描和手工注册走同一个 BeanDefinitionRegistry，
                            // 因而重名、作用域和后续 DI/AOP 规则完全一致。
                            register(Character.toLowerCase(simple.charAt(0)) + simple.substring(1), type,
                                    ScopeType.SINGLETON);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("扫描失败: " + packageName, e);
        }
    }
}
