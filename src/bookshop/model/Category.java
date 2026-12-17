package bookshop.model;

public class Category {
    private int categoryId;
    private String categoryName;

    // Constructor for a NEW category (no ID yet - database will assign one)
    public Category(String categoryName) {
        setCategoryName(categoryName);
    }

    // Constructor for an EXISTING category loaded from the database
    public Category(int categoryId, String categoryName) {
        this(categoryName);
        this.categoryId = categoryId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return "Category{id=" + categoryId + ", name='" + categoryName + "'}";
    }
}