# MVVM 答辩题库答案

对应题库：`19-MVVM答辩题库`（A01-A20，B01-B16）

答题口径：概念与机制 6 分 + 代码或思路 6 分 + 结合本组项目 3 分。A 类说清 4-5 个要点，B 类按“现象 → 原因 → 处理 → 验证”回答。

## 一、A 类 机制题

### A01 MVVM 中的 Model、View、ViewModel

**答：** Model 是数据和业务状态（接口数据、Pinia、数据库返回值）；View 是模板和 DOM（`.vue` 的 `<template>`）；ViewModel 是组件实例里的响应式状态、计算属性、方法，它把 Model 和 View 双向连接起来。View 不直接操作 DOM，而是绑定 ViewModel，数据变化自动驱动视图更新。

本项目：`OrderListView` 的 `rows/loading/query` 是 ViewModel，模板用 `v-for` 渲染，`el-table` 不需要手动操作 DOM。

### A02 ref 与 reactive 的区别

**答：** `ref` 可包基本类型和对象，脚本里用 `.value`，模板自动解包；`reactive` 只能包对象/数组，返回 Proxy，不需要 `.value`。`reactive` 解构或整体重新赋值会丢响应式，`ref` 更适合整体替换和基本类型。

本项目：`loading`、`rows`、`dialogVisible` 用 `ref`；表单 `form`、查询条件 `query` 用 `reactive`。

### A03 computed 与 watch 的区别

**答：** `computed` 是由依赖推导出的缓存值，依赖不变不重算，适合模板展示和派生数据，不应写副作用；`watch` 监听指定数据变化后执行副作用，适合发请求、写缓存、路由变化等异步操作。

本项目：`DashboardView` 的统计卡片用 `computed`；路由守卫和筛选条件变化后的重新查询可用 `watch`。

### A04 v-if 与 v-show 的区别

**答：** `v-if` 是真正的条件渲染，条件为假时销毁 DOM，切换成本高、首次渲染更省；`v-show` 只切换 `display:none`，DOM 一直存在，频繁切换更合适。

本项目：按角色显示的“新建报修/用户管理”按钮用 `v-if`；频繁显隐的弹窗内容可用 `v-show`。

### A05 v-for 中 key 的作用

**答：** key 给列表项一个稳定身份，帮助 Vue 的 diff 复用正确节点，避免用 index 导致输入框、选中状态错位。key 应使用业务唯一 id，不要用数组下标。

本项目：设备、工单、用户列表都用 `:key="row.id"` 或 `:key="device.id"`。

### A06 v-model 在表单元素上的原理

**答：** `v-model` 是语法糖：表单元素上等价于 `:value` + `@input`（或 `@change`），组件上等价于 `:modelValue` + `@update:modelValue`。它实现视图和数据的双向绑定。

本项目：登录表单、报修表单、验收评分都用 `v-model`；自定义弹窗组件通过 `modelValue` 和 `update:modelValue` 控制显示。

### A07 单向数据流，子组件能否直接修改 props

**答：** 数据从父组件通过 props 流向子组件，子组件不应直接修改 props，否则数据来源不清晰、难以追踪。子组件应通过 `emit` 通知父组件，或复制到本地状态再修改。

本项目：`DeviceFormDialog` 接收 `visible/device`，不在子组件里直接改父组件的对象，而是 `emit('saved')` 让父组件刷新列表。

### A08 emits 如何声明与触发

**答：** 子组件用 `defineEmits(['search','reset'])` 声明事件，调用 `emit('search', payload)` 触发；父组件用 `@search="handler"` 接收。声明后事件语义清晰，也便于类型检查。

本项目：`SearchBar` 触发 `search/reset`，父页面收到后重置页码并重新请求。

### A09 插槽解决什么问题，默认与具名插槽

**答：** 插槽让父组件向子组件指定位置插入内容，提升组件复用性。默认插槽是一个未命名出口；具名插槽用 `name` 区分多个出口；作用域插槽还能把子组件数据回传给父组件。

