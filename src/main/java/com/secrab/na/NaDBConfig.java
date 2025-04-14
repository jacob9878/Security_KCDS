package com.secrab.na;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Security;
import java.util.HashMap;
import java.util.Properties;

import javax.sql.DataSource;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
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
@MapperScan(value = "com.secrab.na.mapper.na", sqlSessionFactoryRef = "naSqlSessionFactory")
@EnableTransactionManagement
public class NaDBConfig {

    @Autowired
    private ApplicationContext applicationContext;

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    @Primary
    @Bean(name = "datasource")
    public DataSource createDataSource() {
        String database = "na";
        HashMap<String, String> config = ConfigUtil.getConfigData("maria");
        String[] hostList = CommonUtil.getStringDefault(config.get("host"), "localhost").split(",");
        String url = "jdbc:mariadb://" + hostList[0] + ":" + config.get("port") + "/" + database + "?characterEncoding=UTF-8&serverTimezone=UTC";
        InetAddress[] address;
		try {
			address = InetAddress.getAllByName(hostList[0]);
			for (InetAddress inetAddress : address) {
				if ( inetAddress instanceof Inet6Address) {
					url = "jdbc:mariadb://address=(protocol=tcp)(host=" + inetAddress.getHostAddress() + ")(port=" + config.get("port") + ")/" 
							+ database + "?characterEncoding=UTF-8&serverTimezone=UTC";
				}
			}
		} catch (UnknownHostException e) {
			System.out.println("NA createDataSource UnknownHostException() : "+e.getMessage());
		}
        
        Properties dsProperties = new Properties();
        dsProperties.setProperty("sslMode", "verify-ca");
        dsProperties.setProperty("tlsSocketType", "Custom");
        
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName("org.mariadb.jdbc.Driver");
        dataSource.setUsername(config.get("user"));
        dataSource.setPassword(config.get("password"));
        dataSource.setJdbcUrl(url);
        dataSource.setDataSourceProperties(dsProperties);
        
        return dataSource;
    }
    
    public DataSource naDatasource(String file, String password) throws UnknownHostException {
    	String database = "na";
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
        
		return dataSource;
    }

    @Primary
    @Bean(name = "naSqlSessionFactory")
    public SqlSessionFactoryBean naSqlSessionFactory(@Autowired @Qualifier("datasource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        sessionFactory.setTypeAliasesPackage("com.secrab.na.vo");
        sessionFactory.setMapperLocations(applicationContext.getResources("classpath:mybatis/mapper/na/*.xml"));
        return sessionFactory;
    }

    @Primary
    @Bean(name = "sqlSession")
    public SqlSessionTemplate sqlSession(@Autowired SqlSessionFactoryBean naSqlSessionFactory) throws Exception {
        return new SqlSessionTemplate(naSqlSessionFactory.getObject());
    }
}
