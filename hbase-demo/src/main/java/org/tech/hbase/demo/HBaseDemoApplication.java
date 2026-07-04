package org.tech.hbase.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * HBase Demo 启动类
 * 这是整个HBase演示项目的入口点，基于Spring Boot 3+构建
 * 演示HBase的基本操作：创建表、插入数据、查询数据、更新数据、删除数据等
 */
@SpringBootApplication
public class HBaseDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(HBaseDemoApplication.class, args);
    }
}