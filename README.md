# HMS - Health Management System

基于 **Spring Boot + MyBatis + Vue3 + Maven** 的前后端分离 Web 项目。

## 模块说明

| 模块        | 说明                         |
|-------------|------------------------------|
| hms_common  | 公共模块：统一响应、常量、工具类 |
| hms_pojo    | 实体模块：Entity、DTO 等       |
| hms_server  | 主应用模块：启动类、Controller、Service、Mapper |

## 技术栈

- **后端**: Spring Boot 3.2、MyBatis、MySQL、Maven 3.9.x
- **前端**: Vue 3（见 `hms_web` 目录，前后端分离独立运行）

## 环境要求

- JDK 17+
- Maven 3.9.x
- MySQL 8.x（可选：首次运行可先不建库，健康检查接口不依赖数据库）

## 在 IntelliJ IDEA 中启动与使用

### 1. 打开项目

- **File → Open**，选择项目根目录 `hms`（包含 `pom.xml` 的文件夹），点 **OK**。
- 若提示 “Load Maven Project”，选择 **Load**，等待 IDEA 导入 Maven 模块并下载依赖。

### 2. 配置 JDK 与 Maven

- **JDK 17**：**File → Project Structure → Project**，将 **Project SDK** 设为 JDK 17。
- **Maven**：**File → Settings → Build, Execution, Deployment → Build Tools → Maven**，确认 **Maven home path** 指向本机 Maven（建议 3.9.x），**User settings file** 按需配置。

### 3. 数据库准备（使用用户模块时必做）

1. 启动 MySQL，在库中执行：
   ```sql
   CREATE DATABASE hylee_hms CHARACTER SET utf8mb4;
   USE hylee_hms;
   ```
2. 执行建表脚本：在 `hms_server/src/main/resources/sql/` 目录中，依次执行：

   - `users.sql`：创建 `users` 表（用户基本信息）
   - `user_body_metrics.sql`：创建 `user_body_metrics` 表（用户身体基础指标）

   可在 IDEA 中连接数据库后执行这些脚本，或在命令行执行：

   ```bash
   mysql -u root -p hylee_hms < hms_server/src/main/resources/sql/users.sql
   mysql -u root -p hylee_hms < hms_server/src/main/resources/sql/user_body_metrics.sql
   ```
3. 若数据库账号/密码与默认不同，修改 `hms_server/src/main/resources/application.yml` 中的 `spring.datasource`。

### 4. 在 IDEA 中启动后端

1. 在项目结构中找到 **hms_server → src/main/java → com.hms**，打开 **HmsApplication.java**。
2. 在类内或 `main` 方法左侧点击绿色运行按钮，选择 **Run 'HmsApplication'**。
3. 控制台出现 “HMS启动成功” 且无报错即表示后端已启动，默认端口 **8080**，上下文路径 **/api**。
4. 浏览器访问 `http://localhost:8080/api/health`，若返回 JSON 则说明后端正常。

**无 MySQL 时**：在 **Run → Edit Configurations** 中为 **HmsApplication** 添加 **Active profiles**：`dev`，则使用 H2 内存库，无需 MySQL。

### 5. 启动前端

- **方式一（推荐）**：在 IDEA 底部打开 **Terminal**，执行：
  ```bash
  cd hms_web
  npm install
  npm run dev
  ```
- **方式二**：在系统终端进入 `hms_web` 目录，执行上述命令。

前端默认运行在 **http://localhost:5173**，会自动代理 `/api` 到后端 `http://localhost:8080`。

### 6. 使用项目

1. 浏览器打开 **http://localhost:5173**。
2. 先 **注册** 账号（用户名 4–32 位字母数字下划线，密码 6–20 位），再 **登录**。
3. 登录后默认进入 **身体基础指标** 页面，可查看/新增/修改/删除身体指标；也可进入 **个人中心** 查看/修改资料、**修改密码**，或 **退出登录**。
4. 使用 Postman 等工具测试 API 时，基础地址为 `http://localhost:8080/api`；需认证的接口在请求头添加：`Authorization: Bearer <登录返回的 access_token>`。

---

## 启动方式（命令行）

### 1. 启动后端（hms_server）

在项目根目录执行：

```bash
mvn clean install
mvn -pl hms_server spring-boot:run
```

或在 IDE 中直接运行 `com.hms.HmsApplication`。

启动后访问：`http://localhost:8080/api/health` 可验证后端是否正常。

**无 MySQL 时**：可使用 dev 配置（H2 内存库）启动：`mvn -pl hms_server spring-boot:run "-Dspring-boot.run.profiles=dev"`

### 2. 数据库配置

默认使用 MySQL，配置见 `hms_server/src/main/resources/application.yml`：

- **地址**: localhost:3306
- **数据库名**: hylee_hms
- **用户名**: root
- **密码**: 123456

首次使用请创建数据库：`CREATE DATABASE hylee_hms CHARACTER SET utf8mb4;`

**用户模块**：需先执行建表脚本 `hms_server/src/main/resources/sql/users.sql` 创建 `users` 表后，方可使用注册/登录/个人信息等接口。

### 3. 启动前端（Vue3）

```bash
cd hms_web
npm install
npm run dev
```

前端开发服务器默认会代理 API 到后端（见 `hms_web/vite.config.js`）。

## 项目结构

```
hms/
├── pom.xml                 # 父 POM
├── hms_common/             # 公共模块
├── hms_pojo/               # 实体模块
├── hms_server/             # 主应用（启动类在此）
└── hms_web/                # Vue3 前端（前后端分离）
```

## Maven 版本

建议使用 Maven 3.9.12：在项目根目录执行 `mvn -v` 确认版本。
