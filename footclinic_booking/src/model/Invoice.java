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
		super();
		this.invoiceNum = invoiceNum;
		this.date = date;
		this.paymentStatus = paymentStatus;
		this.patient = patient;
		this.lines = lines;
	}
	
	public void addLine(InvoiceLine l)
	{
		lines.add(l);
	}
	
	public double getTotalAmount()
	{
		return lines.stream().mapToDouble(lines -> lines.getLineTotal()).sum();
	}
	
	public int getInvoiceNum() {
		return invoiceNum;
	}

	public void setInvoiceNum(int invoiceNum) {
		this.invoiceNum = invoiceNum;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public Patient getPatient() {
		return patient;
	}

	public void setPatient(Patient patient) {
		this.patient = patient;
	}

	public ArrayList<InvoiceLine> getLines() {
		return lines;
	}

	public void setLines(ArrayList<InvoiceLine> lines) {
		this.lines = lines;
	}


}
