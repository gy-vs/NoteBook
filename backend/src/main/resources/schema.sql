-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 分类表
CREATE TABLE IF NOT EXISTS category (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(50) NOT NULL,
    color VARCHAR(20) DEFAULT '#6366F1',
    icon VARCHAR(50) DEFAULT 'Folder',
    sort_order INTEGER DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 标签表
CREATE TABLE IF NOT EXISTS tag (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(50) NOT NULL,
    color VARCHAR(20) DEFAULT '#6366F1',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 笔记表
CREATE TABLE IF NOT EXISTS note (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    category_id INTEGER,
    is_pinned INTEGER DEFAULT 0,
    is_favorited INTEGER DEFAULT 0,
    is_archived INTEGER DEFAULT 0,
    is_deleted INTEGER DEFAULT 0,
    is_private INTEGER DEFAULT 0,
    deleted_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL
);

-- 私密日记配置表
CREATE TABLE IF NOT EXISTS private_config (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    password VARCHAR(100) NOT NULL,
    failed_attempts INTEGER DEFAULT 0,
    is_locked INTEGER DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 笔记-标签关联表
CREATE TABLE IF NOT EXISTS note_tag (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    note_id INTEGER NOT NULL,
    tag_id INTEGER NOT NULL,
    FOREIGN KEY (note_id) REFERENCES note(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tag(id) ON DELETE CASCADE,
    UNIQUE(note_id, tag_id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_note_category ON note(category_id);
CREATE INDEX IF NOT EXISTS idx_note_deleted ON note(is_deleted);
CREATE INDEX IF NOT EXISTS idx_note_pinned ON note(is_pinned);
CREATE INDEX IF NOT EXISTS idx_note_favorited ON note(is_favorited);
CREATE INDEX IF NOT EXISTS idx_note_archived ON note(is_archived);
CREATE INDEX IF NOT EXISTS idx_note_private ON note(is_private);
CREATE INDEX IF NOT EXISTS idx_note_tag_note ON note_tag(note_id);
CREATE INDEX IF NOT EXISTS idx_note_tag_tag ON note_tag(tag_id);

-- 插入私密日记默认配置（默认密码: 123456）
INSERT OR IGNORE INTO private_config (id, password, failed_attempts, is_locked) VALUES 
(1, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ842iVTy0g7nqCIci/96h6VrK2R5qO', 0, 0);

-- 插入默认分类和初始化分类
INSERT OR IGNORE INTO category (id, name, color, icon, sort_order) VALUES 
(1, '默认', '#6366F1', 'Folder', 0),
(2, '工作', '#3B82F6', 'Briefcase', 1),
(3, '学习', '#10B981', 'BookOpen', 2),
(4, '生活', '#F59E0B', 'Home', 3),
(5, '灵感', '#8B5CF6', 'Lightbulb', 4);

-- 插入初始化标签
INSERT OR IGNORE INTO tag (id, name, color) VALUES 
(1, '重要', '#F43F5E'),
(2, '待办', '#F59E0B'),
(3, '学习笔记', '#10B981'),
(4, '工作记录', '#3B82F6'),
(5, '创意想法', '#8B5CF6');

-- 插入初始化笔记（分布在最近7天内创建）
INSERT OR IGNORE INTO note (id, title, content, category_id, is_pinned, is_favorited, is_archived, is_deleted, created_at, updated_at) VALUES 
(1, '欢迎使用 NoteBook', '这是一个功能强大的个人笔记管理系统！

主要功能：
• 创建、编辑、删除笔记
• 分类管理和标签系统
• 收藏和置顶功能
• 归档和回收站
• 深色模式支持

开始记录你的想法吧！', 1, 1, 1, 0, 0, datetime('now'), datetime('now')),

(2, '工作计划 - 本周任务', '本周任务清单

1. 完成项目需求文档
2. 参加周三的产品评审会议
3. 修复系统中发现的 Bug
4. 准备周五的工作汇报

注意：优先处理紧急任务', 2, 0, 0, 0, 0, datetime('now'), datetime('now')),

(3, 'Vue 3 学习笔记', 'Vue 3 核心特性

Composition API
• setup() 函数
• ref 和 reactive
• computed 和 watch

新特性
• Teleport 组件
• Suspense 异步组件
• Fragment 多根节点

性能优化
• Tree-shaking 支持
• 更快的虚拟 DOM
• 更小的打包体积', 3, 0, 1, 0, 0, datetime('now', '-1 day'), datetime('now', '-1 day')),

(4, '读书清单', '2026 年阅读计划

技术类
• 《深入理解 Java 虚拟机》
• 《设计模式》
• 《代码整洁之道》

人文类
• 《人类简史》
• 《三体》全集
• 《苏东坡传》

进度追踪：目前完成 2/6', 3, 0, 0, 0, 0, datetime('now', '-1 day'), datetime('now', '-1 day')),

(5, '健身计划', '每周健身安排

周一：胸部 + 三头
周二：休息
周三：背部 + 二头
周四：休息
周五：腿部 + 核心
周六：有氧运动
周日：休息

坚持就是胜利！', 4, 0, 0, 0, 0, datetime('now', '-2 days'), datetime('now', '-2 days')),

(6, '购物清单', '下次购物需要买的东西

食品
• 牛奶
• 面包
• 鸡蛋
• 水果（苹果、香蕉）

日用品
• 洗发水
• 纸巾
• 垃圾袋

其他
• 充电线
• 笔记本', 4, 0, 0, 0, 0, datetime('now', '-2 days'), datetime('now', '-2 days')),

(7, '会议记录 - 产品讨论', '产品讨论会议纪要

日期：2026-03-01
参会人员：产品、研发、设计

讨论内容
1. 新功能需求确认
2. UI 设计方案评审
3. 开发周期评估

决议事项
• 优先开发核心功能
• 下周三交付第一版原型
• 安排用户测试计划

下次会议时间待定', 2, 0, 0, 0, 0, datetime('now', '-3 days'), datetime('now', '-3 days')),

(8, '灵感收集 - App 创意', '有趣的 App 创意

想法 1：习惯追踪器
• 每日打卡功能
• 数据可视化统计
• 社交分享功能

想法 2：时间管理助手
• 番茄钟计时
• 任务优先级排序
• 周期性提醒

想法 3：读书笔记工具
• OCR 文字识别
• 智能摘要
• 思维导图生成', 5, 0, 1, 0, 0, datetime('now', '-4 days'), datetime('now', '-4 days')),

(9, 'API 接口设计规范', 'RESTful API 设计规范

URL 命名规则
• 使用名词复数形式
• 使用小写字母和连字符
• 避免动词在 URL 中

HTTP 方法
• GET：获取资源
• POST：创建资源
• PUT：更新资源
• DELETE：删除资源

状态码
• 200：成功
• 201：创建成功
• 400：请求错误
• 404：资源不存在
• 500：服务器错误', 2, 0, 0, 0, 0, datetime('now', '-5 days'), datetime('now', '-5 days')),

(10, '旅行计划 - 杭州三日游', '杭州旅行攻略

Day 1
• 西湖游船
• 雷峰塔
• 河坊街美食

Day 2
• 灵隐寺
• 飞来峰
• 龙井村品茶

Day 3
• 宋城千古情
• 返程

预算
• 交通：800 元
• 住宿：600 元
• 餐饮：400 元
• 门票：300 元
• 总计：约 2100 元', 4, 0, 0, 0, 0, datetime('now', '-6 days'), datetime('now', '-6 days'));

-- 插入笔记-标签关联
INSERT OR IGNORE INTO note_tag (note_id, tag_id) VALUES 
(1, 1),
(2, 1),
(2, 2),
(2, 4),
(3, 3),
(4, 3),
(5, 2),
(7, 4),
(8, 5),
(9, 3),
(9, 4);
