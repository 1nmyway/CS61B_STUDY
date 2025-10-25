# Gitlet 数据库功能使用指南

## 概述

为Gitlet项目添加了SQLite数据库支持，包含两个主要功能：
1. **用户操作记录** - 记录所有Gitlet操作
2. **文件热度统计** - 跟踪文件访问频率和热度

## 数据库表结构

### 1. 用户操作记录表 (user_operations)
```sql
CREATE TABLE user_operations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    operation_type TEXT NOT NULL,        -- 操作类型 (init, add, commit, etc.)
    operation_details TEXT,              -- 操作详情
    file_name TEXT,                      -- 相关文件名
    commit_id TEXT,                      -- 提交ID
    branch_name TEXT,                    -- 分支名
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
    user_name TEXT DEFAULT 'anonymous'
);
```

### 2. 文件热度表 (file_heat)
```sql
CREATE TABLE file_heat (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    file_name TEXT NOT NULL,             -- 文件名
    file_path TEXT,                     -- 文件路径
    access_count INTEGER DEFAULT 0,     -- 访问次数
    last_accessed DATETIME,             -- 最后访问时间
    last_modified DATETIME,             -- 最后修改时间
    file_size INTEGER,                  -- 文件大小
    heat_score REAL DEFAULT 0.0,        -- 热度分数
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

## 新增命令

### 1. 查看统计信息
```bash
java gitlet.Main stats
```
显示文件统计信息，包括总文件数、总访问次数、平均热度等。

### 2. 查看热门文件
```bash
java gitlet.Main hot-files
```
显示热度最高的10个文件，按热度分数排序。

### 3. 查看操作历史
```bash
java gitlet.Main history
```
显示最近20条用户操作记录。

## 功能特性

### 自动记录
- 所有Gitlet操作都会自动记录到数据库
- 文件操作会自动更新文件热度
- 热度分数基于访问次数和文件大小计算

### 热度计算算法
```
热度分数 = 访问次数 × 10 - 文件大小(MB)
```

### 数据持久化
- 数据库文件：`gitlet.db`
- 数据在Gitlet初始化时自动创建
- 支持跨会话数据保持

## 使用示例

```bash
# 初始化仓库（自动创建数据库）
java gitlet.Main init

# 添加文件（自动记录操作和更新热度）
java gitlet.Main add README.md
java gitlet.Main add src/Main.java

# 提交（记录提交操作）
java gitlet.Main commit "Initial commit"

# 查看统计信息
java gitlet.Main stats

# 查看热门文件
java gitlet.Main hot-files

# 查看操作历史
java gitlet.Main history
```

## 技术实现

### 数据库连接
- 使用SQLite JDBC驱动
- 连接字符串：`jdbc:sqlite:gitlet.db`
- 自动初始化表结构

### 集成点
- `Repository.init()` - 初始化数据库
- `Repository.add()` - 记录操作和更新热度
- 其他Gitlet操作可以类似集成

### 性能考虑
- 使用PreparedStatement防止SQL注入
- 数据库操作异步执行，不影响主功能
- 支持大量文件的高效查询

## 扩展功能

可以进一步扩展的功能：
1. 用户行为分析
2. 文件依赖关系跟踪
3. 代码质量指标
4. 团队协作统计
5. 自动化报告生成
