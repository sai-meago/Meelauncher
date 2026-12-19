# MeeLauncher

[![Build](https://github.com/sai-meago/MeeLauncher/actions/workflows/build.yml/badge.svg)](https://github.com/sai-meago/MeeLauncher/actions/workflows/build.yml)

Meego (N9 / Harmattan) 风格的安卓启动器，为 BlackBerry KEY2 物理全键盘打造。

## 三视图（同 N9）

- **事件流**：系统通知按时间汇成时间线（需授予「通知使用权」）
- **应用网格**：无抽屉、按名排序、字母索引（默认页）
- **后台卡片**：最近任务轮播，卡片上甩关闭

## KEY2 键盘导航

| 按键 | 功能 |
|---|---|
| 字母 A–Z | 网格按字母直跳 |
| 空格 | 网格翻页 |
| Sym | 跳事件流 |
| 触摸板 | 网格滚动 / 左右滑切页 |

## 状态

MVP：三视图 + 键盘导航 + 深色主题。
规划：长按排序、通知流内回复（RemoteInput）、卡片快照替代方案。
不做：锁屏、全局边缘手势（系统不开放）。

## 安装（KEY2 侧载）

1. 安装 CI 产出的 `app-debug.apk`。
2. 第一次按 Home：系统弹「选择主屏幕应用」→ 选 MeeLauncher，**先点「仅此一次」试用**，别急设默认。
3. 事件流：设置 → 应用 → 特殊权限 → **通知使用权** → 允许 MeeLauncher。
4. 后台卡片：设置 → 应用 → 特殊权限 → **使用情况访问权限** → 允许 MeeLauncher（Android 5+ 第三方拿不到最近任务快照，卡片用「图标 + 名称」呈现）。

## 已知限制

- 后台卡片不能真正结束别的应用任务（`removeTask` 是隐藏 API），上甩只从列表移除。
- 卡片没有应用截图（系统不向非系统桌面提供任务缩略图）。
