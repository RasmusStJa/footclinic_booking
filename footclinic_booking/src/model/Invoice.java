package model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Invoice {
	private int invoiceNum;
	private LocalDate date;
	private String paymentStatus;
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
	public int getInvoiceNum() 					{ return invoiceNum; 	}
	public LocalDate getDate() 					{ return date; 			}
	public String getPaymentStatus() 			{ return paymentStatus; }
	public Patient getPatient() 				{ return patient; 		}
	public ArrayList<InvoiceLine> getLines() 	{ return lines; 		}
	
	public void addLine(InvoiceLine l) 					{ lines.add(l); 						}
	public void setInvoiceNum(int invoiceNum) 			{ this.invoiceNum = invoiceNum; 		}
	public void setDate(LocalDate date) 				{ this.date = date; 					}
	public void setPaymentStatus(String paymentStatus) 	{ this.paymentStatus = paymentStatus; 	}
	public void setPatient(Patient patient) 			{ this.patient = patient; 				}
	public void setLines(ArrayList<InvoiceLine> lines) 	{ this.lines = lines; 					}
}
