package com.secrab.na;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Properties;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.secrab.na.util.ConfigUtil;

@Configuration
@MapperScan(value = "com.secrab.na")
public class CdsRootDBConfig {
	
    @Bean(name = "cdsRootDatasource")
    public DataSource dataSource() throws UnknownHostException {
    	HashMap<String, String> config = ConfigUtil.getConfigData("mysql");
        String url = null;
        
        //url = "jdbc:mariadb://localhost/mysql?localSocket=/var/lib/mysql/mysql.sock&user=root&password=system";
        
        //서버 ip형식 체크
        InetAddress[] Adress = InetAddress.getAllByName(config.get("host"));
        for (InetAddress inetAddress : Adress) {
        	if(inetAddress instanceof Inet6Address) {
        		url = "jdbc:mariadb://address=(protocol=tcp)(host="+inetAddress.getHostAddress()+")(port="+config.get("port")+")";
        		break;
        	}
        	else if(url == null)
        		url = "jdbc:mariadb://"+inetAddress.getHostAddress()+":"+config.get("port")+"?characterEncoding=UTF-8&serverTimezone=UTC";
        }
        
        
        Properties dsProperties = new Properties();
        dsProperties.setProperty("sslMode", "trust");
        dsProperties.setProperty("useSsl", "true");
        dsProperties.setProperty("trustServerCertificate", "true");
        dsProperties.setProperty("disableSslHostnameVerification", "true");
  
		com.zaxxer.hikari.HikariDataSource dataSource = new com.zaxxer.hikari.HikariDataSource();
		dataSource.setDriverClassName("org.mariadb.jdbc.Driver");
		dataSource.setUsername(config.get("user"));
        dataSource.setPassword(config.get("password"));
        dataSource.setDataSourceProperties(dsProperties);
        dataSource.setJdbcUrl(url);
		return dataSource;
    }
    
    @Qualifier("cdsRootSqlSession")
    public SqlSessionTemplate cdsRootSqlSession(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
}
