# 消防监控平台

> 面向运营中心（租户）与商户的消防物联网监控平台，把前端探测器上报的火警、故障接入值守处置流程，支持后台核警派单、小程序上报跟踪与数据大屏查看。

## 📋 目录

- [项目简介](#项目简介)
- [界面预览](#界面预览)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [部署指南](#部署指南)
- [常见问题](#常见问题)

## 项目简介

平台按运营中心（租户）与商户两级组织数据，服务端按 `tenant_id` 隔离。平台管理员维护平台级资源，租户管理员、值守、外勤在后台处理报警、工单、隐患与巡查，商户通过微信小程序查看报警、上报随手拍隐患、跟踪处置进度；商户账号的数据范围由服务端强制收窄到本商户。角色与数据范围的完整定义见 [账户与组织模型](./docs/账户与组织模型.md)。

设备侧由独立采集器 `fm-acquisition-dh-wt2ga` 接收 CTWing 推送，经 RabbitMQ 汇入业务后端 `fm-server`，采集器不写业务库。后端把上行报文转成报警记录，后续走核警（含电话核警）、派单、工单、故障定时转隐患的处置流程，报警与隐患各留一条处置时间线。图片存 MinIO，通知覆盖站内信、微信订阅消息、短信与七陌外呼。

当前 P0～P4 已完成（设计基线、权限基础数据、报警闭环、隐患巡查、商户设备档案与四张大屏），P5 统计与报告处于收尾验收阶段；9 个采集器中已完成 `fm-acquisition-dh-wt2ga` 的真实报文回放入库验证，其余 8 个未开工。排期见 [新版开发计划](./docs/新版开发计划.md)。

### 核心功能

- √ 设备接入：CTWing 上行报文、实时快照、下行指令与 ACK、设备导入导出、商户楼宇平面图布点
- √ 报警处置：报警收口、商户处置、值守复核、派单、工单、故障定时转隐患、处置时间线
- √ 隐患与巡查：随手拍上报、指派、整改、审核，按工作区编排的巡查计划
- √ 档案与统计：水/电电子档案、统计分析、安全报告、四张数据大屏
- √ 权限与通知：多租户角色/菜单/工作区隔离，站内信、微信订阅消息、短信、电话外呼
- 其余 8 个采集器接入（规划中）

## 界面预览

截图取自当前实现：桌面端为管理后台与四张数据大屏，移动端为微信小程序。截图统一为 WebP，桌面图缩放至 1920 宽。

### 管理后台与数据大屏

| 登录页 | 综合监控 | 报警监控 |
| :---: | :---: | :---: |
| <img src="assets/admin-login.webp" width="420" alt="管理后台登录页：账号密码登录入口" /> | <img src="assets/screen-overview.webp" width="420" alt="综合监控大屏：关键指标、商户分布与报警概览" /> | <img src="assets/screen-alarm.webp" width="420" alt="报警监控大屏：实时报警列表与处置状态" /> |

| 巡查隐患 | 设备监控 |
| :---: | :---: |
| <img src="assets/screen-inspection.webp" width="420" alt="巡查隐患大屏：隐患分布与整改进度" /> | <img src="assets/screen-device.webp" width="420" alt="设备监控大屏：设备在线状态与实时数据" /> |

### 微信小程序

点击图片可查看原图。

| 登录 | 首页 | 报警 |
| :---: | :---: | :---: |
| <a href="assets/miniapp-login.webp"><img src="assets/miniapp-login.webp" width="240" alt="小程序登录页：手机号与微信登录入口" /></a> | <a href="assets/miniapp-home.webp"><img src="assets/miniapp-home.webp" width="240" alt="小程序首页：按角色展示的功能入口与统计卡片" /></a> | <a href="assets/miniapp-alarm.webp"><img src="assets/miniapp-alarm.webp" width="240" alt="小程序报警列表：报警状态与处置入口" /></a> |

| 巡查 | 隐患 |
| :---: | :---: |
| <a href="assets/miniapp-inspection.webp"><img src="assets/miniapp-inspection.webp" width="240" alt="小程序巡查列表：巡查计划与上报入口" /></a> | <a href="assets/miniapp-danger.webp"><img src="assets/miniapp-danger.webp" width="240" alt="小程序隐患列表：随手拍上报与整改状态" /></a> |

## 技术栈

| 分类 | 技术 | 版本 |
| ---- | ---- | ---- |
| 运行时 | JDK | 1.8（编译目标） |
| 后端框架 | Spring Boot | 2.7.18 |
| ORM | MyBatis-Plus | 3.5.3.2 |
| 认证 | Sa-Token | 1.37.0 |
| 数据库 | MySQL | 8.0（驱动 8.0.33） |
| 缓存 | Redis | 6.2 |
| 消息队列 | RabbitMQ | 3.8（Spring AMQP） |
| 对象存储 | MinIO | Java SDK 8.5.7 |
| API 文档 | Knife4j | 4.5.0 |
| 后台框架 | Vue 3 + Vue Router + Pinia | 3.4.38 / 4.4.5 / 2.2.4 |
| 后台构建 | Vite + TypeScript | 5.4.8 / 5.5.4 |
| 后台 UI | Element Plus + ECharts | 2.7.8 / 5.5.1 |
| 小程序 | 微信原生小程序 + TypeScript + Vant Weapp | 基础库 3.4.10+ / 5.5.4 / 1.11.7 |
| 构建工具 | Maven / pnpm | 3.9.8 / 8.15.9 |

## 项目结构

```text
fire-monitoring/                   仓库根（不是 Maven 工程）
├── fm-parent/                     后端唯一 parent：版本管理 + 聚合 common/framework/server
│   ├── pom.xml                    Maven 构建入口，定义 JDK 1.8 与各依赖版本
│   ├── fm-common/                 响应体、业务异常、常量、工具
│   ├── fm-framework/              安全、MyBatis-Plus、Redis、Web 全局配置、租户上下文、全局异常
│   └── fm-server/                 启动类 FmApplication + 业务模块
│       └── src/main/java/com/fm/  按业务域分包：system、device、dict、file、alarm、danger、
│                                  inspection、workorder、monitor、statistic、notification、
│                                  report、miniapp
├── fm-acquisition-dh-wt2ga/       CTWing 推送采集器（独立工程，parent 指向 fm-parent）
├── fm-admin/                      管理后台与四张数据大屏（Vue 3 + Vite + Element Plus）
├── fm-miniapp/                    微信小程序（微信原生 + TypeScript + Vant Weapp）
├── assets/                        README 界面预览截图（WebP）
├── deploy/                        docker-compose、建表/迁移/种子 SQL 与部署说明
├── docs/                          需求、设计、消息契约与排错文档
├── logs/                          运行日志
└── scripts/                       构建、迁移、重置数据库与一键启动脚本
```

`fm-server` 模块内固定分层为 `controller / service / service.impl / mapper / entity / dto / vo / converter`，模块专属 `constant / util`；扩展子包有 `mq`（消息监听与拓扑）、`job`（定时任务）、`event`（领域事件）、`config`、`seed`（演示数据）、`support`。后端构建入口为 `fm-parent/pom.xml`，采集器构建入口为 `fm-acquisition-dh-wt2ga/pom.xml`。

## 环境要求

- JDK 8（项目编译目标为 1.8；`scripts/build-jdk8.bat` 优先使用本机 JDK 8，未找到时沿用当前 `JAVA_HOME`）
- Maven 3.9+
- Node.js 18+、npm 9+；管理后台用 pnpm 8.15.9
- MySQL 8.0、Redis 6.2、RabbitMQ 3.8、MinIO：可用 `deploy/docker-compose.yml` 一键启动
- 微信开发者工具稳定版，基础库 3.4.10 及以上，以及已认证小程序 AppID（游客模式只能在模拟器预览）

## 快速开始

### 后端

```bat
rem 1. 启动中间件：MySQL / Redis / RabbitMQ / MinIO；已有数据卷需手动补执行 deploy\mysql\init\V1__init.sql
docker compose -f deploy\docker-compose.yml up -d

rem 2. 打包后端与采集器，产物在 fm-parent\fm-server\target\ 和 fm-acquisition-dh-wt2ga\target\
scripts\build-jdk8.bat

rem 3. 连本机 compose 时覆盖默认地址（application.yml 默认指向 192.168.1.20），须与后续启动在同一窗口
set MYSQL_HOST=127.0.0.1
set REDIS_HOST=127.0.0.1
set RABBITMQ_HOST=127.0.0.1
set MINIO_ENDPOINT=http://127.0.0.1:9000
rem MinIO 凭据取 compose 的 MINIO_ROOT_USER / MINIO_ROOT_PASSWORD，测试环境已改时按实际值覆盖
set MINIO_ACCESS_KEY=minioadmin
set MINIO_SECRET_KEY=minioadmin

rem 4. 空库首次初始化：创建租户、角色、菜单与演示账号；已有数据的库跳过本步
java -jar fm-parent\fm-server\target\fm-server-1.0.0-SNAPSHOT.jar --spring.profiles.active=p1seed

rem 5. 常规启动 fm-server，默认端口 8080；接口文档 http://localhost:8080/doc.html
java -jar fm-parent\fm-server\target\fm-server-1.0.0-SNAPSHOT.jar

rem 6. 健康检查，返回 {"status":"UP"} 即启动成功
curl http://localhost:8080/actuator/health

rem 7. 单元测试（不依赖中间件，JDK 8 下执行）
mvn -B -f fm-parent\pom.xml test -Dmaven.test.skip=false
```

一键演示可用 `scripts\start-demo.bat`：它会拉起 compose、执行 V1/V2、以 `p1seed` 启动后端并启动后台开发服务器；仅适用于全新数据卷，已有数据改用 `scripts\migrate-v2.bat`。

### 管理后台

```bash
# 1. 进入后台目录
cd fm-admin

# 2. 安装依赖（按 pnpm 8.15.9）
npx --yes pnpm@8.15.9 install

# 3. 启动开发服务器，浏览器访问 http://localhost:5174
npx --yes pnpm@8.15.9 dev

# 4. 类型检查 + 生产构建，产物在 fm-admin/dist/
npx --yes pnpm@8.15.9 check
```

代理目标默认 `http://127.0.0.1:8080`，改后端端口时设置 `VITE_API_TARGET`。高德地图的 `VITE_AMAP_KEY` / `VITE_AMAP_SECURITY_CODE` 写在未被 git 跟踪的 `fm-admin/.env.local`。

### 微信小程序

```bash
# 1. 进入小程序目录
cd fm-miniapp

# 2. 安装依赖（Vant Weapp）
npm install

# 3. 类型检查（可选）
npm run typecheck
```

用微信开发者工具导入 `fm-miniapp` 根目录，在 `project.config.json` 填写已认证 AppID，工具栏执行「工具 → 构建 npm」生成 `miniprogram/miniprogram_npm`，再点「编译」预览。开发版 API 默认 `http://127.0.0.1:8080/api/mp`；真机调试需在公众平台配置合法域名，或暂时关闭 `urlCheck`。

### 采集器（CTWing 推送接入）

```bat
rem 1. 先启动 fm-server 声明 MQ 队列，再启动采集器；默认监听 9092
java -jar fm-acquisition-dh-wt2ga\target\fm-acquisition-dh-wt2ga-1.0.0-SNAPSHOT.jar

rem 2. 日志出现 device registry refreshed, sn=N, aep=M 才算注册表加载成功；aep 为 0 表示设备哈希缺少 aepId
```

CTWing 控制台的回调地址为 `http://<采集器外网地址>:9092/fm-dh-wt2ga/callback`。采集器只投递 RabbitMQ，不写业务库；回放验证步骤见 [fm-acquisition-dh-wt2ga/README.md](./fm-acquisition-dh-wt2ga/README.md)。

## 配置说明

配置项均带开发默认值，可用环境变量覆盖；密码类默认值只用于本地演示。

| 配置项 | 说明 | 默认值 |
| ---- | ---- | ---- |
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DATABASE` | 数据库地址与库名，连本机 compose 改为 `127.0.0.1` | `192.168.1.20` / `3306` / `fm_p1` |
| `MYSQL_USERNAME` / `MYSQL_PASSWORD` | 数据库账号 | `root` / `123456` |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | Redis 连接 | `192.168.1.20` / `6379` / `123456` |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` / `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` | RabbitMQ 连接与控制台账号 | `192.168.1.20` / `5672` / `admin` / `123456` |
| `SERVER_PORT` | fm-server 端口 | `8080` |
| `MINIO_ENDPOINT` / `MINIO_BUCKET` | MinIO API 地址与桶名，桶启动时自动创建并设为公共只读 | `http://192.168.1.20:9000` / `fm-files` |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` | 必须与 compose 的 `MINIO_ROOT_USER` / `MINIO_ROOT_PASSWORD` 一致，否则上传 503 或启动失败 | 见 `deploy/docker-compose.yml` |
| `WX_MA_APP_ID` / `WX_MA_SECRET` | 微信登录凭据，未配置时微信登录返回 503 | 空 |
| `WX_MA_ALARM_TEMPLATE_ID` / `WX_MA_SUBSCRIBE_STATE` | 订阅模板 ID 与环境；未配置模板时自动跳过推送 | 空 / `developer`（生产改 `formal`） |
| `FM_WX_MOCK_LOGIN` | 开发/体验版显示手机号登录入口 | `true` |
| `FM_CALL_MOCK` | `true` 时七陌外呼返回模拟成功并写通话记录 | `false` |
| `FM_CALLBACK_TOKEN` | 外呼回调令牌（查询参数 `token` 或请求头 `X-Callback-Token`），生产必须换随机值 | `fm-dev-callback` |
| `VITE_API_TARGET` | 管理后台代理的后端地址 | `http://127.0.0.1:8080` |

小程序侧的接口地址在 `fm-miniapp/miniprogram/config/index.ts`：开发版用 `DEV_API_BASE`，体验版/正式版用 `RELEASE_API_BASE`，未替换占位域名时正式版会提示「正式 API 域名未配置」，不会静默连本地。订阅消息模板字段需为 `thing1`（报警位置）、`time2`（报警时间）、`thing3`（报警类型）、`thing4`（商户），一次授权只能发一条。

## 部署指南

后端用 `scripts\build-jdk8.bat` 打包，产物为 `fm-parent\fm-server\target\fm-server-1.0.0-SNAPSHOT.jar`；生产环境用环境变量注入全部凭据，并设 `KNIFE4J_PRODUCTION=true` 关闭在线文档，再执行 `java -jar` 启动。日志由 `logback-spring.xml` 输出到 `logs/`。已有库升级按 [deploy/README.md](./deploy/README.md) 的顺序执行增量脚本（V5 下线旧菜单、V6 字典租户隔离、V8 拆分隐患审批均须在发布对应前后端前执行，执行前先备份）；空库用 `--spring.profiles.active=p1seed` 初始化。

管理后台执行 `npx --yes pnpm@8.15.9 build`，把 `fm-admin/dist/` 交给 Nginx 托管。小程序发布前把 `RELEASE_API_BASE` 换成以 `/api/mp` 结尾的正式 HTTPS 网关，在公众平台配置 request / uploadFile 合法域名，用开发者工具上传体验版后提交审核，审核通过再发布。采集器打包后以 `java -jar` 启动，端口与根路径可用 `CTWING_PUSH_PORT`、`CTWING_PUSH_CONTEXT` 覆盖，改根路径后 CTWing 控制台订阅地址要同步改；CTWing 不提供签名，暴露面靠反向代理或 IP 白名单控制。

本仓库的 compose 是单机编排，没有集群与高可用。上生产还需替换所有默认密码、把 MinIO 改为私有 bucket + CDN 或临时签名、补上监控告警，并在多实例部署前给定时任务引入分布式锁或独立任务进程。

## 常见问题

**Q: 导入 SQL 报 `Incorrect string value: '\xE6...'`？**
A: Windows 命令行客户端缺少字符集参数。执行时加 `--default-character-set=utf8mb4`，例如 `docker exec -i fm-mysql mysql --default-character-set=utf8mb4 -uroot -p123456 fm_p1 < deploy\mysql\init\V1__init.sql`。

**Q: 巡查/工单接口 500，日志提示表不存在？**
A: `deploy/mysql/init/V1__init.sql` 未执行。初始化目录只在数据卷首次创建时运行，已有数据卷需手动补执行；改过初始化 SQL 但库没变也是同一原因。

**Q: 图片上传返回 503，或 fm-server 启动即退出？**
A: MinIO 应用侧凭据与 compose 的 `MINIO_ROOT_USER` / `MINIO_ROOT_PASSWORD` 不一致。在与启动应用的同一进程环境中注入 `MINIO_ACCESS_KEY`、`MINIO_SECRET_KEY`，并确认 `MINIO_ENDPOINT` 指向本机映射端口；先确认 `/actuator/health` 为 UP，再上传图片验证。

**Q: 已初始化租户但字典为空？**
A: 先启动了 `p1seed` 再导入 V3/V4 字典种子时会出现这种情况。执行一次 `deploy/mysql/migration/V6__tenant_dict.sql`，脚本幂等，会把平台基线字典补齐到各租户。

**Q: 派单时找不到工作区或处理人？**
A: V5 导入真实商户后未回写工作区绑定。执行 `deploy/seed/V7__bind_default_work_area.sql`（可重复执行）。

**Q: 隐患查询报缺 `audit_by_name` 列，新页面被路由守卫弹回首页？**
A: 已有库未执行 `deploy/mysql/migration/V8__split_danger_duty.sql`。先备份 `sys_menu`、`sys_role_menu`、`b_danger`，再执行该脚本，然后重启后端。

**Q: 采集器日志出现 `unregistered device`？**
A: Redis 中 `fm:device:all` 与 `fm:device:{sn}` 尚未由 fm-server 写入，或注册表条目缺少 `aepId`。先启动 fm-server 并确认日志 `device registry refreshed` 中的 `aep` 不为 0。

**Q: 回放同一 SN 的报警只入库一条？**
A: `AlarmServiceImpl.isDuplicateAlarm` 按 `sn + alarmType + 未恢复` 判重，旧报警未恢复时新报警会被吞掉。先把旧报警恢复，再回放。
