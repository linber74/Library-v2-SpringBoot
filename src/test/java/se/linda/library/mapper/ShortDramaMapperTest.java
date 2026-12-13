package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.ShortDramaRequest;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.ShortDrama;
import se.linda.library.model.enums.ItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ShortDramaMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    ShortDramaMapper mapper;

    public ShortDramaRequest makeRequest(String universeName) {
        return new ShortDramaRequest("Title", "Svenska",
                List.of("Enemy to Lovers"), 120,
                universeName, "Synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeShortDrama(){
        when(resolver.resolveUniverse(null)).thenReturn(null);
        ShortDrama shortDrama = mapper.toEntity(makeRequest(null));

        assertEquals("Title", shortDrama.getTitle());
        assertEquals("Svenska", shortDrama.getLanguage());
        assertEquals(List.of("Enemy to Lovers"), shortDrama.getTropeGenre());
        assertEquals(120, shortDrama.getDurationSeconds());
        assertEquals("Synopsis", shortDrama.getSynopsis());
        assertEquals(ItemType.SHORT_DRAMA, shortDrama.getItemType());
    }

    @Test
    public void toEntity_shouldUseResolvedUniverse(){
        Universe universe = new Universe("Marvel");
        when(resolver.resolveUniverse("Marvel")).thenReturn(universe);
        ShortDrama shortDrama = mapper.toEntity(makeRequest("Marvel"));
        assertSame(universe, shortDrama.getUniverse());
    }
}
