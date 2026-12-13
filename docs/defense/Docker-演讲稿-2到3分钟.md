# T05 Docker 答辩演讲稿（2-3 分钟）

各位老师好，我是王亮，Docker 课程我在 G18 组，项目是 T05 校园网络与机房故障报修平台。我们组的故障类型是 F3，发布镜像故障。

镜像方面，后端使用多阶段构建，构建阶段用 JDK 和 Maven，运行阶段只保留 JRE 和 Jar，并用非 root 用户运行；前端是 dist 加 Nginx。镜像使用明确版本标签，比如 `g18-api:v1` 和 `g18-web:v1.2`。

Compose 里定义了前端、后端和 MySQL 三个服务，放在自定义网络里。只暴露前端 8081，后端和 MySQL 通过服务名内部访问，MySQL 使用具名卷保存数据。

Kubernetes 里使用 Namespace `enterprise-g18`，后端和前端各 2 个副本，MySQL 1 个副本，配置了 Service、Ingress、PVC 和健康检查。HPA 目标 CPU 60%，压测时副本从 2 扩到 4。

F3 演练中，我发布不存在的镜像 `v9-not-exist`，Pod 进入 ImagePullBackOff，旧 Pod 继续服务；确认后用 `rollout undo` 回到 v1，Pod 和 Endpoints 恢复。证据都在 `evidence` 目录。我的汇报到这里，谢谢各位老师。
