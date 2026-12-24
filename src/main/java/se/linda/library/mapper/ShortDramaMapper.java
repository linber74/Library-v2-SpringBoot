package se.linda.library.mapper;

import org.springframework.stereotype.Component;
import se.linda.library.dto.request.ShortDramaRequest;
import se.linda.library.dto.response.ShortDramaResponse;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.ShortDrama;
import se.linda.library.model.enums.ItemType;

@Component
public class ShortDramaMapper {

    private final SeriesUniverseResolver resolver;

    public ShortDramaMapper(SeriesUniverseResolver resolver) {
        this.resolver = resolver;
    }

    public ShortDrama toEntity (ShortDramaRequest request) {
        SeriesInfo seriesInfo = resolver.resolveSeries(request.seriesName());
        Universe universe = resolver.resolveUniverse(request.universeName());

        ShortDrama shortDrama = new ShortDrama();
        shortDrama.setTitle(request.title());
        shortDrama.setLanguage(request.language());
        shortDrama.setTropeGenre(request.tropeGenre());
        shortDrama.setSeriesInfo(seriesInfo);
        shortDrama.setPartNumber(request.seriesPartNumber());
        shortDrama.setDurationSeconds(request.durationSeconds());
        shortDrama.setItemType(ItemType.SHORT_DRAMA);
        shortDrama.setUniverse(universe);
        shortDrama.setSynopsis(request.synopsis());

        return shortDrama;
    }

    public ShortDramaResponse toResponse (ShortDrama drama) {
        String seriesName = drama.getSeriesInfo() !=null ? drama.getSeriesInfo().getSeriesName() : null;
        Integer seriesPartNumber = drama.getPartNumber();

        String universe = drama.getUniverse() != null
                ? drama.getUniverse().getUniverseName()
                : null;

        return new ShortDramaResponse(
                drama.getId(),
                drama.getTitle(),
                drama.getLanguage(),
                drama.getTropeGenre(),
                seriesName,
                seriesPartNumber,
                drama.getDurationSeconds(),
                universe,
                drama.getSynopsis()
        );
    }
}
