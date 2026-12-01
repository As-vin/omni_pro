# CSS/SCSS 选择器符号速查表

| 符号 | 名称 | 用途 | 示例 | 对应HTML |
|------|------|------|------|----------|
| **`.`** | 类选择器 | 选择具有特定class的元素 | `.login-form` | `<div class="login-form">` |
| **`#`** | ID选择器 | 选择具有特定id的元素 | `#app` | `<div id="app">` |
| **`:`** | 伪类选择器 | 选择元素的特定状态 | `a:hover` | `<a href="#">悬停时生效</a>` |
| **`::`** | 伪元素选择器 | 创建元素的虚拟部分 | `p::before` | `<p>前面插入内容</p>` |
| **`--`** | CSS变量 | 定义自定义属性 | `--primary-color` | `:root { --primary-color: #47fff9; }` |
| **` `(空格)** | 后代选择器 | 选择所有后代元素 | `.container p` | `<div class="container"><p>被选中</p></div>` |
| **`>`** | 子元素选择器 | 选择直接子元素 | `.menu > li` | `<ul class="menu"><li>被选中</li></ul>` |
| **`+`** | 相邻兄弟选择器 | 选择紧接的元素 | `h1 + p` | `<h1>标题</h1><p>被选中</p>` |
| **`~`** | 通用兄弟选择器 | 选择后面所有兄弟 | `h1 ~ p` | `<h1>标题</h1><div></div><p>被选中</p>` |
| **`*`** | 通配符选择器 | 选择所有元素 | `*` | 所有HTML元素 |
| **`[ ]`** | 属性选择器 | 选择具有特定属性的元素 | `input[type="text"]` | `<input type="text">` |
| **`&`** | SCSS父引用 | 引用父选择器 | `.btn { &:hover }` | `.btn:hover` |
| **`@`** | At规则 | 特殊CSS指令 | `@media` `@keyframes` | 控制媒体查询、动画等 |

---

# 常用伪类和伪元素速查表

| 符号 | 类型 | 描述 | 示例 |
|------|------|------|------|
| `:hover` | 伪类 | 鼠标悬停状态 | `button:hover` |
| `:focus` | 伪类 | 获得焦点状态 | `input:focus` |
| `:active` | 伪类 | 被激活状态 | `a:active` |
| `:first-child` | 伪类 | 第一个子元素 | `li:first-child` |
| `:last-child` | 伪类 | 最后一个子元素 | `li:last-child` |
| `:nth-child(n)` | 伪类 | 第n个子元素 | `tr:nth-child(2)` |
| `:not(selector)` | 伪类 | 非指定元素 | `div:not(.hide)` |
| `::before` | 伪元素 | 元素前插入内容 | `p::before` |
| `::after` | 伪元素 | 元素后插入内容 | `p::after` |
| `::first-line` | 伪元素 | 第一行文字 | `p::first-line` |
| `::first-letter` | 伪元素 | 第一个字母 | `p::first-letter` |

---

# Vue特有选择器速查表

| 符号 | 用途 | 描述 | 示例 |
|------|------|------|------|
| `:deep()` | 深度选择器 | 影响子组件样式 | `:deep(.el-input)` |
| `:global()` | 全局选择器 | 应用全局样式 | `:global(.ant-btn)` |
| `:slotted()` | 插槽选择器 | 影响插槽内容 | `:slotted(.item)` |
| `scoped`属性 | 作用域 | 限制样式作用域 | `<style scoped>` |

---

# 属性选择器变体速查表

| 符号 | 含义 | 描述 | 示例 |
|------|------|------|------|
| `[attr]` | 存在 | 具有该属性 | `[disabled]` |
| `[attr=value]` | 等于 | 属性值等于 | `[type="submit"]` |
| `[attr^=value]` | 开头 | 属性值以...开头 | `[href^="https"]` |
| `[attr$=value]` | 结尾 | 属性值以...结尾 | `[src$=".jpg"]` |
| `[attr*=value]` | 包含 | 属性值包含 | `[alt*="logo"]` |
| `[attr~=value]` | 单词包含 | 属性值包含单词 | `[class~="btn"]` |

---

# 实际应用示例对照

| CSS/SCSS代码 | 选择的内容 | 对应的HTML结构 |
|-------------|-----------|---------------|
| `.login .form input` | login类内所有form内的input | `<div class="login"><form><input></form></div>` |
| `#app > header` | app的直接子元素header | `<div id="app"><header>被选中</header></div>` |
| `button.primary:hover` | primary类的按钮悬停时 | `<button class="primary">悬停时生效</button>` |
| `li:not(.disabled)` | 非disabled类的li | `<li class="active">被选中</li>` |
| `[data-test^="user"]` | data-test以user开头的元素 | `<div data-test="user-1">被选中</div>` |

---

# 在您的登录页面中的实际应用

| 文件 | 使用的符号 | 实际代码 | 作用 |
|------|-----------|----------|------|
| `LoginView.vue` | `.` | `.login-container` | 选择登录容器 |
| | `>` | `.left-section > .particles` | 选择直接子元素 |
| | `&` | `.btn { &:hover }` | 引用父选择器 |
| | `:` | `input:focus` | 输入框焦点状态 |
| | `::` | `p::after` | 在p元素后添加内容 |
| | `@media` | `@media (max-width)` | 响应式布局 |
| | `--` | `--primary-color` | 定义主题颜色变量 |
| `ParticleBackground.vue` | `@keyframes` | `@keyframes rotate` | 定义旋转动画 |
| | `&::before` | `.circle::before` | 伪元素创建装饰 |
| | `rgba()` | `rgba(71, 255, 249, 0.7)` | 带透明度的颜色 |

---

# 优先级记忆口诀

**从高到低：**
1. `!important` - 最高优先级
2. `style=""` - 行内样式
3. `#id` - ID选择器
4. `.class` - 类选择器
5. `:pseudo-class` - 伪类
6. `[attr]` - 属性选择器
7. `tag` - 标签选择器
8. `*` - 通配符

**简单记法：** "行内ID类，属性标签通配"