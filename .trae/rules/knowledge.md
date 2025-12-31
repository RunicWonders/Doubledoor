# 知识点

- Minecraft 1.13+ 使用 `BlockData` 系统处理方块状态。
- `Door` 接口（继承自 `Bisected`, `Directional`, `Openable`）用于控制门的状态。
- 双开门的判定逻辑：
    1. 检查点击的方块是否为木门。
    2. 获取该门的 `BlockData`（判断是左开还是右开，朝向等）。
    3. 寻找相邻的、具有相同朝向但开合方向相反（Hinge）的木门。
    4. 同步两扇门的 `open` 状态。
