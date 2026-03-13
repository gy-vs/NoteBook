# UI 设计规范 - NoteBook 记事本系统

## 1. 设计理念

### 1.1 设计定位
**高端 · 现代 · 专注**

NoteBook 采用 **Glassmorphism（玻璃拟态）** 设计风格，结合深色主题，打造沉浸式写作体验。通过毛玻璃效果、微妙的光影层次和精心设计的色彩系统，营造高端、专业的视觉感受。

### 1.2 设计原则
| 原则 | 说明 |
|------|------|
| **沉浸专注** | 深色背景减少视觉干扰，让用户专注于内容创作 |
| **层次分明** | 通过玻璃效果和阴影建立清晰的视觉层级 |
| **交互流畅** | 150-300ms 的过渡动画，响应迅速不拖沓 |
| **简约不简单** | 去除冗余装饰，每个元素都有其存在意义 |

---

## 2. 色彩系统

### 2.1 主色板（深色模式）

```css
:root {
  /* 主色调 - 深邃蓝灰 */
  --color-primary: #6366F1;        /* Indigo-500 - 品牌主色/CTA */
  --color-primary-hover: #4F46E5;  /* Indigo-600 - 主色悬停 */
  --color-primary-light: #818CF8;  /* Indigo-400 - 主色高亮 */
  
  /* 背景层级 */
  --color-bg-base: #0F172A;        /* Slate-900 - 最底层背景 */
  --color-bg-elevated: #1E293B;    /* Slate-800 - 抬升层背景 */
  --color-bg-surface: #334155;     /* Slate-700 - 表面层 */
  --color-bg-glass: rgba(30, 41, 59, 0.8);  /* 玻璃效果背景 */
  
  /* 文字色彩 */
  --color-text-primary: #F8FAFC;   /* Slate-50 - 主文字 */
  --color-text-secondary: #94A3B8; /* Slate-400 - 次要文字 */
  --color-text-muted: #64748B;     /* Slate-500 - 弱化文字 */
  
  /* 边框 */
  --color-border: rgba(255, 255, 255, 0.1);
  --color-border-hover: rgba(255, 255, 255, 0.2);
  
  /* 语义色 */
  --color-success: #22C55E;        /* Green-500 - 成功 */
  --color-warning: #F59E0B;        /* Amber-500 - 警告 */
  --color-error: #EF4444;          /* Red-500 - 错误 */
  --color-info: #3B82F6;           /* Blue-500 - 信息 */
}
```

### 2.2 浅色模式

```css
:root.light {
  --color-primary: #4F46E5;        /* Indigo-600 */
  --color-primary-hover: #4338CA;  /* Indigo-700 */
  
  --color-bg-base: #F8FAFC;        /* Slate-50 */
  --color-bg-elevated: #FFFFFF;    /* White */
  --color-bg-surface: #F1F5F9;     /* Slate-100 */
  --color-bg-glass: rgba(255, 255, 255, 0.8);
  
  --color-text-primary: #0F172A;   /* Slate-900 */
  --color-text-secondary: #475569; /* Slate-600 */
  --color-text-muted: #64748B;     /* Slate-500 */
  
  --color-border: rgba(0, 0, 0, 0.1);
  --color-border-hover: rgba(0, 0, 0, 0.15);
}
```

### 2.3 分类颜色预设

| 颜色名称 | Hex 值 | 用途示例 |
|---------|--------|---------|
| Ocean | #3B82F6 | 工作 |
| Emerald | #10B981 | 学习 |
| Amber | #F59E0B | 生活 |
| Rose | #F43F5E | 重要 |
| Purple | #8B5CF6 | 创意 |
| Cyan | #06B6D4 | 项目 |
| Orange | #F97316 | 待办 |
| Lime | #84CC16 | 习惯 |

---

## 3. 字体系统

### 3.1 字体选择

