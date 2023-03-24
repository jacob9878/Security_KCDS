package com.secrab.na;

import java.sql.Connection;
import java.sql.Statement;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSessionListener;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.RestController;

import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@SpringBootApplication
@EnableScheduling
public class NaGuardApplication implements CommandLineRunner{
	
	@Autowired
	SchedulerRunner schedulerRunner;
	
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
