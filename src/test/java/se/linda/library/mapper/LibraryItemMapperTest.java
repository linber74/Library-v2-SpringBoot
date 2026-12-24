package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import se.linda.library.dto.response.LibraryItemResponse;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.Book;
import se.linda.library.model.enums.ItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LibraryItemMapperTest {

    LibraryItemMapper mapper = new LibraryItemMapper();

    @Test
    public void toResponse_shouldMapAllFields_whenSeriesAndUniverseExist() {
        Book book = new Book();
        book.setTitle("Title");
        book.setItemType(ItemType.BOOK);
        book.setGenre(List.of("Fantasy"));
        book.setLanguage("Svenska");
        book.setSeriesInfo(new SeriesInfo("Boss Series"));
        book.setPartNumber(2);
        book.setUniverse(new Universe("Marvel"));
        book.setSynopsis("Synopsis");

        LibraryItemResponse response = mapper.toResponse(book);

        assertEquals("Title", response.title());
        assertEquals(ItemType.BOOK, response.itemType());
        assertEquals(List.of("Fantasy"), response.genre());
        assertEquals("Svenska", response.language());
        assertEquals("Boss Series", response.seriesName());
        assertEquals(2, response.seriesPartNumber());
        assertEquals("Marvel", response.universeName());
        assertEquals("Synopsis", response.synopsis());
    }

    @Test
    public void toResponse_shouldReturnNullSeriesAndUniverse_whenMissing() {
        Book book = new Book();
        LibraryItemResponse response = mapper.toResponse(book);
        assertNull(response.seriesName());
        assertNull(response.seriesPartNumber());
        assertNull(response.universeName());
    }
}
