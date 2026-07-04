package org.tech.hbase.demo.service.impl;

import org.tech.hbase.demo.entity.User;
import org.tech.hbase.demo.service.HBaseService;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.HTableDescriptor;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.filter.PrefixFilter;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

/**
 * HBase服务实现类
 * 实现HBase的各种基本操作：
 * 1. 表管理：创建表、删除表、检查表存在、列出所有表
 * 2. 数据操作：插入、查询、更新、删除
 * 3. 批量操作：批量插入、批量删除
 * 4. 扫描操作：全表扫描、范围扫描、前缀扫描
 */
@Service
public class HBaseServiceImpl implements HBaseService {

    private static final String USER_TABLE = "user";
    private static final String INFO_COLUMN_FAMILY = "info";

    @Autowired
    private Connection connection;

    @Autowired
    private Configuration configuration;

    /**
     * 创建表
     */
    @Override
    public void createTable(String tableName, String[] columnFamilies) {
        try (Admin admin = connection.getAdmin()) {
            TableName tn = TableName.valueOf(tableName);
            if (admin.tableExists(tn)) {
                return;
            }
            HTableDescriptor tableDescriptor = new HTableDescriptor(tn);
            for (String cf : columnFamilies) {
                tableDescriptor.addFamily(new org.apache.hadoop.hbase.HColumnDescriptor(cf));
            }
            admin.createTable(tableDescriptor);
        } catch (IOException e) {
            throw new RuntimeException("创建表失败: " + tableName, e);
        }
    }

    /**
     * 删除表
     */
    @Override
    public void deleteTable(String tableName) {
        try (Admin admin = connection.getAdmin()) {
            TableName tn = TableName.valueOf(tableName);
            if (!admin.tableExists(tn)) {
                return;
            }
            admin.disableTable(tn);
            admin.deleteTable(tn);
        } catch (IOException e) {
            throw new RuntimeException("删除表失败: " + tableName, e);
        }
    }

    /**
     * 检查表是否存在
     */
    @Override
    public boolean tableExists(String tableName) {
        try (Admin admin = connection.getAdmin()) {
            return admin.tableExists(TableName.valueOf(tableName));
        } catch (IOException e) {
            throw new RuntimeException("检查表是否存在失败: " + tableName, e);
        }
    }

    /**
     * 获取所有表名
     */
    @Override
    public List<String> listTables() {
        List<String> tableNames = new ArrayList<>();
        try (Admin admin = connection.getAdmin()) {
            HTableDescriptor[] tables = admin.listTables();
            for (HTableDescriptor table : tables) {
                tableNames.add(table.getNameAsString());
            }
        } catch (IOException e) {
            throw new RuntimeException("获取表列表失败", e);
        }
        return tableNames;
    }

