package lk.jiat.slsmartfashion.dto;

public class UserAddressDTO {
    private int id;
    private String lineOne;
    private String lineTwo;
    private CityDTO city;
    private String postalCode;
    private String mobile;
    private boolean isPrimary;
    private UserDTO user;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLineOne() { return lineOne; }
    public void setLineOne(String lineOne) { this.lineOne = lineOne; }
    public String getLineTwo() { return lineTwo; }
    public void setLineTwo(String lineTwo) { this.lineTwo = lineTwo; }
    public CityDTO getCity() { return city; }
    public void setCity(CityDTO city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public boolean isPrimary() { return isPrimary; }
    public void setPrimary(boolean primary) { isPrimary = primary; }
    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }
}
