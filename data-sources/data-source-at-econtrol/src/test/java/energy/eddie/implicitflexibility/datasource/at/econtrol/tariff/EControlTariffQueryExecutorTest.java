package energy.eddie.implicitflexibility.datasource.at.econtrol.tariff;

import energy.eddie.datasource.at.econtrol.ProductsRating;
import energy.eddie.implicitflexibility.datasource.at.econtrol.EControlClient;
import energy.eddie.implicitflexibility.datasource.at.econtrol.EControlDataSource;
import energy.eddie.implicitflexibility.datasource.at.econtrol.query.EControlTariffQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EControlTariffQueryExecutorTest {

    @Mock
    private EControlClient client;

    @InjectMocks
    private EControlTariffQueryExecutor repository;

    @Test
    void testGetCountryCode() {
        // Given / When
        var result = repository.getCountryCode();

        // Then
        assertEquals(EControlDataSource.COUNTRY_CODE, result);
    }

    @Test
    void testGetQueryType() {
        // Given / When
        var result = repository.getQueryType();

        // Then
        assertEquals(EControlTariffQuery.class, result);
    }

    @Test
    void testExecuteProductInfoQuery() {
        // Given
        var query = mock(EControlTariffQuery.class);
        var expectedResult = mock(ProductsRating.class);

        // When
        when(client.getProductInfo(query)).thenReturn(expectedResult);
        Object result = repository.execute(query);

        // Then
        assertSame(expectedResult, result);
        verify(client).getProductInfo(query);
    }

    @Test
    void testGetDiscoveryLink() {
        // Given / When
        var result = repository.getDiscoveryLink();

        // Then
        assertEquals("discovery", result.getRel().value());
        assertEquals("/countries/AT/tariffs/discovery", result.getHref());
    }
}
