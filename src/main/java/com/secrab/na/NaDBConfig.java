package com.secrab.na;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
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
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.zaxxer.hikari.HikariDataSource;


@Configuration
@MapperScan(value="com.secrab.na.mapper.na", sqlSessionFactoryRef="naSqlSessionFactory")
@EnableTransactionManagement
public class NaDBConfig {
	//private final ConfigProperties configProperties;
	
	@Autowired
	private ApplicationContext applicationContext;
	
	@Primary
	@Bean(name = "datasource")
	public DataSource createDataSource() throws FileNotFoundException, IOException {
		String database = "na";
		//String database = configProperties.getProperty("na.database.name");
		
        HashMap<String, String> config = ConfigUtil.getConfigData("mysql");
        String url = null;
        String[] hostList = CommonUtil.getStringDefault(config.get("host"), "localhost").split(",");
        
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
        
        Properties dsProperties = new Properties();
        dsProperties.setProperty("sslMode", "trust");
        // mtls 적용
        dsProperties.setProperty("keyStore", config.get("ssl-p12"));
        dsProperties.setProperty("keyStorePassword", config.get("ssl-password"));
        dsProperties.setProperty("keyStoreType", "PKCS12");
        
		HikariDataSource dataSource = new HikariDataSource();
		dataSource.setDriverClassName("org.mariadb.jdbc.Driver");
        dataSource.setUsername(config.get("user"));
        dataSource.setPassword(config.get("password"));
        dataSource.setDataSourceProperties(dsProperties);
        dataSource.setJdbcUrl(url);
		return dataSource;
	}

	/*
     * SqlSessionFactory 설정 
     */
	@Primary
	@Bean(name="naSqlSessionFactory")
    public SqlSessionFactory naSqlSessionFactory(@Qualifier("datasource") DataSource dataSource) throws Exception{
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(createDataSource());
        sessionFactory.setTypeAliasesPackage("com.secrab.na.vo");
        sessionFactory.setMapperLocations(applicationContext.getResources("classpath:mybatis/mapper/na/*.xml"));
        return sessionFactory.getObject();
    }
	
	@Primary
    @Bean(name = "sqlSession")
    public SqlSessionTemplate sqlSession(SqlSessionFactory naSqlSessionFactory) {
        return new SqlSessionTemplate(naSqlSessionFactory);
    }
}
