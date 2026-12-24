package kg.megalab.bookshelf.entity;

import jakarta.persistence.*;
import kg.megalab.bookshelf.exception.BusinessRuleException;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, unique = true, length = 17)
    private String isbn;

    private Integer publishedYear;

    @Column(nullable = false)
    private int totalCopies;

    @Column(nullable = false)
    private int availableCopies;

    protected Book() {
    }

    public Book(String title, String isbn, Integer publishedYear, int totalCopies) {
        this.title = title;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        changeTotalCopies(totalCopies);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public void setPublishedYear(Integer publishedYear) {
        this.publishedYear = publishedYear;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void changeTotalCopies(int newTotal) {
        int onHand = totalCopies - availableCopies;

        if (newTotal < onHand) {
            throw new BusinessRuleException("Нельзя уменьшить фонд до " + newTotal + ": на руках " + onHand + " экземпляров!");
        }

        this.availableCopies = newTotal - onHand;
        this.totalCopies = newTotal;
    }

    public void issueCopy() {
        if (availableCopies == 0) {
            throw new BusinessRuleException("Нет свободных экземпляров книги '" + title + "'!");
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies == totalCopies) {
            throw new IllegalStateException("Все экземпляры уже в библиотеке!");
        }
        availableCopies++;
    }
}
