package com.secrab.na;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Properties;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.secrab.na.util.ConfigUtil;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.annotation.Resource;

@Configuration
public class CdsRootDBConfig {
	
	@Autowired
    @Resource(name = "datasource")
    private DataSource datasource;
	
    @Bean(name = "cdsRootDatasource")
    public DataSource dataSource() throws UnknownHostException {
        HashMap<String, String> config = ConfigUtil.getConfigData("maria_root");
        String url = null;
        
        String sql = "SELECT"
        		+ "			SUBSTRING_INDEX(ip, ',', 1) as cds_ip"
        		+ "		FROM kcds_ip"
        		+ "		WHERE direct = 1";
        ResultSet rs = null;
        String cdsIp = "";

        Connection connection = null;
		try {
			connection = datasource.getConnection();
        	Statement statement = connection.createStatement();
        	rs = statement.executeQuery(sql);
        	
        	while (rs.next()) {
        		cdsIp = rs.getString("cds_ip");
			}
        	statement.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			if ( connection != null ) {
				try {
					connection.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
        
        //url = "jdbc:mariadb://localhost/mysql?localSocket=/var/lib/mysql/mysql.sock&user=root&password=system";
        String[] hostList = cdsIp.split(",");
        //서버 ip형식 체크
        InetAddress[] Adress = InetAddress.getAllByName(hostList[0]);
        for (InetAddress inetAddress : Adress) {
        	if(inetAddress instanceof Inet6Address) {
        		url = "jdbc:mariadb://address=(protocol=tcp)(host="+inetAddress.getHostAddress()+")(port="+config.get("port")+")";
        		break;
        	}
        	else if(url == null)
        		url = "jdbc:mariadb://"+inetAddress.getHostAddress()+":"+config.get("port")+"?characterEncoding=UTF-8&serverTimezone=UTC";
        }
        
        
        Properties dsProperties = new Properties();
        dsProperties.setProperty("sslMode", "verify-ca");
        dsProperties.setProperty("tlsSocketType", "Custom");

        HikariDataSource dataSource = new HikariDataSource();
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
