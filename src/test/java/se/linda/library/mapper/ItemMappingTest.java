package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.Book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ItemMappingTest {

    @Test
    public void seriesNameOf_shouldReturnName_whenSeriesExists(){
        Book book = new Book();
        book.setSeriesInfo(new SeriesInfo("Boss Series"));
        assertEquals("Boss Series", ItemMapping.seriesNameOf(book));
    }

    @Test
    public void seriesNameOf_shouldReturnNull_whenNoSeries(){
        Book book = new Book();
        assertNull(ItemMapping.seriesNameOf(book));
    }

    @Test
    public void universeNameOf_shouldReturnName_whenUniverseExists(){
        Book book = new Book();
        book.setUniverse(new Universe("Marvel"));
        assertEquals("Marvel", ItemMapping.universeNameOf(book));
    }

    @Test
    public void universeNameOf_shouldReturnNull_whenNoUniverse(){
        Book book = new Book();
        assertNull(ItemMapping.universeNameOf(book));
    }
}
