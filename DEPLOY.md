# MallDemo 部署说明（Java EE 8 / Tomcat 9 / MySQL 8）

本文件是本项目部署的唯一入口，按顺序执行即可复现。若某一步失败，先看第 6 节"故障分支"。

## 1. 环境前提

| 项 | 取值 |
|---|---|
| JDK | 8 或 11（已验证 OpenJDK 1.8.0_504 Temurin） |
| Maven | 3.8 及以上（已验证 3.9.16） |
| 服务器 | Apache Tomcat 9（**不要用 Tomcat 10+**，本项目全部为 javax.*） |
| 数据库 | MySQL 8.0，端口 3306 |

## 2. 初始化数据库

```sql
-- 库名固定为 mall_db，脚本见 sql/init.sql
mysql -uroot -p < sql/init.sql
```

执行后**必须校验记录数**，否则登录成功但商品列表为空：

```sql
USE mall_db;
SELECT COUNT(*) FROM t_product;   -- 期望 15
```

## 3. 修改数据库连接配置

连接参数外置在 `src/main/resources/db.properties`（会打进 WAR 的 classpath），换机器只需改这一个文件，不必改 Java 代码：

```properties
driverClassName=com.mysql.cj.jdbc.Driver
url=jdbc:mysql://localhost:3306/mall_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
username=root
password=你的本机密码
```

驱动依赖已在 `pom.xml` 中声明：`com.mysql:mysql-connector-j:8.0.33`（runtime 范围）。

## 4. 构建

```bash
mvn clean package
```

产物为 `target/MallDemo.war`（项目已配置 maven-war-plugin 3.3.2，finalName 为 MallDemo）。

## 5. 部署与验证

1. 停止 Tomcat（避免 class 被占用导致覆盖失败）。
2. 删除 `webapps/MallDemo` 旧解压目录，把新的 `MallDemo.war` 复制到 `webapps/`。
3. 启动 Tomcat，访问 `http://localhost:8080/MallDemo/`。
4. 用测试账号 `admin / 123456` 登录，商品列表应显示 15 条商品。
5. 依次验证：加入购物车 → 结算（需先新增收货地址）→ 提交订单 → 我的订单出现该订单。

## 6. 故障分支

| 现象 | 日志关键字 | 成因与处置 |
|---|---|---|
| 启动时端口被占 | `BindException` | 8080 被其他进程占用：`netstat -ano | findstr :8080` 查 PID 后结束，或改 `conf/server.xml` 的 Connector 端口 |
| 部署后页面还是旧的 | 无报错 | `webapps/MallDemo` 解压目录残留：停 Tomcat，删掉该目录与新包一起重启 |
| 页面抛 `HTTP 500`，日志报连接失败 | `Access denied for user` / `Communications link failure` | `db.properties` 账号密码或库名不对；MySQL80 服务未启动 |
| 启动报 `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | 类找不到 | WAR 里没打进驱动：确认 `pom.xml` 中有 mysql-connector-j 的 runtime 依赖后重新 package |
| 报 `javax/servlet/...` 找不到 | `NoClassDefFoundError` | 误用了 Tomcat 10+（jakarta 命名空间），换回 Tomcat 9 |
| 未登录直接访问购物车被跳转 | 无报错 | 这是 `LoginFilter` 的预期行为，属正常拦截 |

## 7. 目录与上下文

- 上下文路径由 WAR 文件名决定：`MallDemo.war` → `/MallDemo`。
- 页面在 `src/main/webapp`，Servlet 在 `src/main/java/com/mall/web`，DAO 在 `com/mall/dao`，连接工具在 `com/mall/util/DBUtil`。
