# Generic SPI Framework

> 一个生产级的通用 SPI 扩展框架，借鉴 Dubbo SPI 设计思想，提供灵活的扩展点管理能力

## 项目背景

在微服务架构中，经常需要支持多种实现方式的动态切换（如多支付渠道、多消息队列、多存储引擎）。传统的 if-else 或策略模式存在以下问题：
- 扩展点分散，难以统一管理
- 新增实现需要修改主流程代码
- 缺乏统一的选择和回退机制

本框架提供了一套通用的 SPI 扩展机制，实现了：
- **零侵入扩展**：新增实现无需修改框架代码
- **多维度选择**：支持按名称、分组、标签灵活匹配
- **启动期校验**：冲突检测、fail-fast，避免运行时错误
- **Spring 无缝集成**：自动装配、依赖注入、AOP 支持

## 核心特性

### 1. 灵活的扩展元数据
```java
@Extension(
    name = "alipay",           // 扩展名称
    group = "payment",         // 分组
    tags = {"online", "qr"},   // 标签
    order = 100,               // 优先级
    defaultExtension = true    // 默认扩展
)
```

### 2. 多种选择策略
- **精确匹配**：`getByKey(ExtensionKey.of("payment", "alipay"))`
- **名称匹配**：`getByName("alipay")`
- **标签匹配**：`getByTag("online")` - 返回所有匹配标签的扩展
- **默认回退**：未找到时自动返回 defaultExtension=true 的扩展

### 3. 启动期冲突检测
- 重复扩展名检测
- 重复 (group, name) 组合检测
- 多个默认扩展冲突检测
- 启动失败，避免运行时踩坑

### 4. 性能优化
- **启动期注册**：一次性解析元数据，构建不可变注册表
- **运行期查表**：热路径仅 Map 查找，无反射、无类路径扫描
- **懒加载支持**：使用 ServiceLoader.stream() 避免提前实例化

### 5. 扩展点自动包装（Wrapper）
借鉴 Dubbo SPI Wrapper 机制，通过装饰器模式为扩展添加横切关注点：

```java
@Extension(name = "logging", wrapper = true)
public class LoggingWrapper implements MessageFormatter {
    private final MessageFormatter delegate;
    
    public LoggingWrapper(MessageFormatter delegate) {
        this.delegate = delegate;
    }
    
    @Override
    public String format(String message) {
        System.out.println("[LOG] Before: " + message);
        String result = delegate.format(message);
        System.out.println("[LOG] After: " + result);
        return result;
    }
}
```

**特性：**
- 自动识别 `wrapper = true` 的扩展
- 按顺序包装所有非 Wrapper 扩展
- 支持多层 Wrapper 链式包装
- 零侵入添加日志、监控、缓存、异常处理

### 6. 扩展点自动激活（Activate）
根据运行时上下文自动激活符合条件的扩展，适用于过滤器链、拦截器链等场景：

```java
@Extension(name = "auth", group = "filter")
@Activate(group = {"consumer"}, order = 100)
public class AuthFilter implements Filter {
    @Override
    public String filter(String input) {
        // 仅在 consumer 端激活
        return input;
    }
}

// 使用
List<Filter> filters = registry.getActivated(Map.of("group", "consumer"));
```

**特性：**
- 按 `group` 激活：consumer/provider 分组过滤
- 按 `value` 激活：根据参数键存在性激活（如 cache.enabled）
- 组合激活：同时满足 group 和 value 条件
- 自动排序：按 `order` 字段排序，构建有序过滤链

### 7. 自适应扩展（Adaptive）
运行时根据参数动态选择扩展实现，无需硬编码：

```java
public interface Protocol {
    @Adaptive({"protocol"})
    String send(Map<String, String> params, String message);
}

// 使用
Protocol adaptive = registry.getAdaptive();
adaptive.send(Map.of("protocol", "http"), "data");    // 自动路由到 HttpProtocol
adaptive.send(Map.of("protocol", "dubbo"), "data");   // 自动路由到 DubboProtocol
```

**特性：**
- JDK 动态代理：拦截方法调用，提取参数
- 多参数名优先级：`@Adaptive({"protocol", "p"})` 按顺序查找
- 参数缺失检测：未找到参数或扩展时抛出 IllegalArgumentException
- 适用场景：协议自适应、路由策略、负载均衡算法动态选择

## 技术架构

