package org.tech.hbase.demo.config;

import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.ConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PreDestroy;
import java.io.IOException;

/**
 * HBase配置类
 * 负责创建和管理HBase连接，配置HBase客户端参数
 */
@Configuration
public class HBaseConfig {

    @Value("${hbase.zookeeper.quorum}")
    private String zookeeperQuorum;

    @Value("${hbase.zookeeper.port}")
    private String zookeeperPort;

    @Value("${hbase.zookeeper.znode.parent}")
    private String zookeeperZnodeParent;

    private Connection connection;

    /**
     * 创建HBase配置对象
     * 设置ZooKeeper连接参数
     */
    @Bean
    public org.apache.hadoop.conf.Configuration hbaseConfiguration() {
        org.apache.hadoop.conf.Configuration config = HBaseConfiguration.create();
        config.set("hbase.zookeeper.quorum", zookeeperQuorum);
        config.set("hbase.zookeeper.property.clientPort", zookeeperPort);
        config.set("zookeeper.znode.parent", zookeeperZnodeParent);
        return config;
    }

    /**
     * 创建HBase连接对象
     * 这是HBase客户端的核心连接，所有操作都通过此连接进行
     */
    @Bean
    public Connection connection() throws IOException {
        if (connection == null || connection.isClosed()) {
            connection = ConnectionFactory.createConnection(hbaseConfiguration());
        }
        return connection;
    }

    /**
     * 应用关闭时释放HBase连接资源
     */
    @PreDestroy
    public void destroy() {
        if (connection != null && !connection.isClosed()) {
            try {
                connection.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}