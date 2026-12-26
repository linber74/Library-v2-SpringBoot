package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.TVSeriesRequest;
import se.linda.library.dto.response.TVSeriesResponse;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.TVSeries;
import se.linda.library.model.enums.ItemType;
import se.linda.library.model.enums.MediaFormat;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TVSeriesMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    private TVSeriesMapper mapper;

    public TVSeriesRequest makeRequest(String universeName) {
        return new TVSeriesRequest( "Supernatural", List.of("Drama"), "English",
                "Eric Kripke", List.of("Jared Padalecki"),
                MediaFormat.DIGITAL, universeName, null, "En synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeTVSeries(){
        TVSeries series = mapper.toEntity(makeRequest(null));

        assertEquals("Supernatural", series.getTitle());
        assertEquals("Eric Kripke", series.getDirector());
        assertEquals(List.of("Jared Padalecki"), series.getActors());
        assertEquals(MediaFormat.DIGITAL, series.getMediaFormat());
        assertEquals(ItemType.TV_SERIES, series.getItemType());

        assertNull(series.getSeriesInfo());
        assertNull(series.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedUniverse(){
        Universe universe = new Universe("Universe");

        when(resolver.resolveUniverse("Universe")).thenReturn(universe);

        TVSeries series = mapper.toEntity(makeRequest( "Universe"));

        assertSame(universe, series.getUniverse());
    }

    @Test
    public void toEntity_shouldNotResolveSeries(){
        mapper.toEntity(makeRequest(null));
        verify(resolver, never()).resolveSeries(any());
    }

    @Test
    public void toResponse_shouldMapUniverseName(){
        TVSeries series = new TVSeries();
        series.setTitle("Supernatural");
        series.setUniverse(new Universe("Universe"));

        TVSeriesResponse response = mapper.toResponse(series);
        assertEquals("Supernatural", response.title());
        assertEquals("Universe", response.universeName());
    }
}
