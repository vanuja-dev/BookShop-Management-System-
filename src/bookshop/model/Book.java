package bookshop.model;

public class Book {
    private int bookId;
    private String isbn;
    private String title;
    private String author;
    private int categoryId;
    private int supplierId;
    private double price;
    private int stockQuantity;

    // Constructor for a NEW book (bookId not known yet - database will generate it)
    public Book(String isbn, String title, String author, int categoryId,
                int supplierId, double price, int stockQuantity) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        setPrice(price);
        setStockQuantity(stockQuantity);
    }

    // Constructor for an EXISTING book loaded from the database (includes bookId)
    public Book(int bookId, String isbn, String title, String author, int categoryId,
                int supplierId, double price, int stockQuantity) {
        this(isbn, title, author, categoryId, supplierId, price, stockQuantity);
        this.bookId = bookId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        this.stockQuantity = stockQuantity;
    }

    @Override
    public String toString() {
        return "Book{id=" + bookId + ", title='" + title + "', author='" + author +
               "', price=" + price + ", stock=" + stockQuantity + "}";
    }
}