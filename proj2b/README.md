# WordNet 语义网络分析系统

基于 Princeton WordNet 和 Google NGrams 数据集的语义关系分析工具，实现了词汇下位词（Hyponym）查询与历史词频分析功能。

## 🌟 项目亮点

### 核心算法实现

**1. 图论算法 - BFS 遍历**
- 自主实现有向图数据结构（`Graph.java`）
- 使用广度优先搜索（BFS）遍历 WordNet 语义网络
- 高效查找所有可达的下位词节点

**2. 多词交集算法**
- 支持多个单词的下位词交集查询
- 使用 HashSet 实现 O(n) 时间复杂度的集合交集运算
- 结果按字典序排序输出

**3. Top-K 词频排序**
- 结合 Google NGrams 历史词频数据
- 实现基于词频的 Top-K 筛选算法
- 支持自定义时间范围（1400-2100年）的词频统计

### 数据结构设计

**TimeSeries 时间序列**
- 继承 TreeMap 实现有序时间序列存储
- 支持时间序列的加法、除法运算
- 实现防御性拷贝，保证数据不可变性

**WordNet 双向映射**
- `wordToSynsets`: 单词 → 同义词集ID列表
- `synsetToWords`: 同义词集ID → 单词列表
- 高效支持双向查询

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                    Web Interface                         │
│                  (ngordnet.html)                        │
└─────────────────────┬───────────────────────────────────┘
                      │ HTTP Request
┌─────────────────────▼───────────────────────────────────┐
│                 NgordnetServer                          │
│              (Spark Web Framework)                      │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│               HyponymsHandler                           │
│           (请求解析与响应处理)                            │
└──────────┬─────────────────────────────┬────────────────┘
           │                             │
┌──────────▼──────────┐      ┌───────────▼───────────┐
│      WordNet        │      │       NGramMap        │
│  ┌───────────────┐  │      │  ┌─────────────────┐  │
│  │    Graph      │  │      │  │   TimeSeries    │  │
│  │  (BFS遍历)    │  │      │  │  (词频统计)     │  │
│  └───────────────┘  │      │  └─────────────────┘  │
└─────────────────────┘      └───────────────────────┘
```

## 📁 项目结构

```
src/
├── main/
│   ├── Graph.java           # ⭐ 有向图实现 + BFS算法
│   ├── WordNet.java         # ⭐ 核心业务逻辑
│   ├── HyponymsHandler.java # HTTP请求处理器
│   └── Main.java            # 程序入口
├── ngrams/
│   ├── NGramMap.java        # ⭐ NGrams数据处理
│   └── TimeSeries.java      # ⭐ 时间序列数据结构
├── browser/
│   └── NgordnetServer.java  # Web服务器
└── plotting/
    └── Plotter.java         # 数据可视化
```

## 🔧 技术栈

- **语言**: Java
- **Web框架**: Spark Java
- **数据集**: Princeton WordNet + Google NGrams
- **数据结构**: HashMap, TreeMap, HashSet, LinkedList (Queue)

## 📊 功能演示

### 单词下位词查询
```
输入: dog
输出: [Canis_familiaris, basenji, beagle, boxer, chihuahua, collie, corgi, ...]
```

### 多词交集查询
```
输入: food, fruit
输出: 同时是 food 和 fruit 下位词的所有单词
```

### Top-K 词频查询
```
输入: words=dog, startYear=1900, endYear=2000, k=5
输出: 1900-2000年间使用频率最高的5个dog的下位词
```

## 🚀 运行方式

1. 确保已安装 Java 环境
2. 将数据文件放入 `data/` 目录
3. 运行 `Main.java`
4. 访问 `http://localhost:4567/ngordnet.html`

## 📚 课程信息

UC Berkeley CS61B - Data Structures (数据结构)

---

*本项目展示了图论算法、数据结构设计、文件I/O处理、Web服务开发等多方面的编程能力。*
