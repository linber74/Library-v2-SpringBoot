package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.TVSeriesRequest;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.TVSeries;
import se.linda.library.model.enums.ItemType;
import se.linda.library.model.enums.MediaFormat;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TVSeriesMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    private TVSeriesMapper mapper;

    public TVSeriesRequest makeRequest(String seriesName, String universeName) {
        return new TVSeriesRequest( "Supernatural", List.of("Drama"), "English",
                seriesName, 1, "Eric Kripke", List.of("Jared Padalecki"),
                MediaFormat.DIGITAL, universeName, null, "En synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeTVSeries(){
        TVSeries series = mapper.toEntity(makeRequest(null, null));

        assertEquals("Supernatural", series.getTitle());
        assertEquals("Eric Kripke", series.getDirector());
        assertEquals(List.of("Jared Padalecki"), series.getActors());
        assertEquals(MediaFormat.DIGITAL, series.getMediaFormat());
        assertEquals(ItemType.TV_SERIES, series.getItemType());

        assertNull(series.getSeriesInfo());
        assertNull(series.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedSeriesAndUniverse(){
        SeriesInfo serie = new SeriesInfo("Serie");
        Universe universe = new Universe("Universe");

        when(resolver.resolveSeries("Serie")).thenReturn(serie);
        when(resolver.resolveUniverse("Universe")).thenReturn(universe);

        TVSeries series = mapper.toEntity(makeRequest("Serie", "Universe"));

        assertSame(serie, series.getSeriesInfo());
        assertSame(universe, series.getUniverse());
    }
}