本项目：`PageHeader` 用 `<slot name="actions">` 放页面右上角按钮，不同页面插入不同操作。

### A10 history 模式与 hash 模式

**答：** history 模式 URL 干净（`/orders/1`），但刷新时服务器必须把未知路径回退到 `index.html`；hash 模式带 `#`，不需要服务器配置，兼容性更好但 URL 不美观。

本项目用 `createWebHistory`，Nginx 配置 `try_files $uri $uri/ /index.html`，否则刷新 `/orders/1` 会 404。

### A11 动态路由如何定义、如何获取参数

**答：** 路由路径写 `'/orders/:id'`，用 `useRoute().params.id` 获取；也可用 `props: true` 把参数作为 props 传入组件。跳转用 `router.push('/orders/' + id)`。

本项目：`orders/:id` 对应 `OrderDetailView`，详情页用 `route.params.id` 调 `/api/repair-orders/{id}`。

### A12 全局前置守卫的执行流程

**答：** `router.beforeEach((to, from) => ...)` 在每次导航前执行，返回 `true` 放行、返回路由对象重定向、返回 `false` 取消。常做登录校验、资料加载、角色校验和标题设置。

本项目守卫顺序：公开页放行 → 无 Token 跳登录 → 无 profile 先 `fetchProfile` → `meta.roles` 不匹配回工作台。

### A13 meta 元信息在路由中的作用

**答：** `meta` 放路由的附加信息，如标题、是否需要登录、允许角色、菜单图标。守卫和布局可以统一读取，避免在每个页面重复判断。

本项目：`meta: { title:'用户管理', roles:['ADMIN'] }`，守卫据此拦截，布局据此生成菜单和面包屑。

### A14 路由懒加载的好处与实现

**答：** 懒加载把页面拆成独立 chunk，首屏只加载当前页，减少首包体积；实现是 `component: () => import('@/views/UserListView.vue')`。代价是首次进入某页多一次请求。

本项目所有业务页面都懒加载；升级后旧 chunk 失效时，路由 `onError` 会检测动态导入失败并自动刷新一次。

### A15 Pinia 的 state、getters、actions

**答：** state 是共享状态；getters 是由 state 派生的计算值，带缓存；actions 是修改状态的方法，可同步或异步。它们分别对应组件里的 data、computed、methods。

本项目 `user` store：state 存 `token/profile`，getters 有 `isAdmin/displayName`，actions 有 `login/fetchProfile/logout`。

### A16 哪些数据放 Pinia，哪些放组件内部

**答：** 跨页面、跨组件、需要持久化的放 Pinia，如登录用户、Token、侧边栏状态；只在当前页面使用的放组件内部，如表单、加载状态、当前页列表，避免全局状态污染。

本项目：`token/profile/sidebarCollapsed` 放 Pinia；`OrderCreateView` 的设备列表和表单放组件内部。

### A17 Axios 请求拦截器与响应拦截器

**答：** 请求拦截器统一加 `Authorization: Bearer <token>`、设置超时和公共头；响应拦截器统一解包 `Result`，处理 401 跳登录、403 提示无权限、500 提示服务器异常。

本项目 `utils/request.js` 就是这套逻辑，页面 API 只关心业务数据，不重复写 Token 和错误处理。

### A18 什么是跨域，Vite proxy 如何解决

**答：** 浏览器同源策略要求协议、域名、端口一致；开发时前端 5173、后端 8080 不同端口就会跨域。Vite 的 `server.proxy` 把 `/api` 代理到 `http://localhost:8080`，浏览器只请求同源的前端地址。

本项目 `vite.config.js` 配置 `/api` 代理；生产环境由 Nginx 把 `/api/` 转发到 `backend:8080`。

### A19 npm run build 产生什么，部署 Nginx 注意什么

