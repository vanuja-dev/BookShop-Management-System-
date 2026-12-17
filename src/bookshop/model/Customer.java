package bookshop.model;

public class Customer {
    private int customerId;
    private String customerName;
    private String contactNumber;
    private String email;
    private String address;

    // Constructor for a NEW customer (no ID yet)
    public Customer(String customerName, String contactNumber, String email, String address) {
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.email = email;
        this.address = address;
    }

    // Constructor for an EXISTING customer loaded from the database
    public Customer(int customerId, String customerName, String contactNumber, String email, String address) {
        this(customerName, contactNumber, email, address);
        this.customerId = customerId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Customer{id=" + customerId + ", name='" + customerName + "'}";
    }
}