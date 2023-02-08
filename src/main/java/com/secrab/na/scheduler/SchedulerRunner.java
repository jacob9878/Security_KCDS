package com.secrab.na.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SchedulerRunner {
	
	@Autowired
	Scheduler scheduler;
	
	public void runScheduler() {
		scheduler.startScheduler();
	}
	
	public void stopScheduler() {
		scheduler.stopScheduler();
	}
	
	public void restartScheduler() {
		try {
			scheduler.stopScheduler();
			Thread.sleep(10000);
			scheduler.startScheduler();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
