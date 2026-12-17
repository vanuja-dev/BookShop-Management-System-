package bookshop.model;

public class Supplier {
    private int supplierId;
    private String supplierName;
    private String contactNumber;
    private String email;
    private String address;

    // Constructor for a NEW supplier (no ID yet)
    public Supplier(String supplierName, String contactNumber, String email, String address) {
        this.supplierName = supplierName;
        this.contactNumber = contactNumber;
        this.email = email;
        this.address = address;
    }

    // Constructor for an EXISTING supplier loaded from the database
    public Supplier(int supplierId, String supplierName, String contactNumber, String email, String address) {
        this(supplierName, contactNumber, email, address);
        this.supplierId = supplierId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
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
        return "Supplier{id=" + supplierId + ", name='" + supplierName + "'}";
    }
}