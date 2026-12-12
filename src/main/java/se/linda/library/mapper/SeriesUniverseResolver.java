package se.linda.library.mapper;

import org.springframework.stereotype.Component;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.repository.SeriesInfoRepository;
import se.linda.library.repository.UniverseRepository;

@Component
public class SeriesUniverseResolver {
    private final SeriesInfoRepository seriesInfoRepository;
    private final UniverseRepository universeRepository;

    public SeriesUniverseResolver(SeriesInfoRepository seriesInfoRepository, UniverseRepository universeRepository) {
        this.seriesInfoRepository = seriesInfoRepository;
        this.universeRepository = universeRepository;
    }

    public SeriesInfo resolveSeries (String name){
        if(name == null || name.isBlank()){
            return null;
        }

        return seriesInfoRepository.findById(name).orElseGet(()-> seriesInfoRepository.save(new SeriesInfo(name)));
    }

    public Universe resolveUniverse (String name){
        if(name == null || name.isBlank()){
            return null;
        }
        return universeRepository.findById(name).orElseGet(()-> universeRepository.save(new Universe(name)));
    }
}
