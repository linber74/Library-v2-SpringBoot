package se.linda.library.mapper;

import se.linda.library.model.entity.LibraryItem;

public final class ItemMapping  {

    private ItemMapping() {}

    public static String seriesNameOf(LibraryItem item) {

        return item.getSeriesInfo() !=null
                ? item.getSeriesInfo().getSeriesName()
                : null;
    }

    public static String universeNameOf(LibraryItem item) {
        return item.getUniverse() !=null
                ? item.getUniverse().getUniverseName()
                : null;
    }
}
