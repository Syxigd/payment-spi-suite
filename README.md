# Generic SPI Framework

通用 SPI 扩展框架，支持按名称、分组、标签灵活选择扩展实现。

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

MessageFormatter formatter = registry.getByName("json");
System.out.println(formatter.format("Hello"));
```

## 核心概念

### @Extension 注解
- `name`: 扩展名称（必填）
- `group`: 分组（可选）
- `tags`: 标签数组（可选）
- `order`: 排序（数值越大优先级越高）
- `defaultExtension`: 是否为默认扩展

### 选择策略
- **按键精确匹配**: `registry.getByKey(ExtensionKey.of("group", "name"))`
- **按名称匹配**: `registry.getByName("json")`
- **按标签匹配**: `registry.getByTag("structured")`
- **默认回退**: 未找到时返回 defaultExtension=true 的扩展

## Spring Boot 集成

添加依赖：
```xml
<dependency>
    <groupId>com.company.payment</groupId>
    <artifactId>payment-spi-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

框架自动装配 `ExtensionFactory` 和 `ExtensionLoader`，Spring Bean 扩展自动注册。

## 示例

查看 `examples/generic-demo` 获取完整示例。

