package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.AudioStoryRequest;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.AudioStory;
import se.linda.library.model.enums.ItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AudioStoryMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    private AudioStoryMapper mapper;

    public AudioStoryRequest makeRequest(String universeName) {
        return new AudioStoryRequest("Title", "Svenska",
                List.of("Enemy to Lovers"), 120,
                universeName, "Synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeAudioStory() {
        when(resolver.resolveUniverse(null)).thenReturn(null);
        AudioStory story = mapper.toEntity(makeRequest(null));

        assertEquals("Title", story.getTitle());
        assertEquals("Svenska", story.getLanguage());
        assertEquals(List.of("Enemy to Lovers"), story.getTropeGenre());
        assertEquals(120, story.getDurationSeconds());
        assertEquals("Synopsis", story.getSynopsis());
        assertEquals(ItemType.AUDIO_STORY, story.getItemType());
    }

     @Test
     public void toEntity_shouldUseResolvedUniverse(){
         Universe universe = new Universe("Marvel");
         when(resolver.resolveUniverse("Marvel")).thenReturn(universe);
         AudioStory story = mapper.toEntity(makeRequest("Marvel"));
         assertSame(universe, story.getUniverse());
     }
}
