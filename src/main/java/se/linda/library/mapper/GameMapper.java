package se.linda.library.mapper;

import org.springframework.stereotype.Component;
import se.linda.library.dto.request.GameRequest;
import se.linda.library.dto.response.GameResponse;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.model.entity.Game;
import se.linda.library.model.enums.ItemType;

@Component
public class GameMapper {

    private final SeriesUniverseResolver resolver;

    public  GameMapper(SeriesUniverseResolver resolver) {
        this.resolver = resolver;
    }

    public Game toEntity(GameRequest request) {
        SeriesInfo seriesInfo = resolver.resolveSeries(request.seriesName());

        Universe universe = resolver.resolveUniverse(request.universeName());

        Game game = new Game();
        game.setTitle(request.title());
        game.setGenre(request.genre());
        game.setLanguage(request.language());
        game.setSeriesInfo(seriesInfo);
        game.setPartNumber(request.seriesPartNumber());
        game.setCreator(request.creator());
        game.setItemType(ItemType.GAME);
        game.setUniverse(universe);
        game.setSynopsis(request.synopsis());

        return game;
    }

    public GameResponse toResponse(Game game) {
        String seriesName = game.getSeriesInfo()  != null
                ? game.getSeriesInfo().getSeriesName()
                : null;
        Integer seriesPartNumber = game.getPartNumber();

        String universe = game.getUniverse() != null
                ? game.getUniverse().getUniverseName()
                : null;

        return new GameResponse(game.getId(), game.getTitle(),
                game.getGenre(), game.getLanguage(),
                seriesName, seriesPartNumber, game.getCreator(), universe, game.getSynopsis());
    }
}
