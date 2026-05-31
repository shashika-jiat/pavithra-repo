package lk.jiat.slsmartfashion.dto;

public class CheckoutRequestDTO {
    private boolean currentAddress;
    private String firstName;
    private String lastName;
    private String citySelect;
    private String lineOne;
    private String lineTwo;
    private String postalCode;
    private String mobile;
    private int deliveryTypeId;

    public boolean isCurrentAddress() { return currentAddress; }
    public void setCurrentAddress(boolean currentAddress) { this.currentAddress = currentAddress; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getCitySelect() { return citySelect; }
    public void setCitySelect(String citySelect) { this.citySelect = citySelect; }
    public String getLineOne() { return lineOne; }
    public void setLineOne(String lineOne) { this.lineOne = lineOne; }
    public String getLineTwo() { return lineTwo; }
    public void setLineTwo(String lineTwo) { this.lineTwo = lineTwo; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public int getDeliveryTypeId() { return deliveryTypeId; }
    public void setDeliveryTypeId(int deliveryTypeId) { this.deliveryTypeId = deliveryTypeId; }
}