    /**
     * 插入单条数据
     */
    @Override
    public void put(String tableName, String rowKey, String columnFamily, String column, String value) {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Put put = new Put(Bytes.toBytes(rowKey));
            put.addColumn(Bytes.toBytes(columnFamily), Bytes.toBytes(column), Bytes.toBytes(value));
            table.put(put);
        } catch (IOException e) {
            throw new RuntimeException("插入数据失败", e);
        }
    }

    /**
     * 获取单行数据
     */
    @Override
    public Map<String, String> get(String tableName, String rowKey) {
        Map<String, String> result = new LinkedHashMap<>();
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Get get = new Get(Bytes.toBytes(rowKey));
            org.apache.hadoop.hbase.client.Result hbaseResult = table.get(get);
            if (hbaseResult.isEmpty()) {
                return result;
            }
            for (org.apache.hadoop.hbase.Cell cell : hbaseResult.listCells()) {
                String family = Bytes.toString(cell.getFamilyArray(), cell.getFamilyOffset(), cell.getFamilyLength());
                String qualifier = Bytes.toString(cell.getQualifierArray(), cell.getQualifierOffset(), cell.getQualifierLength());
                String value = Bytes.toString(cell.getValueArray(), cell.getValueOffset(), cell.getValueLength());
                result.put(family + ":" + qualifier, value);
            }
        } catch (IOException e) {
            throw new RuntimeException("获取数据失败", e);
        }
        return result;
    }

    /**
     * 获取指定列的数据
     */
    @Override
    public String getColumn(String tableName, String rowKey, String columnFamily, String column) {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Get get = new Get(Bytes.toBytes(rowKey));
            get.addColumn(Bytes.toBytes(columnFamily), Bytes.toBytes(column));
            org.apache.hadoop.hbase.client.Result hbaseResult = table.get(get);
            byte[] value = hbaseResult.getValue(Bytes.toBytes(columnFamily), Bytes.toBytes(column));
            return value != null ? Bytes.toString(value) : null;
        } catch (IOException e) {
            throw new RuntimeException("获取列数据失败", e);
        }
    }

    /**
     * 获取指定列族的数据
     */
    @Override
    public Map<String, String> getColumnFamily(String tableName, String rowKey, String columnFamily) {
        Map<String, String> result = new LinkedHashMap<>();
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Get get = new Get(Bytes.toBytes(rowKey));
            get.addFamily(Bytes.toBytes(columnFamily));
            org.apache.hadoop.hbase.client.Result hbaseResult = table.get(get);
            for (org.apache.hadoop.hbase.Cell cell : hbaseResult.listCells()) {
                String qualifier = Bytes.toString(cell.getQualifierArray(), cell.getQualifierOffset(), cell.getQualifierLength());
                String value = Bytes.toString(cell.getValueArray(), cell.getValueOffset(), cell.getValueLength());
                result.put(qualifier, value);
            }
        } catch (IOException e) {
            throw new RuntimeException("获取列族数据失败", e);
        }
        return result;
    }

    /**
     * 扫描全表
     */
    @Override
    public List<Map<String, String>> scan(String tableName) {
        List<Map<String, String>> result = new ArrayList<>();
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Scan scan = new Scan();
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (org.apache.hadoop.hbase.client.Result hbaseResult : scanner) {
                    Map<String, String> row = new LinkedHashMap<>();
                    row.put("rowKey", Bytes.toString(hbaseResult.getRow()));
                    for (org.apache.hadoop.hbase.Cell cell : hbaseResult.listCells()) {
                        String family = Bytes.toString(cell.getFamilyArray(), cell.getFamilyOffset(), cell.getFamilyLength());
                        String qualifier = Bytes.toString(cell.getQualifierArray(), cell.getQualifierOffset(), cell.getQualifierLength());
                        String value = Bytes.toString(cell.getValueArray(), cell.getValueOffset(), cell.getValueLength());
                        row.put(family + ":" + qualifier, value);
                    }
                    result.add(row);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("扫描表失败", e);
        }
        return result;
    }

    /**
     * 范围扫描
     */
    @Override
    public List<Map<String, String>> scanRange(String tableName, String startRow, String endRow) {
        List<Map<String, String>> result = new ArrayList<>();
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Scan scan = new Scan();
            scan.setStartRow(Bytes.toBytes(startRow));
            scan.setStopRow(Bytes.toBytes(endRow));
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (org.apache.hadoop.hbase.client.Result hbaseResult : scanner) {
                    Map<String, String> row = new LinkedHashMap<>();
                    row.put("rowKey", Bytes.toString(hbaseResult.getRow()));
                    for (org.apache.hadoop.hbase.Cell cell : hbaseResult.listCells()) {
                        String family = Bytes.toString(cell.getFamilyArray(), cell.getFamilyOffset(), cell.getFamilyLength());
                        String qualifier = Bytes.toString(cell.getQualifierArray(), cell.getQualifierOffset(), cell.getQualifierLength());
                        String value = Bytes.toString(cell.getValueArray(), cell.getValueOffset(), cell.getValueLength());
                        row.put(family + ":" + qualifier, value);
                    }
                    result.add(row);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("范围扫描失败", e);
        }
        return result;
    }

    /**
     * 前缀扫描
     */
    @Override
    public List<Map<String, String>> scanByPrefix(String tableName, String prefix) {
        List<Map<String, String>> result = new ArrayList<>();
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Scan scan = new Scan();
            scan.setFilter(new PrefixFilter(Bytes.toBytes(prefix)));
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (org.apache.hadoop.hbase.client.Result hbaseResult : scanner) {
                    Map<String, String> row = new LinkedHashMap<>();
                    row.put("rowKey", Bytes.toString(hbaseResult.getRow()));
                    for (org.apache.hadoop.hbase.Cell cell : hbaseResult.listCells()) {
                        String family = Bytes.toString(cell.getFamilyArray(), cell.getFamilyOffset(), cell.getFamilyLength());
                        String qualifier = Bytes.toString(cell.getQualifierArray(), cell.getQualifierOffset(), cell.getQualifierLength());
                        String value = Bytes.toString(cell.getValueArray(), cell.getValueOffset(), cell.getValueLength());
                        row.put(family + ":" + qualifier, value);
                    }
                    result.add(row);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("前缀扫描失败", e);
        }
        return result;
    }

    /**
     * 删除指定行
     */
    @Override
    public void deleteRow(String tableName, String rowKey) {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Delete delete = new Delete(Bytes.toBytes(rowKey));
            table.delete(delete);
        } catch (IOException e) {
            throw new RuntimeException("删除行失败", e);
        }
    }

    /**
     * 删除指定列
     */
    @Override
    public void deleteColumn(String tableName, String rowKey, String columnFamily, String column) {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Delete delete = new Delete(Bytes.toBytes(rowKey));
            delete.addColumn(Bytes.toBytes(columnFamily), Bytes.toBytes(column));
            table.delete(delete);
        } catch (IOException e) {
            throw new RuntimeException("删除列失败", e);
        }
    }

    /**
     * 批量插入数据
     */
    @Override
    public void batchPut(String tableName, List<Map<String, String>> dataList) {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            List<Put> puts = new ArrayList<>();
            for (Map<String, String> data : dataList) {
                String rowKey = data.get("rowKey");
                if (rowKey == null) {
                    continue;
                }
                Put put = new Put(Bytes.toBytes(rowKey));
                for (Map.Entry<String, String> entry : data.entrySet()) {
                    String key = entry.getKey();
                    if ("rowKey".equals(key)) {
                        continue;
                    }
                    String[] parts = key.split(":");
                    if (parts.length == 2) {
                        put.addColumn(Bytes.toBytes(parts[0]), Bytes.toBytes(parts[1]), Bytes.toBytes(entry.getValue()));
                    }
                }
                puts.add(put);
            }
            table.put(puts);
        } catch (IOException e) {
            throw new RuntimeException("批量插入失败", e);
        }
    }

    /**
     * 批量删除数据
     */
    @Override
    public void batchDelete(String tableName, List<String> rowKeys) {
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            List<Delete> deletes = new ArrayList<>();
            for (String rowKey : rowKeys) {
                Delete delete = new Delete(Bytes.toBytes(rowKey));
                deletes.add(delete);
            }
            table.delete(deletes);
        } catch (IOException e) {
            throw new RuntimeException("批量删除失败", e);
        }
    }

    /**
     * 获取表的描述信息
     */
    @Override
    public String getTableDescriptor(String tableName) {
        try (Admin admin = connection.getAdmin()) {
            TableName tn = TableName.valueOf(tableName);
            if (!admin.tableExists(tn)) {
                return "表不存在: " + tableName;
            }
            HTableDescriptor tableDescriptor = admin.getTableDescriptor(tn);
            return tableDescriptor.toString();
        } catch (IOException e) {
            throw new RuntimeException("获取表描述失败", e);
        }
    }

    /**
     * 插入用户数据
     */
    @Override
    public void insertUser(User user) {
        if (!tableExists(USER_TABLE)) {
            createTable(USER_TABLE, new String[]{INFO_COLUMN_FAMILY});
        }
        try (Table table = connection.getTable(TableName.valueOf(USER_TABLE))) {
            long now = System.currentTimeMillis();
            Put put = new Put(Bytes.toBytes(user.getUserId()));
            put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("name"), Bytes.toBytes(user.getName()));
            if (user.getAge() != null) {
                put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("age"), Bytes.toBytes(user.getAge().toString()));
            }
            put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("email"), Bytes.toBytes(user.getEmail()));
            put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("phone"), Bytes.toBytes(user.getPhone()));
            put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("address"), Bytes.toBytes(user.getAddress()));
            put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("createTime"), Bytes.toBytes(String.valueOf(user.getCreateTime() != null ? user.getCreateTime() : now)));
            put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("updateTime"), Bytes.toBytes(String.valueOf(now)));
            table.put(put);
        } catch (IOException e) {
            throw new RuntimeException("插入用户失败", e);
        }
    }

    /**
     * 获取用户数据
     */
    @Override
    public User getUser(String userId) {
        try (Table table = connection.getTable(TableName.valueOf(USER_TABLE))) {
            Get get = new Get(Bytes.toBytes(userId));
            org.apache.hadoop.hbase.client.Result hbaseResult = table.get(get);
            if (hbaseResult.isEmpty()) {
                return null;
            }
            return mapToUser(userId, hbaseResult);
        } catch (IOException e) {
            throw new RuntimeException("获取用户失败", e);
        }
    }

    /**
     * 更新用户数据
     */
    @Override
    public void updateUser(User user) {
        try (Table table = connection.getTable(TableName.valueOf(USER_TABLE))) {
            Put put = new Put(Bytes.toBytes(user.getUserId()));
            if (user.getName() != null) {
                put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("name"), Bytes.toBytes(user.getName()));
            }
            if (user.getAge() != null) {
                put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("age"), Bytes.toBytes(user.getAge().toString()));
            }
            if (user.getEmail() != null) {
                put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("email"), Bytes.toBytes(user.getEmail()));
            }
            if (user.getPhone() != null) {
                put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("phone"), Bytes.toBytes(user.getPhone()));
            }
            if (user.getAddress() != null) {
                put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("address"), Bytes.toBytes(user.getAddress()));
            }
            put.addColumn(Bytes.toBytes(INFO_COLUMN_FAMILY), Bytes.toBytes("updateTime"), Bytes.toBytes(String.valueOf(System.currentTimeMillis())));
            table.put(put);
        } catch (IOException e) {
            throw new RuntimeException("更新用户失败", e);
        }
    }

    /**
     * 删除用户
     */
    @Override
    public void deleteUser(String userId) {
        deleteRow(USER_TABLE, userId);
    }

    /**
     * 扫描所有用户
     */
    @Override
    public List<User> scanUsers() {
        List<User> users = new ArrayList<>();
        try (Table table = connection.getTable(TableName.valueOf(USER_TABLE))) {
            Scan scan = new Scan();
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (org.apache.hadoop.hbase.client.Result hbaseResult : scanner) {
                    String userId = Bytes.toString(hbaseResult.getRow());
                    users.add(mapToUser(userId, hbaseResult));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("扫描用户失败", e);
        }
        return users;
    }

    /**
     * 根据前缀扫描用户
     */
    @Override
    public List<User> scanUsersByPrefix(String prefix) {
        List<User> users = new ArrayList<>();
        try (Table table = connection.getTable(TableName.valueOf(USER_TABLE))) {
            Scan scan = new Scan();
            scan.setFilter(new PrefixFilter(Bytes.toBytes(prefix)));
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (org.apache.hadoop.hbase.client.Result hbaseResult : scanner) {
                    String userId = Bytes.toString(hbaseResult.getRow());
                    users.add(mapToUser(userId, hbaseResult));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("前缀扫描用户失败", e);
        }
        return users;
    }

    /**
     * 获取表行数
     */
    @Override
    public long countRows(String tableName) {
        long count = 0;
        try (Table table = connection.getTable(TableName.valueOf(tableName))) {
            Scan scan = new Scan();
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (org.apache.hadoop.hbase.client.Result ignored : scanner) {
                    count++;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("统计行数失败", e);
        }
        return count;
    }

    /**
     * 将HBase查询结果映射为User对象
     */
    private User mapToUser(String userId, org.apache.hadoop.hbase.client.Result hbaseResult) {
        String name = getCellValue(hbaseResult, INFO_COLUMN_FAMILY, "name");
        String ageStr = getCellValue(hbaseResult, INFO_COLUMN_FAMILY, "age");
        String email = getCellValue(hbaseResult, INFO_COLUMN_FAMILY, "email");
        String phone = getCellValue(hbaseResult, INFO_COLUMN_FAMILY, "phone");
        String address = getCellValue(hbaseResult, INFO_COLUMN_FAMILY, "address");
        String createTimeStr = getCellValue(hbaseResult, INFO_COLUMN_FAMILY, "createTime");
        String updateTimeStr = getCellValue(hbaseResult, INFO_COLUMN_FAMILY, "updateTime");

        return User.builder()
                .userId(userId)
                .name(name)
                .age(ageStr != null ? Integer.parseInt(ageStr) : null)
                .email(email)
                .phone(phone)
                .address(address)
                .createTime(createTimeStr != null ? Long.parseLong(createTimeStr) : null)
                .updateTime(updateTimeStr != null ? Long.parseLong(updateTimeStr) : null)
                .build();
    }

    /**
     * 获取单元格值
     */
    private String getCellValue(org.apache.hadoop.hbase.client.Result result, String family, String qualifier) {
        byte[] value = result.getValue(Bytes.toBytes(family), Bytes.toBytes(qualifier));
        return value != null ? Bytes.toString(value) : null;
    }
}