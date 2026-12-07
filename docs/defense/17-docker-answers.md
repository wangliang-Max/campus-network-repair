# Docker 答辩题库答案

对应题库：`17-Docker答辩题库`（A01-A20，B01-B16）

答题口径：概念与机制 6 分 + 命令/YAML/排查步骤 6 分 + 结合本组项目 3 分。B 类统一按“现象 → 检查 → 原因 → 修复 → 验证”回答。

## 一、A 类 机制题

### A01 容器与虚拟机的区别

**答：** 虚拟机通过 Hypervisor 虚拟出整套硬件，每个 VM 跑完整操作系统，隔离强但启动慢、占用大；容器共享宿主机内核，只打包应用和依赖，启动快、体积小、密度高，隔离靠 namespace/cgroups。Docker Desktop 在 Windows 上用 WSL2 跑 Linux 内核，再运行容器。

本项目：三个服务以容器运行，几秒启动；不需要为每个服务装一套 Linux。

### A02 镜像为什么分层，容器可写层的特点

**答：** 镜像由多条只读层组成，每条对应 Dockerfile 一条指令，层可缓存和复用；容器启动时在镜像顶部加一个可写层，写时复制（CoW），容器删除后可写层也删除。因此需要持久化的数据必须放 Volume。

本项目：`g18-api:v1` 的 Maven 依赖层可缓存；MySQL 数据写可写层会丢，所以挂 `mysql-data` 卷。

### A03 CMD 与 ENTRYPOINT 的区别

**答：** `ENTRYPOINT` 是容器启动的固定可执行程序，`CMD` 是默认参数或默认命令；`docker run` 后面的参数会覆盖 CMD，但通常不会覆盖 ENTRYPOINT（除非 `--entrypoint`）。

本项目后端 `ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]`，通过 `JAVA_OPTS` 调整 JVM 参数，命令固定不会被误覆盖。

### A04 构建上下文与 .dockerignore

**答：** `docker build` 会把上下文目录（通常是 `.`）发给构建器，`COPY` 只能访问上下文内的文件。`.dockerignore` 排除 `node_modules/.git` 等无用大文件，能加快构建、减小上下文、避免泄露。

本项目前端 `.dockerignore` 排除 `node_modules/.git`，但保留 `dist`，因为前端 Dockerfile 直接复制已构建的 dist。

### A05 多阶段构建解决什么问题，本组如何使用

**答：** 把“编译环境”和“运行环境”分开：构建阶段装 JDK/Maven 编译，运行阶段只保留 JRE 和 Jar，镜像更小、攻击面更小。前端则是构建 dist 后复制到 Nginx。

本项目后端 `FROM alpine AS build` 编译，运行阶段只装 `openjdk21-jre` 并用非 root 用户 `app`；前端 `dist` 阶段复制到 `nginx:1.27-alpine`。

### A06 Volume 与 Bind Mount，MySQL 为什么用数据卷

**答：** Volume 由 Docker 管理，存在 `/var/lib/docker/volumes`，生命周期独立、跨容器可复用、权限由 Docker 处理；Bind Mount 直接映射宿主机目录，依赖宿主机路径和权限。MySQL 需要持久化、可备份、权限稳定，所以用命名卷。

本项目 `mysql-data:/var/lib/mysql`，`docker compose down` 后数据仍在；只有 `down -v` 删卷才会重新初始化。

### A07 Compose 服务名通信，为什么后端和 MySQL 不映射端口

**答：** Compose 为每个服务创建 DNS 记录，服务名就是主机名；同一网络内 `backend` 可解析到后端容器 IP。只暴露前端 8081，后端和 MySQL 用 `expose` 仅供内网访问，减少攻击面，也避免宿主机端口冲突。

本项目 `cnr-net` 网络内，前端 Nginx 通过 `backend:8080` 访问后端，后端通过 `mysql:3306` 访问数据库。

### A08 depends_on 与 healthcheck

**答：** `depends_on` 只保证启动顺序，不保证对方“可用”；`healthcheck` 周期性检查服务是否健康。Compose 可用 `depends_on: condition: service_healthy` 等 MySQL 真正可连接后再启动后端。

本项目 MySQL 用 `mysqladmin ping`，后端用 `/api/health`；后端等待 MySQL healthy，避免启动时连库失败。

### A09 Pod、Deployment、ReplicaSet 的关系

**答：** Pod 是最小调度单位，可含一个或多个容器；Deployment 声明期望副本数和更新策略，管理 ReplicaSet；ReplicaSet 保证 Pod 数量，按模板创建/删除 Pod。滚动更新时 Deployment 创建新 RS，逐步替换旧 RS 的 Pod。

