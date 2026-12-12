package se.linda.library.mapper;

import org.springframework.stereotype.Component;
import se.linda.library.dto.request.BookRequest;
import se.linda.library.dto.response.BookResponse;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.Book;
import se.linda.library.model.enums.ItemType;

@Component
public class BookMapper {

    private final SeriesUniverseResolver resolver;

    public BookMapper(SeriesUniverseResolver resolver) {
        this.resolver = resolver;
    }

    public Book toEntity (BookRequest request){
        SeriesInfo seriesInfo = resolver.resolveSeries(request.seriesName());

        Universe universe = resolver.resolveUniverse(request.universeName());

        Book book = new Book();
        book.setTitle(request.title());
        book.setGenre(request.genre());
        book.setLanguage(request.language());
        book.setSeriesInfo(seriesInfo);
        book.setPartNumber(request.seriesPartNumber());
        book.setAuthor(request.author());
        book.setBookFormat(request.bookFormat());
        book.setFanficType(request.fanficType());
        book.setFandom(request.fandom());
        book.setItemType(ItemType.BOOK);
        book.setUniverse(universe);
        book.setSynopsis(request.synopsis());

        return book;
    }

    public BookResponse toResponse (Book book){
        String seriesName = book.getSeriesInfo() != null
                ? book.getSeriesInfo().getSeriesName()
                :null;
        Integer seriesPartNumber = book.getPartNumber();

        String universe = book.getUniverse() != null
                ? book.getUniverse().getUniverseName()
                : null;

        return new BookResponse(book.getId(), book.getTitle(),
                book.getGenre(), book.getLanguage(), seriesName, seriesPartNumber, book.getAuthor(),
                book.getBookFormat(), book.getFanficType(), book.getFandom(), universe, book.getSynopsis());
    }

    public void updateEntity (Book book, BookRequest request){
        book.setTitle(request.title());
        book.setGenre(request.genre());
        book.setLanguage(request.language());
        book.setSeriesInfo(resolver.resolveSeries(request.seriesName()));
        book.setPartNumber(request.seriesPartNumber());
        book.setAuthor(request.author());
        book.setBookFormat(request.bookFormat());
        book.setFanficType(request.fanficType());
        book.setFandom(request.fandom());
        book.setUniverse(resolver.resolveUniverse(request.universeName()));
        book.setSynopsis(request.synopsis());
    }
}
