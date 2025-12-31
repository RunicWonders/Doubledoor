# Doubledoor

一个轻量级的 Minecraft 双开门插件，专为木门设计。

## 功能特性

- **自动同步**: 点击一扇木门时，相邻且方向合法的木门会自动同步开启或关闭。
- **材质兼容性**: 支持配置是否允许不同材质的木门（如橡木门与深色橡木门）组成双开门。
- **红石支持**: 可选开启红石信号触发双开逻辑。
- **潜行保护**: 支持配置是否在潜行时禁用双开逻辑，方便精准操作。

## 配置文件 (config.yml)

```yaml
# 是否允许不同材质的木门进行双开
allow-different-materials: true

# 是否允许红石信号触发双开门
enable-redstone: false

# 是否允许潜行时双开门 (默认 false，即潜行时只操作单扇门)
allow-sneaking: false
```

## 技术规格

- **支持版本**: Minecraft 1.13+ (使用 BlockData API)
- **依赖环境**: Java 21+, Spigot/Paper API
- **项目包名**: `cn.lemwood`

## 开发与编译

项目使用 Maven 进行管理：

```bash
mvn clean package
```

编译后的插件将生成在 `target` 目录下。