本项目 `g18-backend` Deployment 管理 2 个 Pod，HPA 改的是 Deployment 的 replicas。

### A10 Deployment 的 selector 与 Pod 标签为什么必须匹配

**答：** Deployment 通过 `selector.matchLabels` 找它管理的 Pod，Service 也通过 selector 找 Pod；不匹配就会出现 Deployment 管不到 Pod、Service 没有 Endpoints。标签是 K8s 里资源关联的“钥匙”。

本项目统一用 `app: g18-backend`、`app: g18-frontend`、`app: g18-mysql`，Deployment、Service、Pod 三处一致。

### A11 Service 的 selector、port、targetPort

**答：** `selector` 选择后端 Pod；`port` 是 Service 自身暴露的端口；`targetPort` 是 Pod 容器实际监听端口。ClusterIP 内其他 Pod 访问 `service:port`，kube-proxy 转发到 Pod 的 targetPort。

本项目 `g18-backend` Service：`port: 8080`、`targetPort: 8080`、`selector: app=g18-backend`。

### A12 ClusterIP 与 NodePort

**答：** ClusterIP 是集群内部虚拟 IP，只能集群内访问；NodePort 在每个节点上开一个 30000-32767 的端口，外部可通过 `节点IP:NodePort` 访问。生产更常用 Ingress + ClusterIP，NodePort 只做入口或调试。

本项目 Service 用 ClusterIP，外部统一走 Ingress；Docker Desktop 的 NodePort 不会自动映射到 Windows，所以本机用 `port-forward` 暴露 Ingress。

### A13 Ingress 与 Service 的关系，Controller 的作用

**答：** Ingress 是 L7 路由规则（域名/路径 → Service），本身不转发流量；Ingress Controller（本项目 nginx）监听 Ingress 和 Service/Endpoints，生成并热更新 Nginx 配置，真正接收外部 HTTP 流量。

本项目 `g18-ingress` 把 `localhost` 和 `g18.course.local` 的 `/` 转到 `g18-frontend:80`，Controller 是 `ingress-nginx-controller`。

### A14 ConfigMap 与 Secret，Base64 是否加密

**答：** ConfigMap 存非敏感配置，Secret 存密码/Token 等敏感数据；Secret 默认只是 Base64 编码，不是加密，拿到 YAML 就能解出原文。真正安全要靠 RBAC、etcd 加密、Secret 不落仓库、定期轮换。

本项目 `g18-config` 放 `DB_URL/DB_USERNAME/SPRING_PROFILES_ACTIVE`，`g18-secret` 放 `DB_PASSWORD/JWT_SECRET`；仓库只提交占位示例。

### A15 PV、PVC、StorageClass

**答：** PV 是集群级存储资源；PVC 是命名空间内的存储申请，按容量/访问模式绑定 PV；StorageClass 定义动态供给的存储类型和参数，PVC 可自动创建 PV。无 StorageClass 时用静态 PV 手工绑定。

本项目用静态 `g18-mysql-pv`（5Gi，`storageClassName: manual`，hostPath `/data/g18/mysql`）+ `g18-mysql-pvc`，PVC 已 Bound。

### A16 RWO 与 MySQL 为什么用 RWO + Recreate

**答：** RWO 表示 ReadWriteOnce，同一时刻只能被一个节点以读写方式挂载。MySQL 是单写主库，多副本同时挂同一数据目录会损坏数据；`Recreate` 先停旧 Pod 再起新 Pod，保证同一时间只有一个 MySQL 挂载该卷。

本项目 MySQL `strategy: Recreate`，PVC `accessModes: [ReadWriteOnce]`；后端和前端可以多副本，MySQL 保持 1 副本。

### A17 readinessProbe 与 livenessProbe 失败后的区别

**答：** readiness 失败会把 Pod 从 Service Endpoints 摘掉，不再接流量，但容器不重启；liveness 失败会重启容器。启动慢的应用还应加 startupProbe，避免启动期间被 liveness 误杀。

本项目后端 readiness/liveness 都请求 `/api/health`，前端请求 `/`；MySQL 用 `mysqladmin ping`。当前用 initialDelay 兜底，后续可加 startupProbe。

### A18 requests 与 limits，HPA 为什么需要 requests.cpu

**答：** requests 是调度保证和资源下限，limits 是运行上限；CPU 超过 limit 会被限流，内存超过 limit 会被 OOMKilled。HPA 的 CPU 利用率是“实际用量 / requests”，没有 requests 就无法计算百分比。

本项目后端 `requests.cpu: 200m`、`limits.cpu: 500m`，HPA 目标 60%；压测时 CPU 250%，副本 2→4。

### A19 滚动更新与 rollout 命令

