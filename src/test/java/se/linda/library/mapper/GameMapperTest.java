package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.GameRequest;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.Game;
import se.linda.library.model.enums.ItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GameMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    private GameMapper gameMapper;

    public GameRequest makeRequest(String serieName, String universeName) {
        return new GameRequest("Skyrim", List.of("RPG"), "English",
                serieName, 5, "Bethesda", universeName, "Synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeGame(){
        Game game = gameMapper.toEntity(makeRequest(null, null));
        assertEquals("Skyrim", game.getTitle());
        assertEquals("Bethesda", game.getCreator());
        assertEquals("English", game.getLanguage());
        assertEquals(5, game.getPartNumber());

        assertEquals(ItemType.GAME, game.getItemType());

        assertNull(game.getSeriesInfo());
        assertNull(game.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedSeriesAndUniverse(){
        SeriesInfo serie = new SeriesInfo("The Elder Scrolls");
        Universe universe = new Universe("Tamriel");

        when(resolver.resolveSeries("The Elder Scrolls")).thenReturn(serie);
        when(resolver.resolveUniverse("Tamriel")).thenReturn(universe);
        Game game = gameMapper.toEntity(makeRequest("The Elder Scrolls", "Tamriel"));

        assertSame(serie, game.getSeriesInfo());
        assertSame(universe, game.getUniverse());
    }
}
