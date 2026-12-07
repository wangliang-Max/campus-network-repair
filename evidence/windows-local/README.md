# Windows 本机 Docker Desktop 迁移证据

采集时间：2026-12-07 13:00–13:20
环境：Windows 11 + Docker Desktop 4.101.0（WSL2）、Docker Engine 29.10.1、
Docker Desktop Kubernetes v1.36.1（kind）、kubectl v1.36.1。

| 文件 | 内容 |
| --- | --- |
| `00-environment.txt` | Docker / Docker Desktop / Kubernetes / kubectl 版本与节点状态 |
| `01-compose-ps.txt` | Compose 三容器运行状态 |
| `02-compose-http.txt` | Compose 首页、登录、MySQL 数据量 |
| `03-k8s-state.txt` | Pod / Service / Endpoints / PVC / HPA / Ingress |
| `04-k8s-http.txt` | Ingress 首页、静态资源、健康检查、登录、MySQL 数据量 |
| `05-addons.txt` | ingress-nginx 与 metrics-server 状态 |
| `06-hpa-scale.txt` | CPU 压测下 HPA 从 2 扩到 4 的过程 |
| `07-smoke-test.txt` | 经 Ingress 执行的 23 项端到端冒烟测试，全部 PASS |
| `08-charset-fix.txt` | 中文乱码修复后的 `/auth/me`、设备列表与数据库十六进制 |
| `09-spa-cache-fix.txt` | 前端升级后旧分包 404、缓存头与新建报修页导航验证 |

结论：

- Compose 与 Kubernetes 两套环境均在本机运行，首页和登录接口返回 200。
- K8s 中 5 个业务 Pod 全部 Ready，PVC 已绑定，HPA 能读取指标并扩容到 4 副本。
- 本机访问入口：Compose <http://localhost:8081>，Kubernetes <http://localhost>。
- 冒烟测试会创建一条已关闭的测试报修单，属于预期数据。
- 中文乱码已修复：`SET NAMES utf8mb4` 重新导入，前端 `g18-web:v1.2` 在个人中心进入时刷新资料。
- 前端升级后的旧缓存问题已处理：`/assets/` 缺失返回 404，`index.html` 禁止缓存，分包加载失败自动刷新。
