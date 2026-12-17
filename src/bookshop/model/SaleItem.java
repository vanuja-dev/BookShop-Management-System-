package bookshop.model;

public class SaleItem {
    private int saleItemId;
    private int saleId;
    private int bookId;
    private int quantity;
    private double unitPrice;

    // Constructor for a NEW sale item
    public SaleItem(int saleId, int bookId, int quantity, double unitPrice) {
        this.saleId = saleId;
        this.bookId = bookId;
        setQuantity(quantity);
        this.unitPrice = unitPrice;
    }

    // Constructor for an EXISTING sale item loaded from the database
    public SaleItem(int saleItemId, int saleId, int bookId, int quantity, double unitPrice) {
        this(saleId, bookId, quantity, unitPrice);
        this.saleItemId = saleItemId;
    }

    public int getSaleItemId() {
        return saleItemId;
    }

    public void setSaleItemId(int saleItemId) {
        this.saleItemId = saleItemId;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    // This is a CALCULATED method - it does not store data, it computes
    // a result on demand whenever it is called.
    public double getSubtotal() {
        return quantity * unitPrice;
    }

    @Override
    public String toString() {
        return "SaleItem{bookId=" + bookId + ", qty=" + quantity + ", subtotal=" + getSubtotal() + "}";
    }
}