package com.secrab.na;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.RestController;

import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.scheduler.Scheduler;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.MultiThreadUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSessionListener;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@SpringBootApplication
@EnableScheduling
public class NaGuardApplication implements CommandLineRunner{
	
	@Autowired
	SchedulerRunner schedulerRunner;
	
	private static Logger logger = LoggerFactory.getLogger(Scheduler.class);
	 
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	 
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Autowired
    @Resource(name = "datasource")
    private DataSource datasource;

	@Bean
    public HttpSessionListener httpSessionListener() {
    	return new SessionConfig();
    }
	
	public static void main(String[] args) {
		SpringApplication.run(NaGuardApplication.class, args);
	}
	
	@Override
	public void run(String... args) throws Exception {
		String encString = Pbkdf2PasswordEncoderUtil.key();
		
		if(!encString.equals("")) { //최초 키 등록 시 adm info update
			String sql = "UPDATE adm_user SET pswd='"+encString+"' WHERE id ='admin'",
					sql2 ="UPDATE adm_pswd_history SET adm_pswd='"+encString+"' WHERE adm_id='admin'",
					sql3 = "UPDATE adm_policy SET value='"+encString+"' WHERE pkey='default_pswd'";
				

			Connection connection = null;
			try {
				connection = datasource.getConnection();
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
			finally {
				if ( connection != null ) {
					try {
						connection.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		}
		
		  String naIp = "";
		  String ip = "";
          int pairMode = 0;
          try {
        	  
        	ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
          	//naIp = CommonUtil.getHostAddr("localhost");
          	naIp = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];

          	//na pair mode 0 : single, 1: pair
            pairMode = userMapper.selNaPairMode();
      	
            MultiThreadUtil.start(ip, naIp, pairMode);
          }catch(Exception e2) {
          	logger.error(e2.getMessage());
          }
		
		schedulerRunner.runScheduler();
	}
    
    
}
