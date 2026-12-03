package model;

import java.time.LocalDateTime;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class SMSMessage {
	
	
	private String messageText;
	private LocalDateTime sendDate;
	private String status;
	private Patient patient;
	private ScheduledFuture<?> task;
	
	public SMSMessage(String messageText, LocalDateTime sendDate, String status, Patient patient, ScheduledExecutorService scheduler) {
		super();
		this.messageText = messageText;
		this.sendDate = sendDate;
		this.status = status;
		this.patient = patient;
		task = scheduler.schedule(sendSMS(), 24, TimeUnit.HOURS);
		
	}
	
	public Runnable sendSMS()
	{
		Runnable runSMS = new Runnable() {
			public void run() {System.out.println("Til: " + patient);
			System.out.println("Sendt: "+ sendDate);
			System.out.println(messageText);
			}
		};
		return runSMS;
	}
	
	public void cancelSMS()
	{
		task.cancel(false);
	}
	
	
	public String getMessageText() {
		return messageText;
	}


	public void setMessageText(String messageText) {
		this.messageText = messageText;
	}


	public LocalDateTime getSendDate() {
		return sendDate;
	}


	public void setSendDate(LocalDateTime sendDate) {
		this.sendDate = sendDate;
	}


	public String getStatus() {
		return status;
	}


	public void setStatus(String status) {
		this.status = status;
	}


	public Patient getPatient() {
		return patient;
	}


	public void setPatient(Patient patient) {
		this.patient = patient;
	}

	

}
