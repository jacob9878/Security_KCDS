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
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.secrab.na.util.ConfigUtil;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.annotation.Resource;


@Configuration
@MapperScan(value="com.secrab.na.mapper.cds", sqlSessionFactoryRef="cdsSqlSessionFactory")
@EnableTransactionManagement
public class CdsDBConfig {
	
	@Autowired
    @Resource(name = "datasource")
    private DataSource datasource;
	
	@Bean(name="cdsDatasource")
    public DataSource cdsDatasource() throws UnknownHostException {
		
    	String database = "cds";
    	
    	HashMap<String, String> config = ConfigUtil.getConfigData("maria");
    	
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

        String[] hostList = cdsIp.split(",");
        //서버 ip형식 체크
        InetAddress[] Adress = InetAddress.getAllByName(hostList[0]);
        for (InetAddress inetAddress : Adress) {
        	if(inetAddress instanceof Inet6Address) {
        		url = "jdbc:mariadb://address=(protocol=tcp)(host="+inetAddress.getHostAddress()+")(port="+config.get("port")+")/"+database;
        		break;
        	}
        	else if(url == null)
        		url = "jdbc:mariadb://"+inetAddress.getHostAddress()+":"+config.get("port")+"/"+database+"?characterEncoding=UTF-8&serverTimezone=UTC";
        }
        
        //ssl set
        Properties dsProperties = new Properties();
        dsProperties.setProperty("sslMode", "verify-ca");
        dsProperties.setProperty("tlsSocketType", "Custom");
        
		com.zaxxer.hikari.HikariDataSource dataSource = new com.zaxxer.hikari.HikariDataSource();
		dataSource.setDriverClassName("org.mariadb.jdbc.Driver");
		dataSource.setUsername(config.get("user"));
        dataSource.setPassword(config.get("password"));
        dataSource.setDataSourceProperties(dsProperties);
        dataSource.setJdbcUrl(url);
        dataSource.setConnectionTimeout(1000);
        
		return dataSource;
    }
	
    public DataSource cdsDatasource(String cdsIp) throws UnknownHostException {
		
    	String database = "cds";
    	
    	HashMap<String, String> config = ConfigUtil.getConfigData("maria");
    	
        String url = null;
        String[] hostList = cdsIp.split(",");
        //서버 ip형식 체크
        InetAddress[] Adress = InetAddress.getAllByName(hostList[0]);
        for (InetAddress inetAddress : Adress) {
        	if(inetAddress instanceof Inet6Address) {
        		url = "jdbc:mariadb://address=(protocol=tcp)(host="+inetAddress.getHostAddress()+")(port="+config.get("port")+")/"+database;
        		break;
        	}
        	else if(url == null)
        		url = "jdbc:mariadb://"+inetAddress.getHostAddress()+":"+config.get("port")+"/"+database+"?characterEncoding=UTF-8&serverTimezone=UTC";
        }
        
        //ssl set
        Properties dsProperties = new Properties();
        dsProperties.setProperty("sslMode", "verify-ca");
        dsProperties.setProperty("tlsSocketType", "Custom");
        
		HikariDataSource dataSource = new HikariDataSource();
		dataSource.setDriverClassName("org.mariadb.jdbc.Driver");
		dataSource.setUsername(config.get("user"));
        dataSource.setPassword(config.get("password"));
        dataSource.setDataSourceProperties(dsProperties);
        dataSource.setJdbcUrl(url);
        dataSource.setConnectionTimeout(5000);
        
		return dataSource;
    }
    
    public DataSource cdsDatasource(String file, String password) throws UnknownHostException {
    	String database = "cds";
    	HashMap<String, String> config = ConfigUtil.getConfigData(file);
    	
        String url = null;
        String[] hostList = config.get("host").split(",");
        //서버 ip형식 체크
        InetAddress[] Adress = InetAddress.getAllByName(hostList[0]);
        for (InetAddress inetAddress : Adress) {
        	if(inetAddress instanceof Inet6Address) {
        		url = "jdbc:mariadb://address=(protocol=tcp)(host="+inetAddress.getHostAddress()+")(port="+config.get("port")+")/"+database;
        		break;
        	}
        	else if(url == null)
        		url = "jdbc:mariadb://"+inetAddress.getHostAddress()+":"+config.get("port")+"/"+database+"?characterEncoding=UTF-8&serverTimezone=UTC";
        }
        
        //ssl set
        Properties dsProperties = new Properties();
        dsProperties.setProperty("sslMode", "verify-ca");
        dsProperties.setProperty("tlsSocketType", "Custom");
        
		HikariDataSource dataSource = new HikariDataSource();
		dataSource.setDriverClassName("org.mariadb.jdbc.Driver");
		dataSource.setUsername(config.get("user"));
        dataSource.setPassword(password);
        dataSource.setDataSourceProperties(dsProperties);
        dataSource.setJdbcUrl(url);
        dataSource.setConnectionTimeout(1000);
        
		return dataSource;
    }
    
    public void setDatasource(DataSource datasource) {
		this.datasource = datasource;
	}
    
    @Bean(name="cdsSqlSessionFactory")
    public SqlSessionFactory cdsSqlSessionFactory(@Qualifier("cdsDatasource") DataSource cdsDatasource, ApplicationContext applicationContext) throws Exception{
		//세션 생성 시, 빌드된 DataSource를 세팅하고 SQL문을 관리할 mapper.xml의 경로를 알려준다.
		SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
		sqlSessionFactoryBean.setDataSource(cdsDatasource);
		sqlSessionFactoryBean.setTypeAliasesPackage("com.secrab.na.vo");
		sqlSessionFactoryBean.setMapperLocations(applicationContext.getResources("classpath:mybatis/mapper/cds/*.xml"));
		return sqlSessionFactoryBean.getObject();
	}
    
    @Bean(name = "cdsSqlSession")
    public SqlSessionTemplate cdsSqlSession(SqlSessionFactory cdsSqlSessionFactory) {
        return new SqlSessionTemplate(cdsSqlSessionFactory);
    }
}
