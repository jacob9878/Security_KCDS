package com.secrab.na;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Properties;

import javax.annotation.Resource;
import javax.servlet.http.HttpSessionListener;
import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.RestController;

import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.ConfigUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@SpringBootApplication
@EnableScheduling
@MapperScan(value={"com.secrab.na"})
public class NaGuardApplication implements CommandLineRunner{
	
	private final ConfigProperties configProperties;

	@Autowired
	private ApplicationContext applicationContext;
	
	@Autowired
	SchedulerRunner schedulerRunner;
	
	@Autowired
    @Resource(name = "datasource")
    private DataSource datasource;
	
	public static void main(String[] args) {
		SpringApplication.run(NaGuardApplication.class, args);
	}
	
	@Primary
	@Bean(name = "datasource")
	public DataSource createDataSource() throws FileNotFoundException, IOException {
		String database = configProperties.getProperty("na.database.name");
		
        HashMap<String, String> config = ConfigUtil.getConfigData("mysql");
        String url = null;
        
        //서버 ip형식 체크
        InetAddress[] Adress = InetAddress.getAllByName(config.get("host"));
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

	/*
     * SqlSessionFactory 설정 
     */
	@Primary
    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception{
    	
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(createDataSource());
        sessionFactory.setMapperLocations(applicationContext.getResources("classpath:mybatis/mapper/**/*.xml"));
        sessionFactory.setTypeAliasesPackage("com.secrab.na.vo");
        return sessionFactory.getObject();
        
    }
    
    @Bean
    public HttpSessionListener httpSessionListener() {
    	return new SessionConfig();
    }

	@Override
	public void run(String... args) throws Exception {
		String encString = Pbkdf2PasswordEncoderUtil.key();
		
		if(!encString.equals("")) {
			String sql = "UPDATE adm_user SET pswd='"+encString+"' WHERE id ='admin'",
					sql2 ="UPDATE adm_pswd_history SET adm_pswd='"+encString+"' WHERE adm_id='admin'",
					sql3 = "UPDATE adm_policy SET value='"+encString+"' WHERE pkey='default_pswd'";
				
				try (Connection connection = datasource.getConnection()) {
					Statement statement = connection.createStatement();
		            
		            statement.addBatch(sql);
		            statement.addBatch(sql2);
		            statement.addBatch(sql3);
		            
		            statement.executeBatch();
		            statement.clearBatch();
		            
		            statement.close();
				} catch (Exception e) {
					 e.printStackTrace();
				}
		}
		
		schedulerRunner.runScheduler();
	}
    
    
}
