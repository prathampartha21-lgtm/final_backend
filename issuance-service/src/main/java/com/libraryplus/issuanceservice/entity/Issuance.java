package com.libraryplus.issuanceservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "issuance")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Issuance {

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getBook() {
		return book;
	}

	public void setBook(String book) {
		this.book = book;
	}

	public LocalDate getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(LocalDate issueDate) {
		this.issueDate = issueDate;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public LocalDate getReturnDate() {
		return returnDate;
	}

	public void setReturnDate(LocalDate returnDate) {
		this.returnDate = returnDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String book;

    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    private String status; // ISSUED / RETURNED
    
    @Column(name = "book_name")
    private String bookName;
    private String userName;

    public Issuance() {
    }

    // ✅ Constructor
    public Issuance(String bookName, String userName) {
        this.bookName = bookName;
        this.userName = userName;
    }

    // ✅ Default constructor (IMPORTANT for JPA)
    // ✅ Getters
    public String getBookName() {
        return bookName;
    }

    public String getUserName() {
        return userName;
    }

}
