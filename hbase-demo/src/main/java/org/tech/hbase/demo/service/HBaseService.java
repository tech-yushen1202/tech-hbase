package org.tech.hbase.demo.service;

import org.tech.hbase.demo.entity.User;

import java.util.List;
import java.util.Map;

/**
 * HBase服务接口
 * 定义HBase的基本操作方法
 */
public interface HBaseService {

    /**
     * 创建表
     * @param tableName 表名
     * @param columnFamilies 列族数组
     */
    void createTable(String tableName, String[] columnFamilies);

    /**
     * 删除表
     * @param tableName 表名
     */
    void deleteTable(String tableName);

    /**
     * 检查表是否存在
     * @param tableName 表名
     * @return 是否存在
     */
    boolean tableExists(String tableName);

    /**
     * 获取所有表名
     * @return 表名列表
     */
    List<String> listTables();

    /**
     * 插入单条数据
     * @param tableName 表名
     * @param rowKey 行键
     * @param columnFamily 列族
     * @param column 列
     * @param value 值
     */
    void put(String tableName, String rowKey, String columnFamily, String column, String value);

    /**
     * 获取单行数据
     * @param tableName 表名
     * @param rowKey 行键
     * @return 该行所有列的数据
     */
    Map<String, String> get(String tableName, String rowKey);

    /**
     * 获取指定列的数据
     * @param tableName 表名
     * @param rowKey 行键
     * @param columnFamily 列族
     * @param column 列
     * @return 列值
     */
    String getColumn(String tableName, String rowKey, String columnFamily, String column);

    /**
     * 获取指定列族的数据
     * @param tableName 表名
     * @param rowKey 行键
     * @param columnFamily 列族
     * @return 该列族所有列的数据
     */
    Map<String, String> getColumnFamily(String tableName, String rowKey, String columnFamily);

    /**
     * 扫描全表
     * @param tableName 表名
     * @return 所有行的数据
     */
    List<Map<String, String>> scan(String tableName);

    /**
     * 范围扫描
     * @param tableName 表名
     * @param startRow 起始行键
     * @param endRow 结束行键
     * @return 指定范围内的行数据
     */
    List<Map<String, String>> scanRange(String tableName, String startRow, String endRow);

    /**
     * 前缀扫描
     * @param tableName 表名
     * @param prefix 行键前缀
     * @return 匹配前缀的行数据
     */
    List<Map<String, String>> scanByPrefix(String tableName, String prefix);

    /**
     * 删除指定行
     * @param tableName 表名
     * @param rowKey 行键
     */
    void deleteRow(String tableName, String rowKey);

    /**
     * 删除指定列
     * @param tableName 表名
     * @param rowKey 行键
     * @param columnFamily 列族
     * @param column 列
     */
    void deleteColumn(String tableName, String rowKey, String columnFamily, String column);

    /**
     * 批量插入数据
     * @param tableName 表名
     * @param dataList 数据列表，每个Map包含rowKey和列数据
     */
    void batchPut(String tableName, List<Map<String, String>> dataList);

    /**
     * 批量删除数据
     * @param tableName 表名
     * @param rowKeys 行键列表
     */
    void batchDelete(String tableName, List<String> rowKeys);

    /**
     * 获取表的描述信息
     * @param tableName 表名
     * @return 表描述信息
     */
    String getTableDescriptor(String tableName);

    /**
     * 插入用户数据
     * @param user 用户对象
     */
    void insertUser(User user);

    /**
     * 获取用户数据
     * @param userId 用户ID
     * @return 用户对象
     */
    User getUser(String userId);

    /**
     * 更新用户数据
     * @param user 用户对象
     */
    void updateUser(User user);

    /**
     * 删除用户
     * @param userId 用户ID
     */
    void deleteUser(String userId);

    /**
     * 扫描所有用户
     * @return 用户列表
     */
    List<User> scanUsers();

    /**
     * 根据前缀扫描用户
     * @param prefix 用户ID前缀
     * @return 用户列表
     */
    List<User> scanUsersByPrefix(String prefix);

    /**
     * 获取用户数量
     * @param tableName 表名
     * @return 行数
     */
    long countRows(String tableName);
}