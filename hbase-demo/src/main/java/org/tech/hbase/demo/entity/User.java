package org.tech.hbase.demo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User实体类
 * 用于演示HBase中的数据存储结构
 * HBase表名: user
 * 列族: info
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * 用户ID，作为HBase的RowKey
     */
    private String userId;

    /**
     * 用户名
     * 列: info:name
     */
    private String name;

    /**
     * 用户年龄
     * 列: info:age
     */
    private Integer age;

    /**
     * 用户邮箱
     * 列: info:email
     */
    private String email;

    /**
     * 用户手机号
     * 列: info:phone
     */
    private String phone;

    /**
     * 用户地址
     * 列: info:address
     */
    private String address;

    /**
     * 创建时间
     * 列: info:createTime
     */
    private Long createTime;

    /**
     * 更新时间
     * 列: info:updateTime
     */
    private Long updateTime;
}