**主字体**: Plus Jakarta Sans
- 现代感强，可读性好
- 适合 SaaS 产品和效率工具
- Google Fonts 免费可用

```css
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@300;400;500;600;700&display=swap');

:root {
  --font-family: 'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}
```

### 3.2 字体层级

| 级别 | 大小 | 字重 | 行高 | 用途 |
|------|------|------|------|------|
| H1 | 32px | 700 | 1.2 | 页面标题 |
| H2 | 24px | 600 | 1.3 | 区域标题 |
| H3 | 20px | 600 | 1.4 | 卡片标题 |
| Body | 16px | 400 | 1.6 | 正文内容 |
| Small | 14px | 400 | 1.5 | 辅助说明 |
| Caption | 12px | 500 | 1.4 | 标签/时间 |

### 3.3 Tailwind 配置

```javascript
// tailwind.config.js
module.exports = {
  theme: {
    extend: {
      fontFamily: {
        sans: ['Plus Jakarta Sans', ...defaultTheme.fontFamily.sans],
      },
      fontSize: {
        'h1': ['32px', { lineHeight: '1.2', fontWeight: '700' }],
        'h2': ['24px', { lineHeight: '1.3', fontWeight: '600' }],
        'h3': ['20px', { lineHeight: '1.4', fontWeight: '600' }],
      }
    }
  }
}
```

---

## 4. 组件规范

### 4.1 玻璃卡片 (Glass Card)

核心设计元素，用于侧边栏、笔记卡片、弹窗等。

```css
.glass-card {
  background: var(--color-bg-glass);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid var(--color-border);
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.2);
  transition: all 200ms ease;
}

.glass-card:hover {
  border-color: var(--color-border-hover);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
}
```

**Tailwind 实现**:
```html
<div class="bg-slate-800/80 backdrop-blur-xl border border-white/10 rounded-2xl 
            shadow-lg hover:border-white/20 hover:shadow-xl 
            transition-all duration-200 cursor-pointer">
</div>
```

### 4.2 按钮系统

#### 主按钮 (Primary)
```html
<button class="px-6 py-2.5 bg-indigo-500 hover:bg-indigo-600 
               text-white font-medium rounded-xl
               shadow-lg shadow-indigo-500/25 
               hover:shadow-xl hover:shadow-indigo-500/30
               transition-all duration-200 cursor-pointer">
  创建笔记
</button>
```

#### 次按钮 (Secondary)
```html
<button class="px-6 py-2.5 bg-slate-700 hover:bg-slate-600 
               text-slate-200 font-medium rounded-xl
               border border-white/10 hover:border-white/20
               transition-all duration-200 cursor-pointer">
  取消
</button>
```

#### 幽灵按钮 (Ghost)
```html
<button class="px-4 py-2 text-slate-400 hover:text-slate-200
               hover:bg-slate-700/50 rounded-lg
               transition-all duration-200 cursor-pointer">
  更多
</button>
```

#### 图标按钮
```html
<button class="p-2.5 text-slate-400 hover:text-indigo-400
               hover:bg-indigo-500/10 rounded-xl
               transition-all duration-200 cursor-pointer">
  <svg class="w-5 h-5">...</svg>
</button>
```

### 4.3 输入框

```html
<input type="text" 
       class="w-full px-4 py-3 bg-slate-800/50 
              border border-white/10 rounded-xl
              text-slate-100 placeholder-slate-500
              focus:border-indigo-500 focus:ring-2 focus:ring-indigo-500/20
              transition-all duration-200 outline-none" 
       placeholder="搜索笔记..." />
```

### 4.4 标签 (Tag)

```html
<!-- 默认标签 -->
<span class="inline-flex items-center px-2.5 py-1 
             bg-indigo-500/20 text-indigo-300 
             text-xs font-medium rounded-lg">
  工作
</span>

<!-- 带图标标签 -->
<span class="inline-flex items-center gap-1.5 px-3 py-1.5
             bg-emerald-500/20 text-emerald-300
             text-sm font-medium rounded-lg">
  <svg class="w-3.5 h-3.5">...</svg>
  学习
</span>
```

