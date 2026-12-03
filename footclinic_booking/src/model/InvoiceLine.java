package model;

public class InvoiceLine {
	
	private int qty;
	private double unitPrice;
	private Product product;
	private Treatment treatment;
	
	

	public InvoiceLine(int qty, double unitPrice, Product product, Treatment treatment) {
		super();
		this.qty = qty;
		this.unitPrice = unitPrice;
		this.product = product;
		this.treatment = treatment;
	}

	public double getLineTotal() 
	{
		double sum = unitPrice * qty;
		return sum;
	}
	
	public int getQty() {
		return qty;
	}

	public void setQty(int qty) {
		this.qty = qty;
	}

	public double getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(double unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public Treatment getTreatment() {
		return treatment;
	}

	public void setTreatment(Treatment treatment) {
		this.treatment = treatment;
	}
	
}
