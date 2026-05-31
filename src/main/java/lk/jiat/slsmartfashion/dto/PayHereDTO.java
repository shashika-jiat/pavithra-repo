package lk.jiat.slsmartfashion.dto;

public class PayHereDTO {
    private boolean sandbox;
    private String merchantId;
    private String returnURL;
    private String cancelURL;
    private String notifyURL;
    private String orderId;
    private String items;
    private String amount;
    private String currency;
    private String hash;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String country;

    public boolean isSandbox() { return sandbox; }
    public void setSandbox(boolean sandbox) { this.sandbox = sandbox; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }
    public String getReturnURL() { return returnURL; }
    public void setReturnURL(String returnURL) { this.returnURL = returnURL; }
    public String getCancelURL() { return cancelURL; }
    public void setCancelURL(String cancelURL) { this.cancelURL = cancelURL; }
    public String getNotifyURL() { return notifyURL; }
    public void setNotifyURL(String notifyURL) { this.notifyURL = notifyURL; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}