### 4.5 笔记卡片

```html
<div class="group p-5 bg-slate-800/60 backdrop-blur-xl 
            border border-white/10 rounded-2xl
            hover:border-indigo-500/50 hover:bg-slate-800/80
            transition-all duration-200 cursor-pointer">
  <!-- 头部 -->
  <div class="flex items-start justify-between mb-3">
    <h3 class="text-lg font-semibold text-slate-100 line-clamp-1">
      笔记标题
    </h3>
    <button class="p-1.5 text-slate-500 hover:text-amber-400 
                   opacity-0 group-hover:opacity-100 transition-opacity">
      <svg class="w-4 h-4"><!-- 收藏图标 --></svg>
    </button>
  </div>
  
  <!-- 内容预览 -->
  <p class="text-sm text-slate-400 line-clamp-2 mb-4">
    笔记内容预览...
  </p>
  
  <!-- 底部信息 -->
  <div class="flex items-center justify-between">
    <span class="inline-flex items-center px-2 py-0.5 
                 bg-blue-500/20 text-blue-300 text-xs rounded-md">
      工作
    </span>
    <span class="text-xs text-slate-500">3 分钟前</span>
  </div>
</div>
```

---

## 5. 布局规范

### 5.1 整体布局

```
+------------------------------------------------------------------+
|  Navbar (固定顶部, h-16, 玻璃效果)                                  |
+------------------------------------------------------------------+
|          |                                                        |
|  Sidebar |              Main Content                              |
|  (w-64)  |              (flex-1, 滚动区域)                         |
|  固定左侧  |                                                        |
|          |                                                        |
+----------+--------------------------------------------------------+
```

### 5.2 间距系统

| Token | 值 | 用途 |
|-------|-----|------|
| `space-xs` | 4px | 紧凑元素间距 |
| `space-sm` | 8px | 标签、图标间距 |
| `space-md` | 16px | 卡片内边距 |
| `space-lg` | 24px | 区块间距 |
| `space-xl` | 32px | 大区块间距 |
| `space-2xl` | 48px | 页面边距 |

### 5.3 圆角系统

| Token | 值 | 用途 |
|-------|-----|------|
| `rounded-sm` | 4px | 标签、小元素 |
| `rounded-md` | 8px | 按钮 |
| `rounded-lg` | 12px | 输入框 |
| `rounded-xl` | 16px | 卡片 |
| `rounded-2xl` | 20px | 大卡片、弹窗 |

---

## 6. 动效规范

### 6.1 过渡时长

| 类型 | 时长 | 缓动函数 | 用途 |
|------|------|---------|------|
| 快速 | 150ms | ease-out | 颜色、透明度变化 |
| 标准 | 200ms | ease | 大多数交互 |
| 中等 | 300ms | ease-in-out | 展开、折叠 |
| 缓慢 | 400ms | ease-in-out | 页面切换 |

### 6.2 常用动效

```css
/* 悬停上浮 */
.hover-lift {
  transition: transform 200ms ease, box-shadow 200ms ease;
}
.hover-lift:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

/* 淡入 */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
.animate-fadeIn {
  animation: fadeIn 300ms ease forwards;
}

/* 骨架屏闪烁 */
.skeleton {
  background: linear-gradient(90deg, 
    var(--color-bg-surface) 25%, 
    var(--color-bg-elevated) 50%, 
    var(--color-bg-surface) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}
@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
```

### 6.3 无障碍动效

```css
@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
```

---

## 7. 图标规范

### 7.1 图标库
使用 **Lucide Icons** - 现代、一致、开源

```bash
npm install lucide-vue-next
```

### 7.2 常用图标映射

