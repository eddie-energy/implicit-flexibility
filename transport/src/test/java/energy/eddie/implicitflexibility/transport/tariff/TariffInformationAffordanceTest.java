package energy.eddie.implicitflexibility.transport.tariff;

import energy.eddie.implicitflexibility.interactions.tariff.TariffProviderRegistry;
import energy.eddie.implicitflexibility.interactions.tariff.TariffQueryExecutor;
import energy.eddie.implicitflexibility.interactions.tariff.TariffQueryTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TariffInformationAffordanceTest {

    @Mock
    private TariffProviderRegistry registry;

    @InjectMocks
    private TariffInformationAffordance affordance;

    @Test
    void testCreate() {
        // Given
        TariffQueryExecutor repository = mock(TariffQueryExecutor.class);
        var firstQueryTemplate = new TariffQueryTemplate("test-1", Object.class);
        var secondQueryTemplate = new TariffQueryTemplate("test-2", Object.class);

        when(registry.getTariffs("AT")).thenReturn(repository);
        when(repository.getQueryTemplates()).
                thenReturn(List.of(firstQueryTemplate, secondQueryTemplate));

        // When
        Link result = affordance.create("AT");

        // Then
        assertEquals("tariff-information", result.getRel().value());
        assertTrue(result.getHref().endsWith("/countries/AT/tariffs"));
        verify(registry).getTariffs("AT");
        verify(repository).getQueryTemplates();
    }

    @Test
    void testGenerateDiscoveryLink_nullInput() {
        // Given
        String name = "products";

        // When
        Link result = affordance.generateDiscoveryLink(name, Object.class, null);

        // Then
        assertEquals(name, result.getRel().value());
        assertTrue(result.getHref().endsWith("/products"));
    }
}