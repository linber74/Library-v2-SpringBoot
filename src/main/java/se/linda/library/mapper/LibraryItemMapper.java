package se.linda.library.mapper;

import org.springframework.stereotype.Component;
import se.linda.library.dto.response.LibraryItemResponse;
import se.linda.library.model.entity.LibraryItem;

@Component
public class LibraryItemMapper {
    public LibraryItemResponse toResponse(LibraryItem item) {
        String seriesName = ItemMapping.seriesNameOf(item);
        Integer seriesPartNumber = item.getPartNumber();

        String universe = ItemMapping.universeNameOf(item);

        return new LibraryItemResponse(item.getId(), item.getItemType(), item.getTitle(),
                item.getGenre(), item.getLanguage(), seriesName, seriesPartNumber, universe, item.getSynopsis());
    }
}
