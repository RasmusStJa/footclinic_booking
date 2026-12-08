package model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Invoice {
	public enum Status {
		ISSSUED,
		SENT,
		PAID,
		OVERDUE
	}
	
	private int invoiceNum;
	private LocalDate date;
	private Status paymentStatus;
	private Patient patient;
	private ArrayList<InvoiceLine> lines;
	
	public Invoice(int invoiceNum, LocalDate date, String paymentStatus, Patient patient,
			ArrayList<InvoiceLine> lines) {
		setInvoiceNum(invoiceNum);
		setDate(date);
		setPaymentStatus(paymentStatus);
		setPatient(patient);
		setLines(lines);
	}
	
	public double getTotalAmount() 				{ return lines.stream().mapToDouble(lines -> lines.getLineTotal()).sum(); }
	public int getInvoiceNum() 					{ return invoiceNum; 						}
	public LocalDate getDate() 					{ return date; 								}
	public String getPaymentStatusString() 		{ return getPaymentStatusEnum().toString(); }
	public Status getPaymentStatusEnum()		{ return paymentStatus;						}
	public Patient getPatient() 				{ return patient; 							}
	public ArrayList<InvoiceLine> getLines() 	{ return lines; 							}
	
	public void addLine(InvoiceLine l) 					{ lines.add(l); 						}
	public void setInvoiceNum(int invoiceNum) 			{ this.invoiceNum = invoiceNum; 		}
	public void setDate(LocalDate date) 				{ this.date = date; 					}
	public void setPatient(Patient patient) 			{ this.patient = patient; 				}
	public void setLines(ArrayList<InvoiceLine> lines) 	{ this.lines = lines; 					}
	public void setPaymentStatus(Status paymentStatus) 	{ this.paymentStatus = paymentStatus; 	}
	public void setPaymentStatus(String paymentStatus)	{
		setPaymentStatus(Status.valueOf(paymentStatus));
	}
}
