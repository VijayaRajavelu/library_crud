package com.vj.librarymgmt.service;

import com.vj.librarymgmt.model.BookEntity;
import com.vj.librarymgmt.pojo.BookRequest;
import com.vj.librarymgmt.pojo.BookResponse;

import java.util.List;

public interface BookService {

    BookResponse addBook(BookRequest request);

    List<BookResponse> getAllBooks();

    List<BookResponse> addMultipleBooks(List<BookRequest> bookRequests);

    BookResponse findBookByIsbn(String isbn);

    //List<BookEntity> searchBooks(String title, String author, String category, boolean availability);
    List<BookResponse> searchBooks(String title, String author, String category, boolean availability);

    BookEntity lendBook(Long id);

    String returnBook(Long id);

    long getTotalBooks();

    void deleteBookByIsbn(String isbn);

    boolean deleteBookById(Long id);
}
