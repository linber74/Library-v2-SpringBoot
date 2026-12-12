package se.linda.library.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.BookRequest;
import se.linda.library.exception.DuplicateItemException;
import se.linda.library.exception.ItemNotFoundException;
import se.linda.library.mapper.BookMapper;
import se.linda.library.model.entity.Book;
import se.linda.library.model.enums.BookFormat;
import se.linda.library.model.enums.FanficType;
import se.linda.library.repository.BookRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookService bookService;

    private Book testBook;
    private Book testBook2;
    private Book testBook3;
    private Book testBook4;
    List<Book> testAllBooks;

    @BeforeEach
    public void setUp() {
        testBook = new Book();
        testBook.setId(1L);
        testBook.setTitle("The Hobbit");
        testBook.setAuthor(List.of("Tolkien"));
        testBook.setBookFormat(BookFormat.PRINT_BOOK);

        testBook2 = new Book();
        testBook2.setId(2L);
        testBook2.setTitle("Harry Potter");
        testBook2.setAuthor(List.of("J.K. Rowling"));
        testBook2.setBookFormat(BookFormat.EBOOK);

        testBook3 = new Book();
        testBook3.setId(3L);
        testBook3.setTitle("A Fanfic Story");
        testBook3.setBookFormat(BookFormat.FANFICTION);
        testBook3.setFanficType(FanficType.CANON);
        testBook3.setFandom(List.of("Harry Potter"));

        testBook4 = new Book();
        testBook4.setId(4L);
        testBook4.setTitle("Good Omens");
        testBook4.setAuthor(List.of("Pratchett", "Gaiman"));
        testBook4.setBookFormat(BookFormat.PRINT_BOOK);

        testAllBooks = List.of(testBook, testBook2, testBook3);
    }

    public BookRequest makeRequest(String title, List<String>authors, BookFormat format) {
        return new BookRequest(title, List.of(), "English", null, null,
                authors, format, null, List.of(), null, null);
    }

    @Test
    public void save_shouldReturnSavedBook() {
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        Book result = bookService.save(testBook);

        assertEquals(testBook.getTitle(), result.getTitle());
        verify(bookRepository).save(testBook);
    }

    @Test
    public void save_shouldThrowException_whenBookIsNull() {
        assertThrows(IllegalArgumentException.class, () -> bookService.save(null));
    }

    @Test
    public void getBookById_shouldReturnBook_whenBookExists() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        Book result = bookService.getById(1L);

        assertEquals(testBook.getTitle(), result.getTitle());
    }

    @Test
    public void getBookById_shouldThrowException_whenBookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ItemNotFoundException.class,
                () -> bookService.getById(99L));
    }

    @Test
    public void deleteById_shouldDeleteBook_whenBookExists() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.deleteById(1L);
        verify(bookRepository).deleteById(1L);
    }

    @Test
    public void deleteById_shouldThrowException_whenBookNotFound() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThrows(ItemNotFoundException.class,
                () -> bookService.deleteById(99L));
        verify(bookRepository, never()).deleteById(any());
    }

    @Test
    public void searchByAuthor_shouldReturnBooks_whenAuthorIsValid() {

        when(bookRepository.findByAuthorContainingIgnoreCase("Tolkien"))
                .thenReturn(List.of(testBook));

        List<Book> result = bookService.searchByAuthor("Tolkien");

        assertEquals(1, result.size());
    }

    @Test
    public void searchByAuthor_shouldThrowException_whenAuthorIsBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> bookService.searchByAuthor(""));
    }

    @Test
    public void searchByBookFormat_shouldReturnBooks_whenBookFormatIsValid() {

        when(bookRepository.findByBookFormat(BookFormat.EBOOK))
                .thenReturn(List.of(testBook2));

        List<Book> result = bookService.searchByBookFormat(BookFormat.EBOOK);
        assertEquals(1, result.size());
    }

    @Test
    public void searchByBookFormat_shouldThrowException_whenBookFormatIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> bookService.searchByBookFormat(null));
    }

    @Test
    public void searchByFanficType_shouldReturnBooks_whenFanficTypeIsValid() {

        when(bookRepository.findByFanficType(FanficType.CANON))
                .thenReturn(List.of(testBook3));

        List<Book> result = bookService.searchByFanficType(FanficType.CANON);
        assertEquals(1, result.size());
    }

    @Test
    public void searchByFanficType_shouldThrowException_whenFanficTypeIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> bookService.searchByFanficType(null));
    }

    @Test
    public void searchByFandom_shouldReturnBooks_whenFandomIsValid() {

        when(bookRepository.findByFandomContainingIgnoreCase("Harry Potter"))
                .thenReturn(List.of(testBook3));

        List<Book> result = bookService.searchByFandom("Harry Potter");
        assertEquals(1, result.size());
    }

    @Test
    public void searchByFandom_shouldThrowException_whenFandomIsBlank() {

        assertThrows(IllegalArgumentException.class,
                () -> bookService.searchByFandom(""));
    }

    @Test
    public void getAllAuthors_shouldReturnDistinctAuthors() {
        when(bookRepository.findDistinctAuthors()).thenReturn(List.of("Anne Rice", "J.K. Rowling", "Tolkien"));
        List<String> result = bookService.getAllAuthors();
        assertEquals(3, result.size());
        assertEquals(List.of("Anne Rice", "J.K. Rowling", "Tolkien"), result);
    }

    @Test
    public void getAllAuthors_shouldReturnEmptyList_whenNoAuthorsFound() {
        when(bookRepository.findDistinctAuthors()).thenReturn(List.of());
        List<String> result = bookService.getAllAuthors();
        assertEquals(0, result.size());
    }

    @Test
    public void getAllFandoms_shouldReturnDistinctFandom() {
        when(bookRepository.findDistinctFandoms()).thenReturn(List.of("Criminal Minds", "Xena", "Grey's Anatomy"));
        List<String> result = bookService.getAllFandoms();
        assertEquals(3, result.size());
        assertEquals(List.of("Criminal Minds", "Xena", "Grey's Anatomy"), result);
    }

    @Test
    public void getAllFandoms_shouldReturnEmptyList_whenNoFandomsFound() {
        when(bookRepository.findDistinctFandoms()).thenReturn(List.of());
        List<String> result = bookService.getAllFandoms();
        assertEquals(0, result.size());
    }

    @Test
    public void checkNotDuplicate_shouldThrow_whenSameTitleAuthorAndFormat() {
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook));
        assertThrows(DuplicateItemException.class, () -> bookService.checkNotDuplicate("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK));
    }

    @Test
    public void checkNotDuplicate_shouldThrow_whenTitleHasDifferentCaseAndSpaces() {
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook));
        assertThrows(DuplicateItemException.class, () -> bookService.checkNotDuplicate(" the Hobbit", List.of("tolkien"), BookFormat.PRINT_BOOK));
    }

    @Test
    public void checkNotDuplicate_shouldNotThrow_whenAuthorIsDifferent() {
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook));
        assertDoesNotThrow(() -> bookService.checkNotDuplicate("The Hobbit", List.of("Astrid Lindgren"), BookFormat.PRINT_BOOK));
    }

    @Test
    public void checkNotDuplicate_shouldThrow_whenAuthorsAreInDifferentOrder() {
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook4));
        assertThrows(DuplicateItemException.class, () -> bookService.checkNotDuplicate("Good Omens", List.of("Gaiman", "Pratchett"), BookFormat.PRINT_BOOK));
    }

    @Test
    public void checkNotDuplicate_shouldNotThrow_whenFormatIsDifferent() {
        when(bookRepository.findByBookFormat(BookFormat.EBOOK)).thenReturn(List.of());
        assertDoesNotThrow(() -> bookService.checkNotDuplicate("The Hobbit", List.of("Tolkien"), BookFormat.EBOOK));
        verify(bookRepository, never()).findByBookFormat(BookFormat.PRINT_BOOK);
    }

    @Test
    public void checkNotDuplicate_shouldNotThrow_whenNoBooksExist() {
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of());
        assertDoesNotThrow(() -> bookService.checkNotDuplicate("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK));
    }

    @Test
    public void checkNotDuplicate_exceptionMessage_shouldContainExistingBookId() {
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook));
        DuplicateItemException exception = assertThrows(DuplicateItemException.class, () -> bookService.checkNotDuplicate("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK));
        assertTrue(exception.getMessage().contains("id 1"));
    }

    @Test
    public void checkNotDuplicate_shouldHandleBooksWithoutAuthors() {
        when(bookRepository.findByBookFormat(BookFormat.FANFICTION)).thenReturn(List.of(testBook3));
        assertThrows(DuplicateItemException.class, () -> bookService.checkNotDuplicate("A Fanfic Story", List.of(), BookFormat.FANFICTION));
    }

    @Test
    public void checkNotDuplicate_shouldNotThrow_whenOnlyMatchIsTheBookBeingEdited() {
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook));
        assertDoesNotThrow(() -> bookService.checkNotDuplicate("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK, 1L));
    }

    @Test
    public void checkNotDuplicate_shouldThrow_whenMatchIsAnotherBook (){
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook));
        assertThrows(DuplicateItemException.class, ()-> bookService.checkNotDuplicate("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK, 99L));
    }

    @Test
    public void checkNotDuplicate_shouldThrow_whenAnotherCopyExistsBesideTheEditedBook() {
        Book newCopy = new Book();
        newCopy.setId(6L);
        newCopy.setTitle("The Hobbit");
        newCopy.setAuthor(List.of("Tolkien"));
        newCopy.setBookFormat(BookFormat.PRINT_BOOK);

        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook, newCopy));
        DuplicateItemException exception = assertThrows(DuplicateItemException.class, ()-> bookService.checkNotDuplicate("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK, 1L));
        assertTrue(exception.getMessage().contains("id 6"));
    }

    @Test
    public void update_shouldUpdateAndSave_whenBookExists(){
        BookRequest request = makeRequest("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.save(testBook)).thenReturn(testBook);

        Book result = bookService.update(1L, request, false);

        verify(bookMapper).updateEntity(testBook, request);
        verify(bookRepository).save(testBook);
        assertSame(testBook, result);
    }

    @Test
    public void update_shouldThrowNotFound_whenIdDoesNotExist(){
        BookRequest request = makeRequest("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK);
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ItemNotFoundException.class, ()-> bookService.update(99L,request, false));
        verify(bookMapper, never()).updateEntity(any(), any());
        verify(bookRepository, never()).save(any());
    }

    @Test
    public void update_shouldNotWarn_whenNothingIdentifyingChanged(){
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook));

        BookRequest request = makeRequest("The Hobbit", List.of("Tolkien"), BookFormat.PRINT_BOOK);

        assertDoesNotThrow(()-> bookService.update(1L, request, false));
       verify(bookMapper).updateEntity(testBook, request);
       verify(bookRepository).save(testBook);
    }

    @Test
    public void update_shouldThrowDuplicate_whenMatchesAnotherBook (){
        BookRequest request = makeRequest("Good Omens", List.of("Pratchett", "Gaiman"), BookFormat.PRINT_BOOK);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.findByBookFormat(BookFormat.PRINT_BOOK)).thenReturn(List.of(testBook, testBook4));
        assertThrows(DuplicateItemException.class, ()-> bookService.update(1L, request, false));
        verify(bookMapper, never()).updateEntity(any(), any());
        verify(bookRepository, never()).save(any());
    }

    @Test
    public void update_shouldSave_whenAllowDuplicateIsTrue(){
        BookRequest request = makeRequest("Good Omens", List.of("Pratchett", "Gaiman"), BookFormat.PRINT_BOOK);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        assertDoesNotThrow(() -> bookService.update(1L, request, true));
        verify(bookRepository).save(testBook);
        verify(bookRepository, never()).findByBookFormat(any());
    }
}
