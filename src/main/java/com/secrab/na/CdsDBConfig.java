package com.secrab.na;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Properties;

import jakarta.annotation.Resource;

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


@Configuration
@MapperScan(value="com.secrab.na.mapper.cds", sqlSessionFactoryRef="cdsSqlSessionFactory")
@EnableTransactionManagement
public class CdsDBConfig {
	//private final ConfigProperties configProperties;
	
	@Autowired
    @Resource(name = "datasource")
    private HikariDataSource datasource;
	
	@Bean(name="cdsDatasource")
    public HikariDataSource cdsDatasource() throws UnknownHostException {
    	String database = "cds";
//    	String database = configProperties.getProperty("cds.database.name");
    	
    	HashMap<String, String> config = ConfigUtil.getConfigData("mysql");
        String url = null;
        
        String sql = "SELECT value FROM proxy_config WHERE pkey = 'cds_ip'";
        ResultSet rs = null;
        String cdsIp = "";
        try (Connection connection = ((Statement) datasource).getConnection()){
        	Statement statement = connection.createStatement();
        	rs = statement.executeQuery(sql);
        	
        	while (rs.next()) {
        		cdsIp = rs.getString("value");
			}
        	statement.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
        
        //서버 ip형식 체크
        InetAddress[] Adress = InetAddress.getAllByName(cdsIp);
        for (InetAddress inetAddress : Adress) {
        	if(inetAddress instanceof Inet6Address) {
        		url = "jdbc:mariadb://address=(protocol=tcp)(host="+inetAddress.getHostAddress()+")(port="+config.get("port")+")/"+database;
        		break;
        	}
        	else if(url == null)
        		url = "jdbc:mariadb://"+inetAddress.getHostAddress()+":"+config.get("port")+"/"+database+"?characterEncoding=UTF-8&serverTimezone=UTC";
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
    
    @Bean(name="cdsSqlSessionFactory")
	//public SqlSessionFactory cdsSqlSessionFactory(@Qualifier("cdsDatasource") HikariDataSource cdsDatasource, ApplicationContext applicationContext) throws Exception{
    public SqlSessionFactory sqlSessionFactory(HikariDataSource cdsDatasource, ApplicationContext applicationContext) throws Exception{
		//세션 생성 시, 빌드된 DataSource를 세팅하고 SQL문을 관리할 mapper.xml의 경로를 알려준다.
		SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
		sqlSessionFactoryBean.setDataSource(cdsDatasource);
		sqlSessionFactoryBean.setMapperLocations(applicationContext.getResources("classpath:mybatis/mapper/cds/*.xml"));
		sqlSessionFactoryBean.setTypeAliasesPackage("com.secrab.na.vo");
		return sqlSessionFactoryBean.getObject();
	}
	
	@Bean(name="cdsSqlSessionTemplate")
	public SqlSessionTemplate cdsSqlSessionTemplate(SqlSessionFactory cdsSqlSessionFactory) throws Exception{
		return new SqlSessionTemplate(cdsSqlSessionFactory);
	}
}
