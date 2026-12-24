package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.dto.request.AudioStoryRequest;
import se.linda.library.dto.response.AudioStoryResponse;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.AudioStory;
import se.linda.library.model.enums.ItemType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AudioStoryMapperTest {

    @Mock
    private SeriesUniverseResolver resolver;

    @InjectMocks
    private AudioStoryMapper mapper;

    public AudioStoryRequest makeRequest(String seriesName, Integer partNumber, String universeName) {
        return new AudioStoryRequest("Title", "Svenska",
                List.of("Enemy to Lovers"), seriesName, partNumber, 120,
                universeName, "Synopsis");
    }

    @Test
    public void toEntity_shouldCopyFieldsAndSetItemTypeAudioStory() {
        AudioStory story = mapper.toEntity(makeRequest(null, null, null));

        assertEquals("Title", story.getTitle());
        assertEquals("Svenska", story.getLanguage());
        assertEquals(List.of("Enemy to Lovers"), story.getTropeGenre());
        assertEquals(120, story.getDurationSeconds());
        assertEquals("Synopsis", story.getSynopsis());
        assertEquals(ItemType.AUDIO_STORY, story.getItemType());
        assertNull(story.getSeriesInfo());
        assertNull(story.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedUniverse() {
        Universe universe = new Universe("Marvel");
        when(resolver.resolveUniverse("Marvel")).thenReturn(universe);
        AudioStory story = mapper.toEntity(makeRequest(null, null, "Marvel"));
        assertSame(universe, story.getUniverse());
    }

    @Test
    public void toEntity_shouldUseResolvedSeriesAndPartNumber() {
        SeriesInfo seriesInfo = new SeriesInfo("Boss Series");
        when(resolver.resolveSeries("Boss Series")).thenReturn(seriesInfo);
        AudioStory story = mapper.toEntity(makeRequest("Boss Series", 1, null));
        assertSame(seriesInfo, story.getSeriesInfo());
        assertEquals(1, story.getPartNumber());
    }

    @Test
    public void toResponse_shouldIncludeSeriesNameAndPartNumber() {
        AudioStory story = new AudioStory();
        story.setSeriesInfo(new SeriesInfo("Boss Series"));
        story.setPartNumber(2);

        AudioStoryResponse response = mapper.toResponse(story);
        assertEquals("Boss Series", response.seriesName());
        assertEquals(2, response.seriesPartNumber());
    }

    @Test
    public void toResponse_shouldReturnNullSeries_whenNoSeries() {
        AudioStory story = new AudioStory();
        AudioStoryResponse response = mapper.toResponse(story);
        assertNull(response.seriesName());
        assertNull(response.seriesPartNumber());
    }
}
