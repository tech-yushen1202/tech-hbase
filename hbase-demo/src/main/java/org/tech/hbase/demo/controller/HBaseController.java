package org.tech.hbase.demo.controller;

import org.tech.hbase.demo.entity.User;
import org.tech.hbase.demo.service.HBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HBase REST API控制器
 * 提供HBase基本操作的REST接口演示：
 * 1. 表管理接口
 * 2. 数据操作接口
 * 3. 用户CRUD接口
 * 4. 批量操作接口
 */
@RestController
@RequestMapping("/api/hbase")
public class HBaseController {

    @Autowired
    private HBaseService hBaseService;

    // ==================== 表管理接口 ====================

    /**
     * 创建表
     * POST /api/hbase/table/{tableName}
     * @param tableName 表名
     * @param columnFamilies 列族数组，用逗号分隔
     */
    @PostMapping("/table/{tableName}")
    public ResponseEntity<Map<String, Object>> createTable(
            @PathVariable String tableName,
            @RequestParam(defaultValue = "info") String columnFamilies) {
        Map<String, Object> result = new HashMap<>();
        try {
            String[] cfs = columnFamilies.split(",");
            hBaseService.createTable(tableName, cfs);
            result.put("success", true);
            result.put("message", "表创建成功: " + tableName);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "表创建失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 删除表
     * DELETE /api/hbase/table/{tableName}
     */
    @DeleteMapping("/table/{tableName}")
    public ResponseEntity<Map<String, Object>> deleteTable(@PathVariable String tableName) {
        Map<String, Object> result = new HashMap<>();
        try {
            hBaseService.deleteTable(tableName);
            result.put("success", true);
            result.put("message", "表删除成功: " + tableName);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "表删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 检查表是否存在
     * GET /api/hbase/table/{tableName}/exists
     */
    @GetMapping("/table/{tableName}/exists")
    public ResponseEntity<Map<String, Object>> tableExists(@PathVariable String tableName) {
        Map<String, Object> result = new HashMap<>();
        boolean exists = hBaseService.tableExists(tableName);
        result.put("success", true);
        result.put("exists", exists);
        result.put("tableName", tableName);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取所有表名
     * GET /api/hbase/tables
     */
    @GetMapping("/tables")
    public ResponseEntity<Map<String, Object>> listTables() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<String> tables = hBaseService.listTables();
            result.put("success", true);
            result.put("tables", tables);
            result.put("count", tables.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取表列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 获取表描述信息
     * GET /api/hbase/table/{tableName}/describe
     */
    @GetMapping("/table/{tableName}/describe")
    public ResponseEntity<Map<String, Object>> describeTable(@PathVariable String tableName) {
        Map<String, Object> result = new HashMap<>();
        try {
            String description = hBaseService.getTableDescriptor(tableName);
            result.put("success", true);
            result.put("tableName", tableName);
            result.put("description", description);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取表描述失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 获取表行数
     * GET /api/hbase/table/{tableName}/count
     */
    @GetMapping("/table/{tableName}/count")
    public ResponseEntity<Map<String, Object>> countRows(@PathVariable String tableName) {
        Map<String, Object> result = new HashMap<>();
        try {
            long count = hBaseService.countRows(tableName);
            result.put("success", true);
            result.put("tableName", tableName);
            result.put("count", count);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "统计行数失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    // ==================== 通用数据操作接口 ====================

    /**
     * 插入单条数据
     * POST /api/hbase/table/{tableName}/put
     */
    @PostMapping("/table/{tableName}/put")
    public ResponseEntity<Map<String, Object>> put(
            @PathVariable String tableName,
            @RequestParam String rowKey,
            @RequestParam(defaultValue = "info") String columnFamily,
            @RequestParam String column,
            @RequestParam String value) {
        Map<String, Object> result = new HashMap<>();
        try {
            hBaseService.put(tableName, rowKey, columnFamily, column, value);
            result.put("success", true);
            result.put("message", "数据插入成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "数据插入失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 获取单行数据
     * GET /api/hbase/table/{tableName}/get/{rowKey}
     */
    @GetMapping("/table/{tableName}/get/{rowKey}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String tableName, @PathVariable String rowKey) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, String> data = hBaseService.get(tableName, rowKey);
            result.put("success", true);
            result.put("rowKey", rowKey);
            result.put("data", data);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取数据失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 获取指定列数据
     * GET /api/hbase/table/{tableName}/get/{rowKey}/column
     */
    @GetMapping("/table/{tableName}/get/{rowKey}/column")
    public ResponseEntity<Map<String, Object>> getColumn(
            @PathVariable String tableName,
            @PathVariable String rowKey,
            @RequestParam(defaultValue = "info") String columnFamily,
            @RequestParam String column) {
        Map<String, Object> result = new HashMap<>();
        try {
            String value = hBaseService.getColumn(tableName, rowKey, columnFamily, column);
            result.put("success", true);
            result.put("rowKey", rowKey);
            result.put("column", columnFamily + ":" + column);
            result.put("value", value);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取列数据失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 删除指定行
     * DELETE /api/hbase/table/{tableName}/row/{rowKey}
     */
    @DeleteMapping("/table/{tableName}/row/{rowKey}")
    public ResponseEntity<Map<String, Object>> deleteRow(@PathVariable String tableName, @PathVariable String rowKey) {
        Map<String, Object> result = new HashMap<>();
        try {
            hBaseService.deleteRow(tableName, rowKey);
            result.put("success", true);
            result.put("message", "行删除成功: " + rowKey);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "行删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 删除指定列
     * DELETE /api/hbase/table/{tableName}/row/{rowKey}/column
     */
    @DeleteMapping("/table/{tableName}/row/{rowKey}/column")
    public ResponseEntity<Map<String, Object>> deleteColumn(
            @PathVariable String tableName,
            @PathVariable String rowKey,
            @RequestParam(defaultValue = "info") String columnFamily,
            @RequestParam String column) {
        Map<String, Object> result = new HashMap<>();
        try {
            hBaseService.deleteColumn(tableName, rowKey, columnFamily, column);
            result.put("success", true);
            result.put("message", "列删除成功: " + columnFamily + ":" + column);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "列删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    // ==================== 扫描操作接口 ====================

    /**
     * 全表扫描
     * GET /api/hbase/table/{tableName}/scan
     */
    @GetMapping("/table/{tableName}/scan")
    public ResponseEntity<Map<String, Object>> scan(@PathVariable String tableName) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, String>> data = hBaseService.scan(tableName);
            result.put("success", true);
            result.put("tableName", tableName);
            result.put("data", data);
            result.put("count", data.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "扫描失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 范围扫描
     * GET /api/hbase/table/{tableName}/scan/range
     */
    @GetMapping("/table/{tableName}/scan/range")
    public ResponseEntity<Map<String, Object>> scanRange(
            @PathVariable String tableName,
            @RequestParam String startRow,
            @RequestParam String endRow) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, String>> data = hBaseService.scanRange(tableName, startRow, endRow);
            result.put("success", true);
            result.put("tableName", tableName);
            result.put("startRow", startRow);
            result.put("endRow", endRow);
            result.put("data", data);
            result.put("count", data.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "范围扫描失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 前缀扫描
     * GET /api/hbase/table/{tableName}/scan/prefix/{prefix}
     */
    @GetMapping("/table/{tableName}/scan/prefix/{prefix}")
    public ResponseEntity<Map<String, Object>> scanByPrefix(@PathVariable String tableName, @PathVariable String prefix) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, String>> data = hBaseService.scanByPrefix(tableName, prefix);
            result.put("success", true);
            result.put("tableName", tableName);
            result.put("prefix", prefix);
            result.put("data", data);
            result.put("count", data.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "前缀扫描失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    // ==================== 用户CRUD接口 ====================

    /**
     * 创建用户
     * POST /api/hbase/user
     */
    @PostMapping("/user")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            hBaseService.insertUser(user);
            result.put("success", true);
            result.put("message", "用户创建成功");
            result.put("userId", user.getUserId());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "用户创建失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 获取用户
     * GET /api/hbase/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable String userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = hBaseService.getUser(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在: " + userId);
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", user);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取用户失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 更新用户
     * PUT /api/hbase/user/{userId}
     */
    @PutMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable String userId, @RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            user.setUserId(userId);
            hBaseService.updateUser(user);
            result.put("success", true);
            result.put("message", "用户更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "用户更新失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 删除用户
     * DELETE /api/hbase/user/{userId}
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable String userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            hBaseService.deleteUser(userId);
            result.put("success", true);
            result.put("message", "用户删除成功: " + userId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "用户删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 获取所有用户
     * GET /api/hbase/users
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> users = hBaseService.scanUsers();
            result.put("success", true);
            result.put("data", users);
            result.put("count", users.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取用户列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 根据前缀搜索用户
     * GET /api/hbase/users/prefix/{prefix}
     */
    @GetMapping("/users/prefix/{prefix}")
    public ResponseEntity<Map<String, Object>> searchUsersByPrefix(@PathVariable String prefix) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> users = hBaseService.scanUsersByPrefix(prefix);
            result.put("success", true);
            result.put("prefix", prefix);
            result.put("data", users);
            result.put("count", users.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索用户失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    // ==================== 批量操作接口 ====================

    /**
     * 批量插入用户
     * POST /api/hbase/users/batch
     */
    @PostMapping("/users/batch")
    public ResponseEntity<Map<String, Object>> batchInsertUsers(@RequestBody List<User> users) {
        Map<String, Object> result = new HashMap<>();
        try {
            for (User user : users) {
                hBaseService.insertUser(user);
            }
            result.put("success", true);
            result.put("message", "批量插入成功");
            result.put("count", users.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量插入失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 批量删除用户
     * DELETE /api/hbase/users/batch
     */
    @DeleteMapping("/users/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteUsers(@RequestBody List<String> userIds) {
        Map<String, Object> result = new HashMap<>();
        try {
            hBaseService.batchDelete("user", userIds);
            result.put("success", true);
            result.put("message", "批量删除成功");
            result.put("count", userIds.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量删除失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    // ==================== 健康检查接口 ====================

    /**
     * 健康检查
     * GET /api/hbase/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<String> tables = hBaseService.listTables();
            result.put("success", true);
            result.put("status", "UP");
            result.put("tables", tables);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("status", "DOWN");
            result.put("message", "HBase连接失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }
}