| 功能 | 图标名称 | 用途 |
|------|---------|------|
| 新建 | `Plus` | 新建笔记/分类 |
| 编辑 | `Pencil` | 编辑操作 |
| 删除 | `Trash2` | 删除操作 |
| 搜索 | `Search` | 搜索框 |
| 收藏 | `Star` / `StarOff` | 收藏状态 |
| 置顶 | `Pin` / `PinOff` | 置顶状态 |
| 归档 | `Archive` | 归档操作 |
| 分类 | `Folder` | 分类标识 |
| 标签 | `Tag` | 标签标识 |
| 设置 | `Settings` | 设置入口 |
| 深色 | `Moon` | 深色模式 |
| 浅色 | `Sun` | 浅色模式 |
| 导出 | `Download` | 导出操作 |
| 导入 | `Upload` | 导入操作 |
| 更多 | `MoreHorizontal` | 更多菜单 |
| 返回 | `ArrowLeft` | 返回操作 |

### 7.3 图标尺寸

| 场景 | 尺寸 | Tailwind |
|------|------|---------|
| 导航图标 | 24px | `w-6 h-6` |
| 按钮图标 | 20px | `w-5 h-5` |
| 行内图标 | 16px | `w-4 h-4` |
| 小图标 | 14px | `w-3.5 h-3.5` |

---

## 8. 页面设计

### 8.1 侧边栏

```
+------------------------+
|  Logo + NoteBook      |
+------------------------+
|  🔍 搜索框             |
+------------------------+
|  ➕ 新建笔记 (主按钮)   |
+------------------------+
|  📋 全部笔记  (28)     |
|  ⭐ 收藏夹    (5)      |
|  📦 归档      (12)     |
|  🗑️ 回收站    (3)      |
+------------------------+
|  分类                  |
|  ├─ 🔵 工作    (10)    |
|  ├─ 🟢 学习    (8)     |
|  └─ 🟡 生活    (10)    |
|  ➕ 新建分类            |
+------------------------+
|  标签                  |
|  [重要] [项目] [创意]   |
+------------------------+
|  ⚙️ 设置   🌙 深色     |
+------------------------+
```

### 8.2 笔记列表

- 顶部工具栏：排序、视图切换、批量操作
- 笔记网格/列表视图
- 空状态插画 + 引导

### 8.3 笔记编辑

- 顶部：返回 + 标题输入 + 操作按钮（收藏、置顶、删除）
- 中部：富文本编辑器
- 底部：分类选择 + 标签选择 + 字数统计

---

## 9. 响应式断点

| 断点 | 宽度 | 布局调整 |
|------|------|---------|
| Mobile | < 768px | 侧边栏隐藏，底部导航 |
| Tablet | 768-1024px | 侧边栏可收缩 |
| Desktop | 1024-1440px | 标准三栏布局 |
| Large | > 1440px | 内容区域 max-width 限制 |

---

## 10. 交付检查清单

### 视觉质量
- [ ] 使用 Lucide 图标，不使用 emoji
- [ ] 所有颜色使用设计系统变量
- [ ] 深色/浅色模式完整支持
- [ ] 文字对比度 ≥ 4.5:1

### 交互体验
- [ ] 所有可点击元素有 `cursor-pointer`
- [ ] 悬停状态有视觉反馈
- [ ] 过渡动画 150-300ms
- [ ] 加载状态使用骨架屏

### 无障碍
- [ ] 键盘可导航
- [ ] Focus 状态可见
- [ ] `prefers-reduced-motion` 支持
- [ ] 图片有 alt 文本

### 响应式
- [ ] 375px (iPhone SE)
- [ ] 768px (iPad)
- [ ] 1024px (小桌面)
- [ ] 1440px (大桌面)

---

**状态**: ✅ 设计规范完成

**设计风格**: Glassmorphism + Dark Mode
**主色调**: Indigo (#6366F1)
**字体**: Plus Jakarta Sans
