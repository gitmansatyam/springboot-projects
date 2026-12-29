package com.example.library.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.library.book.dto.BookRequest;
import com.example.library.book.dto.BookResponse;
import com.example.library.book.exception.BookNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private BookRequest request;
    private Book book;

    @BeforeEach
    void setUp() {
        request = new BookRequest("The Hobbit", "J. R. R. Tolkien", "9780547928227", 1937, 4);
        book = new Book("The Hobbit", "J. R. R. Tolkien", "9780547928227", 1937, 4);
        book.setId(1L);
    }

    @Test
    void createBook_returnsSavedBook() {
        // Given
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> {
            Book savedBook = invocation.getArgument(0);
            savedBook.setId(1L);
            return savedBook;
        });

        // When
        BookResponse response = bookService.createBook(request);

        // Then
        assertThat(response).isEqualTo(new BookResponse(
                1L, "The Hobbit", "J. R. R. Tolkien", "9780547928227", 1937, 4
        ));
    }

    @Test
    void getBookById_returnsBookWhenPresent() {
        // Given
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        // When
        BookResponse response = bookService.getBookById(1L);

        // Then
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("The Hobbit");
    }

    @Test
    void getBookById_throwsWhenBookIsMissing() {
        // Given
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book not found with id 99");
    }

    @Test
    void getAllBooks_returnsMappedBooks() {
        // Given
        when(bookRepository.findAll()).thenReturn(List.of(book));

        // When
        List<BookResponse> responses = bookService.getAllBooks();

        // Then
        assertThat(responses).containsExactly(new BookResponse(
                1L, "The Hobbit", "J. R. R. Tolkien", "9780547928227", 1937, 4
        ));
    }

    @Test
    void updateBook_updatesAndReturnsBook() {
        // Given
        BookRequest updatedRequest = new BookRequest("The Hobbit", "J. R. R. Tolkien", "9780547928227", 1937, 6);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);

        // When
        BookResponse response = bookService.updateBook(1L, updatedRequest);

        // Then
        assertThat(response.availableCopies()).isEqualTo(6);
    }

    @Test
    void deleteBook_deletesExistingBook() {
        // Given
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        // When
        bookService.deleteBook(1L);

        // Then
        verify(bookRepository).delete(book);
    }
}