**答：** 滚动更新逐步用新 Pod 替换旧 Pod，配合 readiness 保证新 Pod 可用后再摘旧 Pod，做到不中断。`rollout status` 等发布完成，`rollout history` 看历史版本，`rollout undo` 回滚到上一版。

本项目 `kubectl set image deployment/g18-backend backend=g18-api:v2` 发布，`rollout undo` 回滚；F3 用不存在的 `v9-not-exist` 制造 ImagePullBackOff 后恢复 v1。

### A20 手动 kubectl scale 与 HPA 的区别

**答：** 手动 scale 把 replicas 固定为指定值，不考虑负载；HPA 根据 CPU/内存/自定义指标自动调整副本数，受 min/max 限制。两者同时操作会互相覆盖，使用 HPA 后不要再手动改 replicas。

本项目 HPA `minReplicas: 2`、`maxReplicas: 4`、CPU 60%；压测自动扩到 4，停止后缩回 2。

## 二、B 类 场景题

### B01 Compose 中 MySQL 已 depends_on，Backend 仍连库失败

**思路：** `depends_on` 只保证容器启动顺序，不保证 MySQL 初始化完成。检查 MySQL 日志是否 ready、是否配了 healthcheck、后端是否在启动时立刻连库、连接串/账号/密码/库名是否正确、网络是否同一。

**修复：** 给 MySQL 配 healthcheck，后端用 `depends_on: condition: service_healthy`；连接池加失败重试；必要时先 `docker compose up -d mysql`，healthy 后再起 backend。

本项目已这样做：MySQL `mysqladmin ping` healthy 后 backend 才启动，backend 自身也有 `/api/health`。

### B02 删除并重建 MySQL 容器后数据丢失

**原因：** 数据写在容器可写层，或用了匿名卷但重建时没复用；`docker compose down -v` 删了命名卷也会丢。**修复：** 挂命名卷 `mysql-data:/var/lib/mysql`，不要 `down -v`；验证是重建容器后查 `select count(*) from repair_order` 仍为 17。

本项目证据 `evidence/windows-local/` 中重建前后报修单都是 17 条，说明命名卷生效。

### B03 docker build 报 COPY failed

**排查：** 看 COPY 的源路径是否在构建上下文内、是否被 `.dockerignore` 排除、文件名大小写/相对路径是否正确、WORKDIR 是否切换。前端常见是 `dist/` 没先生成；后端常见是 `target/*.jar` 名字不匹配。

**修复：** 先 `npm run build` 生成 dist，再 `docker build -t g18-web:v1.2 ./frontend`；用 `docker build --no-cache` 验证不是缓存问题。

### B04 Service 没有 Endpoints，Pod 都 Running

**排查：** `kubectl get svc -o yaml` 看 selector；`kubectl get pods --show-labels` 看标签是否匹配；`kubectl get endpoints <svc>`；确认 Pod 是 Ready（readiness 失败也会被摘掉）、namespace 是否一致、targetPort 是否写错。

**修复：** 统一 `app: g18-backend` 标签，修正 targetPort，等 readiness 通过；用 `kubectl describe svc` 看 Endpoints 事件。

### B05 Backend Pod CrashLoopBackOff 的排查

**步骤：** `kubectl describe pod` 看 Events/退出码/重启次数；`kubectl logs` 看当前日志；`kubectl logs --previous` 看上次崩溃日志；检查环境变量、数据库连接、端口占用、JVM 内存、探针。

**何时用 --previous：** 容器已经重启，当前日志是新一轮的，必须看上一次崩溃前的日志才能定位启动失败原因。

本项目常见原因是 MySQL 未就绪或 `DB_PASSWORD/JWT_SECRET` 不一致。

### B06 发布后 ImagePullBackOff

**判断：** `kubectl describe pod` 的 Events 会写 `Failed to pull image`、`manifest unknown`、`403` 等；`kubectl get pod -o jsonpath='{.status.containerStatuses[0].state}'` 看等待原因。

**原因：** 镜像名/标签写错、镜像没推到仓库、私有仓库未配 imagePullSecret、网络/DNS 不通。**恢复：** 改回正确镜像 `kubectl set image ...=g18-api:v1` 或 `rollout undo`。

本项目 F3 用 `g18-api:v9-not-exist` 复现，Events 出现 `ErrImagePull/ImagePullBackOff`，回滚 v1 后恢复。

### B07 PVC 一直 Pending

**检查：** `kubectl describe pvc` 的 Events；`kubectl get pv` 看是否有匹配的容量/accessModes/storageClassName；StorageClass 是否存在、provisioner 是否正常；节点是否有可调度资源；hostPath 目录权限。

