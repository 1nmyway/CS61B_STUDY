# Gitlet 本地文件系统 Push 功能使用指南

## 概述

为Gitlet项目添加了基于本地文件系统的push/pull功能，允许您将本地仓库推送到另一个本地目录作为"远程仓库"。

## 功能特性

- **本地远程仓库** - 使用本地文件系统作为远程存储
- **完整对象复制** - 复制提交、Blob等所有Gitlet对象
- **分支管理** - 支持远程分支引用管理
- **递归复制** - 自动复制提交历史和依赖对象
- **操作记录** - 所有push/pull操作记录到数据库

## 命令使用

### 1. 远程仓库管理

#### 添加远程仓库
```bash
java gitlet.Main remote add <远程名称> <本地路径>
```
示例：
```bash
java gitlet.Main remote add origin /path/to/remote/repo
java gitlet.Main remote add backup D:/backup/repo
```

#### 列出远程仓库
```bash
java gitlet.Main remote list
```

#### 移除远程仓库
```bash
java gitlet.Main remote remove <远程名称>
```

### 2. 推送和拉取

#### 推送到远程仓库
```bash
java gitlet.Main push <远程名称> <分支名>
```
示例：
```bash
java gitlet.Main push origin master
java gitlet.Main push backup main
```

#### 从远程仓库拉取
```bash
java gitlet.Main pull <远程名称> <分支名>
```
示例：
```bash
java gitlet.Main pull origin master
java gitlet.Main pull backup main
```

## 使用场景示例

### 场景1：创建备份仓库
```bash
# 1. 创建本地仓库
java gitlet.Main init
echo "Hello World" > hello.txt
java gitlet.Main add hello.txt
java gitlet.Main commit "Initial commit"

# 2. 创建远程备份目录
mkdir D:/backup
cd D:/backup
java gitlet.Main init

# 3. 回到原仓库，添加远程
cd /path/to/original/repo
java gitlet.Main remote add backup D:/backup

# 4. 推送到备份
java gitlet.Main push backup master
```

### 场景2：多机器同步
```bash
# 机器A：推送
java gitlet.Main remote add server /shared/network/drive/repo
java gitlet.Main push server master

# 机器B：拉取
java gitlet.Main remote add server /shared/network/drive/repo
java gitlet.Main pull server master
```

### 场景3：开发分支管理
```bash
# 创建开发分支
java gitlet.Main branch develop
java gitlet.Main checkout develop

# 开发并提交
echo "New feature" > feature.txt
java gitlet.Main add feature.txt
java gitlet.Main commit "Add new feature"

# 推送到远程
java gitlet.Main push origin develop

# 合并到主分支
java gitlet.Main checkout master
java gitlet.Main merge develop
java gitlet.Main push origin master
```

## 技术实现

### 远程仓库结构
```
远程目录/
├── .gitlet/
│   ├── objects/
│   │   ├── commit/     # 提交对象
│   │   └── blob/       # 文件对象
│   └── refs/           # 分支引用
└── 工作文件...
```

### 本地配置结构
```
.gitlet/
├── remotes/
│   └── <远程名称>/
│       ├── url         # 远程路径
│       └── refs/       # 远程分支引用
└── 其他Gitlet文件...
```

### 复制机制
1. **提交对象复制** - 复制当前提交到远程仓库
2. **Blob对象复制** - 复制提交相关的所有文件对象
3. **历史复制** - 递归复制父提交及其依赖
4. **引用更新** - 更新远程分支引用

## 注意事项

### 1. 远程路径要求
- 远程路径必须存在且可写
- 远程路径应该是Gitlet仓库（包含.gitlet目录）
- 支持相对路径和绝对路径

### 2. 冲突处理
- 推送时会覆盖远程仓库的相同提交
- 拉取时会覆盖本地仓库的相同提交
- 建议在推送前备份重要数据

### 3. 性能考虑
- 大型仓库推送可能较慢
- 网络共享驱动器可能影响性能
- 建议定期清理不需要的远程引用

## 高级用法

### 批量操作脚本
```bash
#!/bin/bash
# 自动备份脚本
java gitlet.Main remote add backup /backup/$(date +%Y%m%d)
java gitlet.Main push backup master
echo "备份完成: $(date)"
```

### 多远程仓库
```bash
# 添加多个远程仓库
java gitlet.Main remote add origin /shared/repo
java gitlet.Main remote add backup /backup/repo
java gitlet.Main remote add test /test/repo

# 推送到多个远程
java gitlet.Main push origin master
java gitlet.Main push backup master
java gitlet.Main push test master
```

这个本地文件系统push功能为Gitlet提供了完整的分布式版本控制能力，无需网络服务器即可实现仓库同步和备份！
