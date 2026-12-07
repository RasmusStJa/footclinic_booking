package model;

public class Product {
	int productNum;
	String name;
	double price;
	double purchasePrice;
	int qty;
	
	//With explicit purchase price
	public Product(int productNum, String name, double price, double purchasePrice, int qty) {
		setProductNum(productNum);
		setName(name);
		setPrice(price);
		setPurchasePrice(purchasePrice);
		setQty(qty);
	}
	
	//Without explicit purchase price
	public Product(int productNum, String name, double price, int qty) {
		this(productNum, name, price, price, qty);
	}
	
	public int getProductNum() 			{ return productNum; 	}
	public String getName() 			{ return name; 			}
	public double getPrice() 			{ return price; 		}
	public double getPurchasePrice() 	{ return purchasePrice; }
	public int getQty() 				{ return qty; 			}
	
	public void setProductNum(int productNum) 			{ this.productNum = productNum; 		}
	public void setName(String name) 					{ this.name = name; 					}
	public void setPrice(double price) 					{ this.price = price; 					}
	public void setPurchasePrice(double purchasePrice) 	{ this.purchasePrice = purchasePrice; 	}
	public void setQty(int qty) 						{ this.qty = qty; 						}
}
