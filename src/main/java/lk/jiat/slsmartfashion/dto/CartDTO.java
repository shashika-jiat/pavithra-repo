package lk.jiat.slsmartfashion.dto;

import java.util.List;

public class CartDTO {
    private int cartId;
    private int productId;
    private String productName;
    private double price;
    private double finalPrice;
    private double discount;
    private int qty;
    private int availableQty;
    private List<String> images;
    private String sizeValue;
    private String colorValue;

    public int getCartId() { return cartId; }
    public void setCartId(int cartId) { this.cartId = cartId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getFinalPrice() { return finalPrice; }
    public void setFinalPrice(double finalPrice) { this.finalPrice = finalPrice; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public int getAvailableQty() { return availableQty; }
    public void setAvailableQty(int availableQty) { this.availableQty = availableQty; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public String getSizeValue() { return sizeValue; }
    public void setSizeValue(String sizeValue) { this.sizeValue = sizeValue; }
    public String getColorValue() { return colorValue; }
    public void setColorValue(String colorValue) { this.colorValue = colorValue; }
}
