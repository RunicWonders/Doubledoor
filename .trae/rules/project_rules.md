# 项目规则

- 目标：双开门插件 (Doubledoor)
- 包名：`cn.lemwood`
- 核心功能：优化木门操作。当两个木门排在一起且位置方向合法时，点击一个门自动同步操作另一个门。
- 配置项：
    - `allow-different-materials`: 是否允许不同材质的木门进行双开（默认为 true）。
    - `enable-redstone`: 是否允许红石信号触发双开门（默认为 false）。
    - `allow-sneaking`: 是否允许玩家在潜行时触发双开门（默认为 false）。
- 适用范围：仅针对木门。
- API 版本：1.13+。
- 编译环境：Maven (E:\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin), Java 21+。
