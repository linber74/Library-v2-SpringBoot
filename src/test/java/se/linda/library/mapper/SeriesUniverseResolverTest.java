package se.linda.library.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.linda.library.model.detail.SeriesInfo;
import se.linda.library.model.detail.Universe;
import se.linda.library.repository.SeriesInfoRepository;
import se.linda.library.repository.UniverseRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SeriesUniverseResolverTest {

    @Mock
    private SeriesInfoRepository seriesInfoRepository;

    @Mock
    private UniverseRepository universeRepository;

    @InjectMocks
    private SeriesUniverseResolver resolver;

    @Test
    public void resolveSeries_shouldCreate_whenSeriesDoesNotExist (){
        when(seriesInfoRepository.findById("Middle-earth")).thenReturn(Optional.empty());
        when(seriesInfoRepository.save(any(SeriesInfo.class))).thenAnswer(inv-> inv.getArgument(0));

        SeriesInfo serie = resolver.resolveSeries("Middle-earth");

        assertEquals("Middle-earth", serie.getSeriesName());
        verify(seriesInfoRepository).save(any(SeriesInfo.class));
    }

    @Test
    public void resolveSeries_shouldReuse_whenSeriesExists(){
        SeriesInfo existingSeriesInfo = new SeriesInfo("Middle-earth");
        when(seriesInfoRepository.findById("Middle-earth")).thenReturn(Optional.of(existingSeriesInfo));
        SeriesInfo serie = resolver.resolveSeries("Middle-earth");
        assertSame(existingSeriesInfo, serie);
        verify(seriesInfoRepository, never()).save(any(SeriesInfo.class));
    }

    @Test
    public void resolveSeries_shouldReturnNull_whenNameIsNullOrBlank(){
        assertNull(resolver.resolveSeries(null));
        assertNull(resolver.resolveSeries(""));
        assertNull(resolver.resolveSeries(" "));
        verifyNoInteractions(seriesInfoRepository);
    }

    @Test
    public void resolveUniverse_shouldCreate_whenUniverseDoesNotExist(){
        when(universeRepository.findById("Middle-earth")).thenReturn(Optional.empty());
        when(universeRepository.save(any(Universe.class))).thenAnswer(inv-> inv.getArgument(0));
        Universe uni = resolver.resolveUniverse("Middle-earth");
        assertEquals("Middle-earth", uni.getUniverseName());
        verify(universeRepository).save(any(Universe.class));
    }

    @Test
    public void resolveUniverse_shouldReuse_whenUniverseExists(){
        Universe existingUniverse = new Universe("Middle-earth");
        when(universeRepository.findById("Middle-earth")).thenReturn(Optional.of(existingUniverse));
        Universe uni = resolver.resolveUniverse("Middle-earth");
        assertSame(existingUniverse, uni);
        verify(universeRepository, never()).save(any(Universe.class));
    }

    @Test
    public void resolveUniverse_shouldReturnNull_whenNameIsNullOrBlank(){
        assertNull(resolver.resolveUniverse(null));
        assertNull(resolver.resolveUniverse(""));
        assertNull(resolver.resolveUniverse(" "));
        verifyNoInteractions(universeRepository);
    }
}
