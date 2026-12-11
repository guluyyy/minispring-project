# MiniSpring 综合大作业

## 环境与构建

- JDK 21 或更高版本（编译目标为 Java 21）
- Maven 3.9 或兼容版本，首次构建需要访问 Maven Central
- 在本目录执行 `mvn clean verify`。测试在 `minispring-tests` 模块中，由 Surefire 执行。

## 两套业务演示

构建后，在项目根目录运行：

```powershell
java -cp "minispring-core/target/classes;demo-venue/target/classes" edu.course.venue.VenueDemo
java -cp "minispring-core/target/classes;demo-library/target/classes" edu.course.library.LibraryDemo
```

Linux/macOS 请将 classpath 分隔符 `;` 改为 `:`。也可用 `mvn -pl minispring-tests -am test` 运行两套业务的自动化验收。

## 结构

各职责均以独立 Java 文件实现；模块间只依赖 `minispring-core` 的公开类型，核心模块不导入业务包。

| 模块 | 包 | 职责 |
| --- | --- | --- |
| `minispring-core` | `annotation`、`bean`、`scope` | 注解、Bean 定义及创建、作用域规则 |
| `minispring-core` | `aop`、`metrics`、`context` | 代理和拦截链、获取统计、容器公开入口 |
| `demo-venue` | `api`、`service`、`store`、`notice` | 业务接口、登记流程、内存记录、模拟通知 |
| `demo-library` | `model`、`policy`、`store`、`workflow` | 领域对象与状态、借期策略、记录、借阅流程 |
| `demo-library` | `event`、`notice`、`command` | 成功事件监听、通知渠道、顺序命令队列 |
| `minispring-tests` | `CoreContainerTest` 等 | 容器、场地、图书、拓展功能测试与独立测试 Bean |

两个 `*Demo.java` 仅负责装配及命令行演示，不再承载业务类型定义。

## 代码注释与任务书编号

每个生产源码文件的类级 JavaDoc 标出职责、任务书章节及对应的 T/V/L/B 编号；复杂方法还说明执行顺序、状态不变式、异常处理和作用域边界。可从以下入口按任务书追踪：

任务说明直接写在各实现类和关键方法旁；计时拦截器的实际纳秒耗时可通过 `ListTraceSink.durationsNanos()` 检查。

| 任务书内容 | 主要源码入口 |
| --- | --- |
| T01—T08：注册、DI、作用域、生命周期 | `context/MiniApplicationContext.java`、`bean/DefaultBeanFactory.java`、`scope/` |
| T09—T11：JDK 代理与拦截链 | `aop/ProxyFactory.java`、`aop/MethodInvocation.java` |
| T12—T13：访问统计装饰器 | `metrics/MetricsBeanFactory.java` |
| T14、V01—V02：场地登记 | `demo-venue/.../service/VenueService.java` |
| T15—T18、B01—B07、L01—L08：图书业务 | `demo-library/.../workflow/AbstractBorrowWorkflow.java`、`model/Book.java`、`event/`、`notice/SmsNoticeAdapter.java` |
| 进阶选做 A、B | `command/CommandExecutor.java`、`context/MiniApplicationContext.scan()` |

## 边界与限制

仅支持一个 public 构造器、构造器注入、单线程、接口 JDK 代理与普通编译目录扫描。不扫描 JAR，不处理自调用增强；业务数据仅在内存中。短信和邮件均为模拟组件。代理 Bean 应按接口获取和注入。
