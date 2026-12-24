package se.linda.library.mapper;

import org.springframework.stereotype.Component;
import se.linda.library.dto.request.AudioStoryRequest;
import se.linda.library.dto.response.AudioStoryResponse;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.AudioStory;
import se.linda.library.model.enums.ItemType;

@Component
public class AudioStoryMapper {

    private final SeriesUniverseResolver resolver;

    public AudioStoryMapper(SeriesUniverseResolver resolver){
        this.resolver = resolver;
    }

    public AudioStory toEntity (AudioStoryRequest request) {
        SeriesInfo seriesInfo = resolver.resolveSeries(request.seriesName());
        Universe universe = resolver.resolveUniverse(request.universeName());

        AudioStory audioStory = new AudioStory();
        audioStory.setTitle(request.title());
        audioStory.setLanguage(request.language());
        audioStory.setTropeGenre(request.tropeGenre());
        audioStory.setSeriesInfo(seriesInfo);
        audioStory.setPartNumber(request.seriesPartNumber());
        audioStory.setDurationSeconds(request.durationSeconds());
        audioStory.setItemType(ItemType.AUDIO_STORY);
        audioStory.setUniverse(universe);
        audioStory.setSynopsis(request.synopsis());

        return audioStory;
    }

    public AudioStoryResponse toResponse (AudioStory story) {
        String seriesName = story.getSeriesInfo() != null ? story.getSeriesInfo().getSeriesName() : null;
        Integer seriesPartNumber = story.getPartNumber();
        String universe = story.getUniverse() != null
                ? story.getUniverse().getUniverseName()
                : null;

        return new AudioStoryResponse(
                story.getId(),
                story.getTitle(),
                story.getLanguage(),
                story.getTropeGenre(),
                seriesName,
                seriesPartNumber,
                story.getDurationSeconds(),
                universe,
                story.getSynopsis()
        );
    }
}
