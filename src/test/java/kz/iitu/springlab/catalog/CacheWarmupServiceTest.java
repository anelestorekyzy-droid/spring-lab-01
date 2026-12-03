
package kz.iitu.springlab.catalog;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;

import static org.mockito.Mockito.*;

class CacheWarmupServiceTest {

    @Test
    void shouldWarmUpAllQueries() {

        CatalogueService catalogueService =
                mock(CatalogueService.class);

        when(catalogueService.search(anyString()))
                .thenReturn(List.of());

        CacheWarmupService service =
                new CacheWarmupService(catalogueService);

        service.warmUpCache();

        InOrder order = inOrder(catalogueService);

        order.verify(catalogueService).search("Java");
        order.verify(catalogueService).search("Spring");
        order.verify(catalogueService).search("Clean");

        verifyNoMoreInteractions(catalogueService);
    }

    @Test
    void shouldWarmUpCacheRepeatedly() {

        CatalogueService catalogueService =
                mock(CatalogueService.class);

        when(catalogueService.search(anyString()))
                .thenReturn(List.of());

        CacheWarmupService service =
                new CacheWarmupService(catalogueService);

        service.warmUpCache();
        service.warmUpCache();

        verify(catalogueService, times(2)).search("Java");
        verify(catalogueService, times(2)).search("Spring");
        verify(catalogueService, times(2)).search("Clean");
    }
}
