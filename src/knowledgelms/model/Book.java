package knowledgelms.model;

/**
 * Represents a book in the library catalogue.
 */
public class Book {

    private int    bookId;
    private String title;
    private String author;
    private String publisher;
    private String isbn;
    private String categoryName;
    private int    totalCopies;
    private int    availableCopies;

    public Book() {}

    public Book(int bookId, String title, String author, String publisher,
                String isbn, String categoryName,
                int totalCopies, int availableCopies) {
        this.bookId          = bookId;
        this.title           = title;
        this.author          = author;
        this.publisher       = publisher;
        this.isbn            = isbn;
        this.categoryName    = categoryName;
        this.totalCopies     = totalCopies;
        this.availableCopies = availableCopies;
    }

    public boolean isAvailable() { return availableCopies > 0; }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public int    getBookId()            { return bookId; }
    public void   setBookId(int v)       { this.bookId = v; }

    public String getTitle()             { return title; }
    public void   setTitle(String v)     { this.title = v; }

    public String getAuthor()            { return author; }
    public void   setAuthor(String v)    { this.author = v; }

    public String getPublisher()         { return publisher; }
    public void   setPublisher(String v) { this.publisher = v; }

    public String getIsbn()              { return isbn; }
    public void   setIsbn(String v)      { this.isbn = v; }

    public String getCategoryName()          { return categoryName; }
    public void   setCategoryName(String v)  { this.categoryName = v; }

    public int  getTotalCopies()         { return totalCopies; }
    public void setTotalCopies(int v)    { this.totalCopies = v; }

    public int  getAvailableCopies()     { return availableCopies; }
    public void setAvailableCopies(int v){ this.availableCopies = v; }

    @Override
    public String toString() {
        return String.format("[%d] %-35s | %-20s | %-12s | Avail: %d/%d",
                bookId, title, author, categoryName, availableCopies, totalCopies);
    }
}