**答：** 产生 `dist/`，包含 `index.html` 和带 hash 的 JS/CSS/图片。Nginx 要配置 `root` 指向 dist、history 模式回退 `index.html`、`/api` 反向代理、静态资源缓存和 `index.html` 不缓存。

本项目前端 Dockerfile 把 dist 复制到 Nginx；`default.conf.template` 里配置了 `try_files`、`proxy_pass http://${BACKEND_HOST}:8080/api/` 和缓存头。

### A20 为什么环境变量以 VITE_ 开头，为什么不能放密钥

**答：** Vite 只把 `VITE_` 前缀的变量注入客户端代码；但注入后会被打包进 JS，任何人都能在浏览器看到。因此它只能放公开配置（如 API 前缀），数据库密码、JWT 密钥必须留在后端。

本项目只用 `VITE_API_BASE` 控制接口前缀，默认 `/api`；真正的 `DB_PASSWORD/JWT_SECRET` 只在后端环境变量和 K8s Secret 中。

## 二、B 类 场景题

### B01 数据已修改但页面没有更新

**思路：** 先确认数据是不是响应式的：是否漏了 `.value`、是否把 `reactive` 解构、是否给对象新增了未声明属性、是否整体替换了 `reactive`；再看是否在异步回调里改了另一个对象；最后用 Vue Devtools 看状态和组件刷新。必要时用 `ref` 重新赋值、`nextTick` 等 DOM 更新。

本项目列表刷新统一用 `rows.value = data.records`，整体替换 ref，避免直接改数组下标导致不更新。

### B02 不同状态显示不同颜色标签

**答：** 封装 `StatusTag` 组件，内部维护 `status -> label/type` 映射，模板用 `el-tag :type="..."`；页面只传 `status`，不重复写颜色判断。新增状态只改映射表。

本项目 `StatusTag` 覆盖 `PENDING/INVESTIGATING/REPAIRING/PENDING_CONFIRM/CLOSED/INFO_NEEDED` 和优先级。

### B03 分页组件切换页码后通知父组件重新加载

**答：** 子组件 `emit('change', page)`，父组件监听后更新 `query.page` 并调用 `load()`；页码变化要重置到第一页的场景由筛选条件处理。请求期间用 loading 防止重复点击。

本项目 `el-pagination` 的 `@current-change` 调 `changePage(page)`，更新 query 后重新请求。

### B04 新增与编辑共用同一个弹窗

**答：** 用一个 `visible` 控制显示，一个 `editing` 区分新增/编辑；打开时根据是否有 id 初始化表单，编辑时回填，新增时重置；提交时按 id 决定 POST 或 PUT；成功后 `emit('saved')` 让父组件刷新。

本项目 `DeviceFormDialog` 就是新增/编辑共用，父组件传 `device`，子组件提交后通知刷新。

### B05 子组件需要修改父组件传来的数据

**答：** 不直接改 props。方案一：子组件 `emit('update:modelValue', 新值)`，父组件用 `v-model` 接收；方案二：子组件复制一份本地状态，确认后 emit 结果；方案三：父组件传方法，子组件调用。

本项目弹窗表单用本地 `form` 副本，提交成功后通知父组件，不直接改父组件对象。

### B06 部署后刷新页面 404

**答：** 这是 history 模式没有配置服务端回退：刷新 `/orders/1` 时 Nginx 找不到该文件。解决是 `location / { try_files $uri $uri/ /index.html; }`，让前端路由接管；同时 `/assets/` 要正常返回 404，不能回退成 HTML。

本项目 Nginx 模板已配置；之前升级后旧分包被回退成 index.html 导致“点击没反应”，后来专门修正为 `/assets/` 返回 404。

### B07 学生手动输入管理员页面地址

**答：** 前端路由守卫读 `meta.roles`，角色不匹配重定向到工作台；菜单和按钮也按角色隐藏。但前端拦截只能防误操作，后端必须用 `@RequireRole` 和归属校验做最终授权。

本项目 `/users` 只允许 ADMIN，`/stats` 允许 TECHNICIAN/ADMIN；后端对应接口也有角色注解。

