# 三课答辩题库答案总目录

题源：语雀《2026-2027-1期末综合考查》中的三份答辩题库。每门课 36 题，共 108 题：

| 课程 | 题库 | 答案 |
| --- | --- | --- |
| JavaWeb | A01-A20 机制题，B01-B16 场景题 | [18-javaweb-answers.md](18-javaweb-answers.md) |
| MVVM（Vue 3） | A01-A20 机制题，B01-B16 场景题 | [19-mvvm-answers.md](19-mvvm-answers.md) |
| Docker | A01-A20 机制题，B01-B16 场景题 | [17-docker-answers.md](17-docker-answers.md) |

## 抽题与评分

- 每张 A4 题卡 = 1 道 A 类（机制题）+ 1 道 B 类（场景题），每题 15 分。
- A 类：概念与机制 6 分 + 代码/命令/接口 6 分 + 结合本组项目 3 分。
- B 类：现象/需求 + 3-4 步思路 + 关键代码、SQL、命令或 YAML + 项目结合。
- 只在本表内抽题，不另加题；追问看的是你是否真的理解，不是背术语。

## 万能答题结构

### A 类 机制题（40-60 秒）

1. 一句话定义：它是什么、解决什么问题。
2. 3-4 个关键点：原理、区别、优缺点、适用场景。
3. 一句本项目：我们项目在哪个文件/接口里用了它。

### B 类 场景题（60-90 秒）

1. 复述现象：先确认问题边界。
2. 排查/设计 3-4 步：从外到内、从便宜到贵。
3. 给出关键代码/SQL/命令/YAML。
4. 说修复后的验证：状态、接口、日志、数据四项。

## 复习顺序建议

1. 先过 JavaWeb A01-A20：HTTP、JWT、事务、MyBatis、异常、日志，这些是后端的地基。
2. 再过 Docker A01-A20：镜像、Compose、K8s 资源关系、探针、HPA，答辩最容易在这里被追问。
3. 最后过 MVVM A01-A20：ref/reactive、computed/watch、路由守卫、Pinia、Axios，前端题更偏口述。
4. B 类不要死背，按“现象 → 检查 → 原因 → 修复 → 验证”自己复述一遍，能套进任何一题。

## 结合项目的统一说法

- 后端：Spring Boot 3 + MyBatis-Plus + MySQL 8，JWT + 拦截器 + `@RequireRole`，六状态状态机，`@Version` 乐观锁。
- 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios，10 个页面、5 个复用组件，角色菜单 + 路由守卫。
- 部署：Docker 多阶段镜像、Compose 三服务、Kubernetes Deployment/Service/Ingress/PVC/HPA，F3 镜像故障回滚。
- 证据：`evidence/` 下有镜像、Compose、K8s、HPA、故障演练和本机迁移证据；GitHub 有分阶段提交。
