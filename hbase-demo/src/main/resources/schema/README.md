
# HBase Demo 项目初始化说明

## 项目概述

这是一个基于 Spring Boot 3+ 的 HBase 演示项目，用于展示 HBase 的基本操作。

## HBase 表结构

### user 表

**表名**: `user`

**列族**: `info`

**列定义**:
| 列名 | 类型 | 描述 |
|------|------|------|
| name | String | 用户姓名 |
| age | Integer | 用户年龄 |
| email | String | 用户邮箱 |
| phone | String | 用户手机号 |
| address | String | 用户地址 |
| createTime | Long | 创建时间戳 |
| updateTime | Long | 更新时间戳 |

**RowKey**: userId（用户ID）

## 初始化步骤

### 1. 启动 HBase

确保 Docker 中运行的 HBase 服务已启动：

```bash
# 查看运行状态
docker ps

# 如果未运行，启动 HBase
docker start <hbase_container_name>
```

### 2. 执行初始化脚本

```bash
# 进入 HBase Shell
docker exec -it <hbase_container_name> hbase shell

# 或者直接执行脚本
docker exec -it <hbase_container_name> hbase shell /path/to/init_hbase.hbase
```

### 3. 验证初始化

```bash
# 列出所有表
list

# 查看表结构
describe 'user'

# 扫描数据
scan 'user'
```

## API 接口说明

### 健康检查
```
GET /api/hbase/health
```

### 表管理
```
POST   /api/hbase/table/{tableName}          # 创建表
DELETE /api/hbase/table/{tableName}          # 删除表
GET    /api/hbase/table/{tableName}/exists   # 检查表是否存在
GET    /api/hbase/table/{tableName}/describe # 获取表描述
GET    /api/hbase/table/{tableName}/count    # 获取行数
GET    /api/hbase/tables                     # 列出所有表
```

### 数据操作
```
POST   /api/hbase/table/{tableName}/put      # 插入数据
GET    /api/hbase/table/{tableName}/get/{rowKey}        # 获取单行
GET    /api/hbase/table/{tableName}/get/{rowKey}/column # 获取指定列
DELETE /api/hbase/table/{tableName}/row/{rowKey}        # 删除行
DELETE /api/hbase/table/{tableName}/row/{rowKey}/column # 删除列
```

### 扫描操作
```
GET /api/hbase/table/{tableName}/scan              # 全表扫描
GET /api/hbase/table/{tableName}/scan/range        # 范围扫描
GET /api/hbase/table/{tableName}/scan/prefix/{prefix} # 前缀扫描
```

### 用户 CRUD
```
POST   /api/hbase/user           # 创建用户
GET    /api/hbase/user/{userId}  # 获取用户
PUT    /api/hbase/user/{userId}  # 更新用户
DELETE /api/hbase/user/{userId}  # 删除用户
GET    /api/hbase/users          # 获取所有用户
GET    /api/hbase/users/prefix/{prefix}  # 前缀搜索用户
```

### 批量操作
```
POST   /api/hbase/users/batch    # 批量插入用户
DELETE /api/hbase/users/batch    # 批量删除用户
```

## 测试示例

### 创建用户
```bash
curl -X POST http://localhost:8080/api/hbase/user \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user006",
    "name": "孙八",
    "age": 29,
    "email": "sunba@example.com",
    "phone": "13800138006",
    "address": "成都市武侯区"
  }'
```

### 获取用户
```bash
curl http://localhost:8080/api/hbase/user/user001
```

### 更新用户
```bash
curl -X PUT http://localhost:8080/api/hbase/user/user001 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "张三（更新）",
    "age": 29
  }'
```

### 删除用户
```bash
curl -X DELETE http://localhost:8080/api/hbase/user/user006
```

### 查询所有用户
```bash
curl http://localhost:8080/api/hbase/users
```

### 前缀搜索
```bash
curl http://localhost:8080/api/hbase/users/prefix/user00
```

## 配置说明

修改 `application.yml` 配置 HBase 连接：

```yaml
hbase:
  zookeeper:
    quorum: localhost    # ZooKeeper 地址
    port: 2181           # ZooKeeper 端口
    znode:
      parent: /hbase     # HBase 在 ZooKeeper 中的根节点
```

## 技术栈

- Java 17
- Spring Boot 3.2.0
- HBase 2.1.3
- Maven

## 项目结构

```
tech-hbase/
├── pom.xml                          # 父工程配置
└── hbase-demo/                      # HBase 演示模块
    ├── pom.xml                      # 模块配置
    └── src/
        └── main/
            ├── java/
            │   └── com/example/hbase/demo/
            │       ├── HBaseDemoApplication.java    # 启动类
            │       ├── config/
            │       │   └── HBaseConfig.java         # HBase 配置
            │       ├── controller/
            │       │   └── HBaseController.java     # REST API
            │       ├── entity/
            │       │   └── User.java                # 用户实体
            │       └── service/
            │           ├── HBaseService.java        # 服务接口
            │           └── impl/
            │               └── HBaseServiceImpl.java # 服务实现
            └── resources/
                ├── application.yml                  # 应用配置
                └── schema/
                    ├── init_hbase.hbase             # HBase 初始化脚本
                    └── README.md                    # 项目说明
```
