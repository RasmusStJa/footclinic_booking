package model;

import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class SMSMessage {
	private String messageText;
	private LocalDateTime sendDate;
	private String status;
	private Patient patient;
	private ScheduledFuture<?> task;
	
	public SMSMessage(String messageText, LocalDateTime sendDate, String status, Patient patient) {
		super();
		this.messageText = messageText;
		this.sendDate = sendDate;
		this.status = status;
		this.patient = patient;
		ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
		task = scheduler.schedule(sendSMS(), 24, TimeUnit.HOURS);
	}
	
	public Runnable sendSMS() {
		Runnable runSMS = new Runnable() {
			public void run() {
				System.out.println(this);
			}
		};
		return runSMS;
	}
	
	public String getMessageText() 		{ return messageText; 	}
	public LocalDateTime getSendDate() 	{ return sendDate; 		}
	public String getStatus() 			{ return status; 		}
	public void cancelSMS() 			{ task.cancel(false); 	}
	public Patient getPatient() 		{ return patient; 		}
	
	public void setMessageText(String messageText) 	{ this.messageText = messageText; 	}
	public void setSendDate(LocalDateTime sendDate) { this.sendDate = sendDate; 		}
	public void setStatus(String status) 			{ this.status = status; 			}
	public void setPatient(Patient patient) 		{ this.patient = patient; 			}

	@Override
	public String toString() {
		return "SMSMessage [messageText=" + messageText + ", sendDate=" + sendDate + ", status=" + status + ", patient="
				+ patient + ", task=" + task + "]";
	}	
}
