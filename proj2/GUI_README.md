# Gitlet GUI 使用说明

## 概述
Gitlet GUI 是一个基于 Java Swing 的图形界面，提供类似 Git Bash 的交互体验，让用户可以通过图形界面操作 Gitlet 版本控制系统。

## 功能特性

### 主要功能
- **命令执行**: 在终端式界面中输入 Gitlet 命令
- **文件管理**: 可视化文件浏览器，显示文件状态、大小、修改时间
- **分支管理**: 显示当前分支和所有可用分支
- **快捷操作**: 提供常用命令的快捷按钮
- **命令历史**: 支持上下箭头键浏览命令历史

### 界面布局
- **顶部状态栏**: 显示当前分支和仓库状态
- **左侧文件浏览器**: 显示工作区文件列表，支持双击选择文件
- **右侧终端输出**: 显示命令执行结果，模拟终端体验
- **底部快捷按钮**: 提供常用命令的快速访问

## 使用方法

### 启动 GUI
```bash
# Windows
run_gui.bat

# Linux/macOS
./run_gui.sh

# 或者直接运行
java -cp . gitlet.GitletGUI
```

### 基本操作

#### 1. 初始化仓库
- 点击"初始化仓库"按钮，或在命令输入框输入 `init`

#### 2. 添加文件
- 在文件浏览器中双击文件，或在命令输入框输入 `add <文件名>`
- 支持多文件选择

#### 3. 提交更改
- 点击"提交更改"按钮，或在命令输入框输入 `commit "提交信息"`

#### 4. 查看状态
- 点击"查看状态"按钮，或在命令输入框输入 `status`

#### 5. 查看日志
- 点击"查看日志"按钮，或在命令输入框输入 `log`

#### 6. 分支操作
- 点击"创建分支"按钮，或在命令输入框输入 `branch <分支名>`
- 使用分支下拉框切换分支

### 支持的命令
- `init` - 初始化仓库
- `add <file>` - 添加文件到暂存区
- `commit <message>` - 提交更改
- `rm <file>` - 从暂存区移除文件
- `log` - 查看提交历史
- `global-log` - 查看全局日志
- `find <message>` - 查找提交
- `status` - 查看状态
- `checkout` - 检出文件或分支
- `branch <name>` - 创建分支
- `rm-branch <name>` - 删除分支
- `reset <commit>` - 重置到指定提交
- `merge <branch>` - 合并分支

### 快捷键
- **Enter**: 执行命令
- **↑/↓**: 浏览命令历史
- **Tab**: 自动补全（部分支持）

## 技术实现

### 架构设计
- **GitletGUI**: 主界面类，负责 UI 布局和事件处理
- **GitletGUIManager**: 管理器类，负责文件系统集成和状态管理
- **集成现有 Gitlet 核心**: 直接调用 `Main.main()` 执行命令

### 文件结构
```
proj2/
├── gitlet/
│   ├── GitletGUI.java          # 主 GUI 类
│   ├── GitletGUIManager.java   # GUI 管理器
│   ├── Main.java               # 原有命令行入口
│   └── ...                     # 其他 Gitlet 核心类
├── run_gui.bat                 # Windows 启动脚本
├── run_gui.sh                  # Linux/macOS 启动脚本
└── GUI_README.md               # 本说明文件
```

## 开发说明

### 编译和运行
```bash
# 编译所有 Java 文件
javac gitlet/*.java

# 运行 GUI
java -cp . gitlet.GitletGUI
```

### 自定义扩展
- 修改 `GitletGUI.java` 添加新的 UI 组件
- 修改 `GitletGUIManager.java` 添加新的文件管理功能
- 在 `setupEventHandlers()` 中添加新的事件处理逻辑

## 故障排除

### 常见问题
1. **GUI 无法启动**: 确保已安装 Java 运行环境
2. **命令执行失败**: 检查是否在正确的目录中运行
3. **文件列表为空**: 确保工作目录中有文件，且不是空的 Gitlet 仓库

### 调试模式
在命令前添加 `--debug` 参数可以启用调试输出：
```bash
java -cp . gitlet.GitletGUI --debug
```

## 未来改进
- 添加文件内容预览功能
- 支持拖拽文件到暂存区
- 添加图形化的提交历史可视化
- 支持主题切换（深色/浅色模式）
- 添加撤销/重做功能
