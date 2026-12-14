# Docker 答辩演讲稿（按 PPT 逐页）

总时长约 3 分钟，每页对应一张 PPT。

| 页码 | 页面 | 时长 |
| --- | --- | --- |
| 1 | 封面 | 10 秒 |
| 2 | 项目与课程任务 | 20 秒 |
| 3 | 镜像构建 | 25 秒 |
| 4 | Docker Compose | 25 秒 |
| 5 | Kubernetes | 25 秒 |
| 6 | HPA | 20 秒 |
| 7 | 发布、回滚与滚动更新 | 20 秒 |
| 8 | F3 故障演练 | 20 秒 |
| 9 | 总结 | 15 秒 |

## 第 1 页 封面（10 秒）

各位老师好，我的 Docker 项目是 T05 平台的容器化部署与运维，组号 G18，故障类型 F3。

## 第 2 页 项目与课程任务（20 秒）

项目有前端、后端和 MySQL 三个单元。课程任务是构建镜像、Compose 编排、Kubernetes 部署，并完成 F3 镜像故障演练。

## 第 3 页 镜像构建（25 秒）

后端用多阶段构建，构建阶段用 JDK 和 Maven，运行阶段只保留 JRE 和 Jar，非 root 运行；前端是 dist 加 Nginx。镜像标签用 v1 和 v1.2。

## 第 4 页 Docker Compose（25 秒）

Compose 定义前端、后端和 MySQL 三个服务，加入同一网络。只暴露前端 8081，后端和 MySQL 通过服务名内部访问，MySQL 用数据卷持久化。

## 第 5 页 Kubernetes（25 秒）

Kubernetes 使用 enterprise-g18 命名空间，后端和前端各 2 个副本，MySQL 1 个副本，配置 Service、Ingress、PVC 和健康检查。

## 第 6 页 HPA（20 秒）

HPA 目标 CPU 60%，后端 requests.cpu 是 200m。压测时副本从 2 扩到 4，停止压测后缩回 2。

## 第 7 页 发布、回滚与滚动更新（20 秒）

发布用 set image，rollout status 等待完成，history 看历史，undo 回滚；滚动更新配合 readiness 探针。

## 第 8 页 F3 故障演练（20 秒）

F3 发布不存在的镜像 v9-not-exist，Pod 进入 ImagePullBackOff，旧 Pod 继续服务；rollout undo 回到 v1 后 Endpoints 恢复。

## 第 9 页 总结（15 秒）

项目完成了镜像、Compose、Kubernetes、HPA 和 F3 回滚，证据在 evidence 目录。我的汇报到这里，谢谢各位老师。