**本项目：** 静态 PV `g18-mysql-pv` 5Gi `manual`，PVC 申请 5Gi RWO，二者匹配后 Bound；若 storageClassName 不一致就会 Pending。

### B08 Pod Running 但 READY 0/1

**现象：** Pod 进程在跑，但 readinessProbe 失败，Service 不会把流量转给它，可能出现 502/503。**排查：** `kubectl describe pod` 看 probe 失败信息；`kubectl logs` 看应用是否启动完成；进容器 `wget/curl` 探针地址；检查端口、路径、context-path、启动时间。

本项目后端探针 `/api/health`，前端探针 `/`；initialDelay 分别 25s/5s。

### B09 Ingress 访问返回 502 的排查顺序

**顺序：** ① `kubectl describe ingress` 看规则和 backend；② `kubectl get svc g18-frontend` 和 `get endpoints` 是否有地址；③ 看 frontend Pod 日志和 Nginx 上游错误；④ 从 frontend 容器访问 `g18-backend:8080/api/health`；⑤ 看 backend Service/Endpoints 和 backend 日志。

**常见原因：** Service selector 不匹配、Pod 未 Ready、targetPort 错、后端没启动、Nginx 代理地址写错。

### B10 前端页面能开但接口失败

**检查：** 浏览器 Network 看请求 URL、状态码、响应体；确认 `baseURL=/api`；Nginx 是否配置 `/api/` 代理到 backend；Service/DNS 是否通；后端日志是否有 401/403/500；CORS（开发环境）和 Token 是否带上。

本项目生产由 Nginx `proxy_pass http://${BACKEND_HOST}:8080/api/`，Compose 注入 `backend`，K8s 注入 `g18-backend`。

### B11 修改 ConfigMap 后应用仍用旧配置

**原因：** 环境变量只在容器启动时注入，改 ConfigMap 不会自动改已运行容器；用 `subPath` 挂载的文件也不会自动更新。**修复：** `kubectl rollout restart deployment/g18-backend`，或删除 Pod 让其重建；确认应用是否支持热加载。

本项目 `envFrom.configMapRef` 注入，改完需重启 Deployment 才生效。

### B12 发布 v2 后探针失败，何时回滚

**步骤：** 先 `kubectl describe pod` 看 readiness/liveness 失败原因，`kubectl logs` 看启动错误；如果是配置/镜像/代码问题且短时间修不好，立即 `kubectl rollout undo deployment/g18-backend`；回滚后 `rollout status`、`get pods`、`get endpoints`、访问 `/api/health` 和业务接口确认恢复。

原则：先恢复业务，再排查根因；不要在生产上反复试错。

### B13 高峰期 HPA 不扩容

**检查：** metrics-server 是否 Available（`kubectl top pods` 有数据）；Deployment 是否设置 `requests.cpu`；HPA 的 target/min/max 是否正确；当前负载是否真的超过阈值；Pod 是否 Ready；是否处于缩容冷却窗口；集群资源是否足够调度新 Pod。

本项目 HPA `cpu 60%`、min2/max4，压测时 `kubectl get hpa` 从 2→4，说明链路正常。

### B14 Pod 被 OOMKilled

**原因：** 内存 limit 太小、应用内存泄漏、瞬时流量大、JVM 堆设置超过容器 limit。**排查：** `kubectl describe pod` 看 `Last State: OOMKilled`，`kubectl top pod` 看内存趋势，日志看是否大对象/缓存。**调整：** 提高 memory limit/request，设置合理 `-Xmx`（如容器 512Mi 时堆不要超过 70%），修泄漏。

本项目后端 limit 512Mi；若压测 OOM，应先把 `-Xmx` 调到 320m 左右并观察。

### B15 故障修复后如何证明业务已恢复

**答：** 不能只看 Pod Running。要同时看：Pod Ready、Service Endpoints 有地址、Ingress/接口返回 200、登录和核心业务流（提交→受理→完成→验收）能走通、日志无异常、数据库数据正确。最好用冒烟脚本和证据截图留档。

本项目用 `scripts/smoke-test.ps1` 跑 23 项检查，全部 PASS 才算恢复。

### B16 数据库密码写进 Dockerfile 并提交到仓库

**处理：** 立即轮换密码（旧密码视为泄露）；从 Dockerfile/代码中移除，改用环境变量/K8s Secret/配置中心；用 `git filter-repo` 或 BFG 清理历史并协调强制推送；加 secret 扫描（gitleaks）和 CI 检查；确认镜像层里也没有残留。

本项目密码只在 `.env`（忽略）和 K8s Secret 中，Dockerfile 不含密码；仓库只保留 `02-secret.example.yaml` 占位。
