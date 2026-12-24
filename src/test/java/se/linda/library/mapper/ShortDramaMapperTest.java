package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.ShortDramaRequest;
import se.linda.library.dto.response.ShortDramaResponse;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.ShortDrama;
import se.linda.library.model.enums.ItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ShortDramaMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    ShortDramaMapper mapper;

    public ShortDramaRequest makeRequest(String seriesName, Integer partNumber, String universeName) {
        return new ShortDramaRequest("Title", "Svenska",
                List.of("Enemy to Lovers"), seriesName, partNumber, 120,
                universeName, "Synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeShortDrama(){
        ShortDrama shortDrama = mapper.toEntity(makeRequest(null, null, null));

        assertEquals("Title", shortDrama.getTitle());
        assertEquals("Svenska", shortDrama.getLanguage());
        assertEquals(List.of("Enemy to Lovers"), shortDrama.getTropeGenre());
        assertEquals(120, shortDrama.getDurationSeconds());
        assertEquals("Synopsis", shortDrama.getSynopsis());
        assertEquals(ItemType.SHORT_DRAMA, shortDrama.getItemType());
        assertNull(shortDrama.getSeriesInfo());
        assertNull(shortDrama.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedUniverse(){
        Universe universe = new Universe("Marvel");
        when(resolver.resolveUniverse("Marvel")).thenReturn(universe);
        ShortDrama shortDrama = mapper.toEntity(makeRequest(null,null,"Marvel"));
        assertSame(universe, shortDrama.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedSeriesAndPartNumber(){
        SeriesInfo series = new SeriesInfo("Boss Series");
        when(resolver.resolveSeries("Boss Series")).thenReturn(series);
        when(resolver.resolveUniverse(null)).thenReturn(null);

        ShortDrama shortDrama = mapper.toEntity(makeRequest("Boss Series", 1, null));
        assertSame(series, shortDrama.getSeriesInfo());
        assertEquals(1, shortDrama.getPartNumber());
    }

    @Test
    public void toResponse_shouldIncludeSeriesNameAndPartNumber(){
        ShortDrama drama = new ShortDrama();
        drama.setSeriesInfo(new SeriesInfo("Boss Series"));
        drama.setPartNumber(2);

        ShortDramaResponse response = mapper.toResponse(drama);
        assertEquals("Boss Series", response.seriesName());
        assertEquals(2, response.seriesPartNumber());
    }

    @Test
    public void toResponse_shouldReturnNullSeries_whenNoSeries(){
        ShortDrama drama = new ShortDrama();
        ShortDramaResponse response = mapper.toResponse(drama);
        assertNull(response.seriesName());
        assertNull(response.seriesPartNumber());
    }
}
