package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.FilmRequest;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.Film;
import se.linda.library.model.enums.ItemType;
import se.linda.library.model.enums.MediaFormat;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FilmMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    private FilmMapper filmMapper;

    public FilmRequest makeRequest(String seriesName, String universe) {
        return new FilmRequest("Fellowship of The Ring", List.of("Fantasy"), "English",
                seriesName, 1, "Peter Jackson", List.of("Elijah Wood"),
                MediaFormat.DIGITAL, universe, null, "En synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeFilm(){
        FilmRequest request = makeRequest(null, null);
        Film film = filmMapper.toEntity(request);

        assertEquals("Fellowship of The Ring", film.getTitle());
        assertEquals("Peter Jackson", film.getDirector());
        assertEquals(List.of("Elijah Wood"), film.getActors());
        assertEquals(MediaFormat.DIGITAL, film.getMediaFormat());
        assertEquals(ItemType.FILM, film.getItemType());
        assertNull( film.getSeriesInfo());
        assertNull(film.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedSeriesAndUniverse(){
        SeriesInfo serie = new SeriesInfo("Lord of the Rings");
        Universe universe = new Universe("Middle-earth");
        when(resolver.resolveSeries("Lord of the Rings")).thenReturn(serie);
        when(resolver.resolveUniverse("Middle-earth")).thenReturn(universe);

        Film film = filmMapper.toEntity(makeRequest("Lord of the Rings", "Middle-earth"));

        assertSame(serie, film.getSeriesInfo());
        assertSame(universe, film.getUniverse());
    }
}