### 核心模块
```
payment-spi-suite/
├── payment-spi-core              # 框架核心
│   ├── annotation/               # @SPI, @Extension 注解
│   ├── loader/                   # ExtensionLoader（ServiceLoader 集成）
│   ├── registry/                 # ExtensionRegistry（路由与选择）
│   ├── factory/                  # ExtensionFactory（实例创建）
│   └── exception/                # 异常体系
├── payment-spi-spring-boot-starter  # Spring Boot 集成
│   ├── autoconfigure/            # 自动装配
│   └── spring/                   # SpringBeanExtensionFactory（AOP 支持）
└── examples/                     # 示例项目
    ├── generic-demo/             # 通用示例（MessageFormatter）
    └── payment-channels/         # 支付渠道示例
```

### 设计亮点

**1. 双通道发现机制**
- JDK ServiceLoader：脱离 Spring 可独立使用
- Spring Bean 扫描：优先复用容器中的 Bean，保留依赖注入和 AOP

**2. 不可变注册表**
- 启动期构建，运行期只读
- 线程安全，无锁查询

**3. 异常体系**
- ExtensionLoadException：加载失败
- ExtensionNotFoundException：扩展未找到
- DuplicateExtensionException：冲突检测

## 快速开始

### 1. 定义 SPI 接口
```java
@SPI
public interface MessageFormatter {
    String format(String message);
}
```

### 2. 实现扩展
```java
@Extension(name = "json", group = "formatter", tags = {"structured"})
public class JsonFormatter implements MessageFormatter {
    @Override
    public String format(String message) {
        return "{\"message\":\"" + message + "\"}";
    }
}
```

### 3. 配置 ServiceLoader
创建 `META-INF/services/com.company.demo.MessageFormatter`：
```
com.company.demo.JsonFormatter
```

### 4. 使用框架
```java
ExtensionLoader loader = new ExtensionLoader(new DefaultExtensionFactory());
List<ExtensionDescriptor<MessageFormatter>> descriptors = loader.load(MessageFormatter.class);
ExtensionRegistry<MessageFormatter> registry = new ExtensionRegistry<>(MessageFormatter.class, descriptors);

// 按名称选择
MessageFormatter json = registry.getByName("json");
System.out.println(json.format("Hello")); // {"message":"Hello"}

// 按标签选择
List<MessageFormatter> structured = registry.getByTag("structured");
```

## Spring Boot 集成

### 添加依赖
```xml
<dependency>
    <groupId>com.company.payment</groupId>
    <artifactId>payment-spi-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 自动装配
框架自动注册 `ExtensionFactory` 和 `ExtensionLoader`，Spring Bean 扩展自动发现。

```java
@Component
@Extension(name = "xml", group = "formatter")
public class XmlFormatter implements MessageFormatter {
    // 支持依赖注入和 AOP
}
```

## 技术栈

- **Java 17**：Record、Stream API
- **Spring Boot 3.3.2**：自动装配、AOP
- **JUnit 5**：单元测试
- **SLF4J 2.0.9**：日志支持（optional）

## 测试覆盖

- ✅ ExtensionLoader 加载与排序
- ✅ ExtensionRegistry 多维度选择
- ✅ 默认扩展回退
- ✅ 冲突检测（重复名称、重复键、多个默认）
- ✅ Wrapper 自动包装机制
- ✅ Activate 条件激活（group/value/组合/排序）
- ✅ Adaptive 自适应扩展（动态路由/参数提取/异常处理）
- ✅ Spring Boot 自动装配
- ✅ AOP 代理支持

## 应用场景

- 多支付渠道接入（支付宝、微信、银联）
- 多消息队列切换（Kafka、RabbitMQ、RocketMQ）
- 多存储引擎支持（MySQL、MongoDB、Redis）
- 多云厂商适配（阿里云、腾讯云、AWS）

## 项目亮点

1. **架构设计**：借鉴 Dubbo SPI 核心机制，简化为适合业务场景的轻量级实现
2. **Wrapper 机制**：装饰器模式实现扩展点自动包装，零侵入添加横切关注点
3. **Activate 机制**：条件激活实现过滤器链自动组装，支持 group/value 组合匹配
4. **Adaptive 机制**：JDK 动态代理实现运行时自适应扩展选择，参数驱动路由
5. **性能优化**：启动期注册 + 运行期查表，热路径 < 1ms
6. **工程实践**：单元测试覆盖核心场景、完善异常体系、详细文档
7. **Spring 集成**：无缝支持依赖注入、AOP、事务

查看 `examples/` 目录获取完整示例。