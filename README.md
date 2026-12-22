![备件全生命周期管理系统](docs/images/banner.svg)

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-ec7935">
  <img alt="Spring Boot 3.4.4" src="https://img.shields.io/badge/Spring_Boot-3.4.4-579633?logo=springboot&amp;logoColor=white">
  <img alt="Vue 3" src="https://img.shields.io/badge/Vue-3-16876d?logo=vuedotjs&amp;logoColor=white">
  <img alt="Element Plus" src="https://img.shields.io/badge/Element_Plus-2-337ecc">
  <img alt="MySQL 8" src="https://img.shields.io/badge/MySQL-8-175681?logo=mysql&amp;logoColor=white">
</p>

# 备件全生命周期管理系统

一批传感器还剩多少件，库存是否足够？其中某一件何时入库、经过几次维修、是否已经返厂？系统用**库存台账**回答数量问题，用**序列号（SN）**追踪单件备件的去向和处理记录。

[功能特色](#功能特色) · [运行截图](#运行截图) · [技术架构](#技术架构) · [快速启动](#快速启动) · [项目结构](#项目结构)

## 功能特色

| 工作场景 | 系统支持 |
| --- | --- |
| 采购与入库 | 登记采购单，关联入库记录，使用 Excel 模板批量导入 |
| 仓库盘点 | 按备件和库位查看数量，设置安全库存，提醒库管员处理低库存 |
| 领用与调拨 | 提交领用和返还申请，审核处理，跟踪调拨记录 |
| 故障处理 | 创建工单、接单维修、跟踪处理进度并登记验收结果 |
| 返厂与报废 | 记录返厂物流和维修结果，提交报废申请并审核 |

前端为采购员、库管员、现场工程师、二级维修人员和管理员显示不同菜单。具体入口见 [IndexView.vue](spare-parts-front/src/components/IndexView.vue)。

## 运行截图

以下截图来自本项目构建后的 Vue 页面。浏览器使用模拟接口返回演示数据，仓库不包含这些业务记录。

### 库存台账

在「库存管理」中对照当前数量和安全库存。图中的光电传感器现有 24 件，安全库存为 10 件。

![库存管理页面，展示各库位的备件数量与安全库存](docs/images/inventory.png)

### 按 SN 追溯单件备件

在同一页输入 `SP-2026-0018`，即可查看这件传感器的型号、厂商和入库时间。展开下方各栏可核对故障、出入库、调拨、返厂和报废记录。

![按序列号查询光电传感器的基本信息和历史记录](docs/images/lifecycle.png)

## 技术架构

```mermaid
flowchart TB
    UI["Vue 3 · Vue Router · Element Plus"]:::ui
    API["Spring Boot 3.4 · REST Controller"]:::api
    S["Service · 业务处理"]:::api
    DB[("MySQL 8")]:::data
    R["Spring Data JPA · Repository"]:::data
    F["本地文件 · uploads"]:::data
    A["Spring AOP · 日志与计时"]:::ops
    P["Prometheus"]:::ops
    UI -->|Axios / HTTP| API
    API --> S --> R --> DB
    API --> R
    API --> F
    A -.-> API
    A -.-> S
    P -.->|Actuator 指标采集| API
    classDef ui fill:#123252,stroke:#52d2ed,color:#fff
    classDef api fill:#144d75,stroke:#65bcff,color:#fff
    classDef data fill:#115e59,stroke:#5eead4,color:#fff
    classDef ops fill:#443778,stroke:#b6abff,color:#fff
```

**追踪一次查询**　[库存页面](spare-parts-front/src/components/Inventory.vue) 发起 `GET /lifecycle/{sn}`，[控制器](spare-parts-back/src/main/java/com/example/controller/Spare_partController.java) 汇总各类记录并返回。方法上的 `@LogExecutionTime` 由[计时切面](spare-parts-back/src/main/java/com/example/aspect/ExecutionTimeAspect.java)处理，便于从日志查看查询耗时。

**运行监控**　Spring Boot Actuator 通过 `/actuator/prometheus` 提供指标。[Prometheus 配置](prometheus.yml)默认每 15 秒采集一次，启动主应用时可以省略监控服务。

## 快速启动

准备 JDK 17、Maven 3.9、MySQL 8 和 Node.js 22。以下命令使用 PowerShell。

> [!WARNING]
> 当前版本适合本地演示。登录接口返回密码字段，部分接口允许匿名访问。请使用独立测试库和临时账号，避免使用真实业务数据或直接暴露到公网。

### 1. 获取源码并创建数据库

```powershell
git clone https://github.com/yhg-xxx/spare-parts.git
cd spare-parts
mysql -u root -p -e "CREATE DATABASE parts2 CHARACTER SET utf8mb4;"
```

### 2. 启动后端

```powershell
cd spare-parts-back
$env:SPRING_DATASOURCE_USERNAME = "root"
$env:SPRING_DATASOURCE_PASSWORD = Read-Host "MySQL 密码" -MaskInput
$env:SERVER_ADDRESS = "127.0.0.1"
mvn spring-boot:run
```

`-MaskInput` 需要 PowerShell 7.1 或以上。默认连接 `localhost:3306/parts2`，可通过 `SPRING_DATASOURCE_URL` 覆盖。Hibernate 启动时根据实体更新表结构。访问 [健康检查](http://localhost:9999/actuator/health)，确认状态为 `UP`。

### 3. 创建演示账号并启动前端

在仓库根目录打开第二个 PowerShell 窗口。空库首次运行时执行一次以下命令，记住自己输入的临时密码。

```powershell
$user = @{
    name = "demo"
    password = Read-Host "设置演示密码" -MaskInput
    role = "库管员"
    workshop = "检修车间"
} | ConvertTo-Json
Invoke-RestMethod http://localhost:9999/login/user -Method Post -ContentType "application/json; charset=utf-8" -Body $user | Select-Object name, role
```

```powershell
cd spare-parts-front
npm ci
npm run dev
```

打开 [前端页面](http://localhost:5173)，使用 `demo` 和刚设置的密码登录。先从「基础信息」维护备件和仓库，再进入「库存管理」。请使用 Vite 页面，后端自带的静态资源是早期构建版本。

## 项目结构

```text
spare-parts/
├── spare-parts-front/
│   └── src/
│       ├── components/       角色菜单与业务页面
│       ├── router.js         页面路由
│       └── main.js           应用入口与 Axios 配置
├── spare-parts-back/src/main/
│   ├── java/com/example/
│   │   ├── controller/       HTTP 接口
│   │   ├── service/          业务处理
│   │   ├── dao/              数据访问
│   │   ├── entity/           数据表映射
│   │   ├── dto/              请求与响应对象
│   │   └── aspect/           计时、日志与异常处理
│   └── resources/            应用配置与静态文件
├── docs/images/              项目封面与截图
└── prometheus.yml            指标采集配置
```
