package knowledgelms.model;

/**
 * Interface marking entities that can borrow books.
 * Demonstrates the INTERFACE OOP concept from the project spec.
 */
public interface Issuable {
    int    getBorrowLimit();
    String getMemberType();
}
