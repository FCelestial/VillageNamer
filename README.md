# VillageNamer

**自动为 Minecraft 村庄命名**，村民继承村庄名，支持自定义名称库与村民死亡广播。

## 功能

- 探测村庄结构（通过钟/方块检测），自动生成独特的村庄名
- 村民继承所在村庄的名字，形成「XX村的阿福」式命名
- 村民死亡广播（可配置影响范围）
- 名称库可自定义（幻想名/第一名/姓氏）
- 主城等屏蔽区域可不显示村庄提示（`village.no-display-zones`）
- 兜底扫描等调试日志默认关闭（`debug.logging`）

## 适用

- Paper / Leaf 1.21+ 服务端
- 纯插件，无硬依赖

## 用法

- `/village info` 查看当前所在村庄
- `/village toggle` 开关村庄名称显示
- `/village rename <名称>` 重命名当前村庄（需 `villagenamer.admin` 权限）
- 配置见 `config.yml`
