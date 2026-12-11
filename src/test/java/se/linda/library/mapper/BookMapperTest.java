package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.BookRequest;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.Book;
import se.linda.library.model.enums.BookFormat;
import se.linda.library.model.enums.FanficType;
import se.linda.library.model.enums.ItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    private BookMapper bookMapper;

    public Book makeExistingBook() {
        Book book = new Book();
        book.setId(10L);
        book.setTitle("Book Title");
        book.setItemType(ItemType.BOOK);
        book.setPublishYear(1937);
        book.setAuthor(List.of("Author"));
        book.setGenre(List.of("Genre"));
        book.setLanguage("English");
        book.setBookFormat(BookFormat.FANFICTION);
        book.setFanficType(FanficType.CANON);
        book.setFandom(List.of("Fandom"));
        SeriesInfo seriesInfo = new SeriesInfo("Series Info");
        book.setSeriesInfo(seriesInfo);
        Universe universe = new Universe("Universe");
        book.setUniverse(universe);
        book.setPartNumber(7);
        book.setSynopsis("Synopsis");
        return book;
    }

    public BookRequest makeRequest(String seriesName, String universeName) {
        return new BookRequest("The Hobbit", List.of("Fantasy"),
                "English", seriesName, 1, List.of("Tolkien"),
                BookFormat.PRINT_BOOK, null, List.of(), universeName, "En synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeBook() {
        BookRequest bookRequest = makeRequest(null, null);

        Book book = bookMapper.toEntity(bookRequest);
        assertEquals("The Hobbit", book.getTitle());
        assertEquals(List.of("Tolkien"), book.getAuthor());
        assertEquals(BookFormat.PRINT_BOOK, book.getBookFormat());
        assertEquals(ItemType.BOOK, book.getItemType());
        assertNull(book.getSeriesInfo());
        assertNull(book.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedSeriesAndUniverse() {
        SeriesInfo serie = new SeriesInfo("Middle-earth");
        Universe universe = new Universe("Tolkien Universe");
        when(resolver.resolveSeries("Middle-earth")).thenReturn(serie);
        when(resolver.resolveUniverse("Tolkien Universe")).thenReturn(universe);

        Book book = bookMapper.toEntity(makeRequest("Middle-earth", "Tolkien Universe"));
        assertSame(serie, book.getSeriesInfo());
        assertSame(universe, book.getUniverse());
    }

    @Test
    public void updateEntity_shouldReplaceFieldsButKeepIdTypeAndYear() {
        Book book = makeExistingBook();

        SeriesInfo seriesInfo = new SeriesInfo("Middle-earth");
        Universe universe = new Universe("Tolkien Universe");
        when(resolver.resolveSeries("Middle-earth")).thenReturn(seriesInfo);
        when(resolver.resolveUniverse("Tolkien Universe")).thenReturn(universe);

        bookMapper.updateEntity(book, makeRequest("Middle-earth", "Tolkien Universe"));

        assertEquals("The Hobbit", book.getTitle());
        assertEquals(List.of("Tolkien"), book.getAuthor());
        assertEquals(BookFormat.PRINT_BOOK, book.getBookFormat());
        assertEquals(ItemType.BOOK, book.getItemType());
        assertEquals(1, book.getPartNumber());
        assertEquals("En synopsis", book.getSynopsis());
        assertEquals(10L, book.getId());
        assertEquals(1937, book.getPublishYear());

        assertSame(seriesInfo, book.getSeriesInfo());
        assertSame(universe, book.getUniverse());

        assertNull(book.getFanficType());
        assertTrue(book.getFandom().isEmpty());
    }

    @Test
    public void updateEntity_shouldClearSeriesAndUniverse_whenRequestHasNone() {
        Book book = makeExistingBook();
        bookMapper.updateEntity(book, makeRequest(null, null));
        assertNull(book.getSeriesInfo());
        assertNull(book.getUniverse());
    }

    @Test
    public void updateEntity_shouldClearSeriesAndUniverse_whenRequestHasOne() {
        Book book = makeExistingBook();
        book.setAuthor(List.of("A", "B"));

        bookMapper.updateEntity(book, makeRequest(null, null));
        assertEquals(List.of("Tolkien"), book.getAuthor());
    }
}