### B08 登录后刷新页面登录状态丢失

**答：** 把 Token 和用户资料持久化到 `localStorage`，Pinia 初始化时从 localStorage 读取；刷新后如果有 Token 但资料为空，调用 `/auth/me` 重新拉取；Token 失效则清理并跳登录。

本项目 `user` store 初始化读 `cnr_token/cnr_profile`，路由守卫在无 profile 时 `fetchProfile()`。

### B09 退出登录应清理哪些状态

**答：** 清 Token、用户资料、Pinia 中的用户状态、权限菜单缓存、页面级缓存（如筛选条件/草稿），再跳登录页；如果后端有黑名单/刷新 Token，也要通知后端注销。不能只跳页面不清理，否则刷新又“登录”了。

本项目 `logout()` 清 `token/profile` 和两个 localStorage key，再 `router.replace('/login')`。

### B10 接口返回 200 但页面没有数据

**思路：** 看 Network 的响应结构是否真的是 `code/data`，字段名是否与前端一致，`data` 是否是分页对象（`records`）而不是数组，查询参数是否过滤过严，是否在请求完成前渲染，是否有空数组/空对象。用 console 打日志和 Vue Devtools 定位。

本项目 Axios 响应拦截器只返回 `body.data`，所以列表页取 `data.records`，不是 `data.data.records`。

### B11 后端返回 401，前端统一处理

**答：** 响应拦截器捕获 401，清除 `cnr_token/cnr_profile`，提示“登录已过期”，跳 `/login?redirect=当前路径`；要防止多个并发 401 重复跳转和死循环，登录接口本身不触发跳转。

本项目 `request.js` 统一处理 401；登录后按 `redirect` 回原页面。

### B12 接口较慢时如何展示加载状态、避免重复提交

**答：** 请求前 `loading=true`，表格用 `v-loading`/骨架屏，按钮用 `:loading="submitting"` 并禁用；提交成功后关闭弹窗/跳转，失败恢复按钮；必要时加防抖和请求取消。

本项目新增报修、验收、设备保存都用 `submitting` 控制按钮，避免连点产生重复单。

### B13 表单提交前如何校验，前后端为什么都要校验

**答：** 前端用 Element Plus 的 `rules` 做必填、长度、格式、两次密码一致等即时提示；后端用 `@Valid` + DTO 注解做最终校验。前端校验提升体验，后端校验是安全边界，因为请求可以绕过浏览器直接发。

本项目登录、注册、报修、设备表单前后端都有规则；后端校验失败由全局异常返回 400。

### B14 不同角色看到不同菜单和按钮

**答：** 菜单用 `computed` 根据 `role` 过滤，按钮用 `v-if` 判断角色；路由用 `meta.roles` 拦截。后端仍要用 `@RequireRole` 和业务归属校验，不能只靠隐藏。

本项目 `MainLayout` 的 menus 按角色追加“统计报表/用户管理”；报障人和管理员才显示“新建报修”。

### B15 列表页的加载中、空数据、错误三种状态

**答：** 加载中用 `v-loading` 或骨架屏；空数据用 `el-empty` 或表格 `empty-text`；错误用 `ElMessage` 提示并提供“重试”按钮，不能让页面白屏。三种状态互斥，请求结束必须关闭 loading。

本项目列表统一 `loading` + `empty-text="没有符合条件的报修单"`，请求异常由 Axios 拦截器提示。

### B16 本组路由表与菜单的对应关系

**答：** 路由表以 `MainLayout` 为父路由，子路由包括 `/dashboard`、`/orders`、`/orders/create`、`/orders/:id`、`/devices`、`/users`、`/stats`、`/profile`；菜单项按 `path/label/icon` 生成，`meta.roles` 控制可见性。

本项目 `router/index.js` 定义路由，`MainLayout.vue` 的 `menus` 计算属性与路由一一对应，`activeMenu` 让 `/orders/:id` 仍高亮“报修单”。
