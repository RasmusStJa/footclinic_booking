package model;

public class InvoiceLine {
	private int qty;
	private double unitPrice;
	private Product product;
	private Treatment treatment;

	public InvoiceLine(int qty, double unitPrice, Product product, Treatment treatment) {
		setQty(qty);
		setUnitPrice(unitPrice);
		setProduct(product);
		setTreatment(treatment);
	}

	public double getLineTotal()  	{ return unitPrice * qty; 	}
	public int getQty()				{ return qty; 				}
	public double getUnitPrice() 	{ return unitPrice; 		}
	public Product getProduct() 	{ return product; 			}
	
	public void setQty(int qty) 					{ this.qty = qty; 				}
	public void setUnitPrice(double unitPrice) 		{ this.unitPrice = unitPrice; 	}
	public void setProduct(Product product) 		{ this.product = product; 		}
	public Treatment getTreatment() 				{ return treatment; 			}
	public void setTreatment(Treatment treatment) 	{ this.treatment = treatment; 	}
}
