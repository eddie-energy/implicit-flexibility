package energy.eddie.implicitflexibility.datasource.at.econtrol;

import energy.eddie.datasource.at.econtrol.*;
import energy.eddie.implicitflexibility.datasource.at.econtrol.config.EControlProperties;
import energy.eddie.implicitflexibility.datasource.at.econtrol.query.*;
import energy.eddie.implicitflexibility.interactions.exception.DataSourceNotFoundException;
import energy.eddie.implicitflexibility.interactions.exception.DataSourceServerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.response.DefaultResponseCreator;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@ExtendWith(MockitoExtension.class)
class EControlClientTest {

    private static final String BASE_URL = "http://e-control.test";

    private MockRestServiceServer server;
    private EControlClient client;
    private EControlProperties properties;

    @Mock
    private ProductQueryMapper productQueryMapper;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        properties = new EControlProperties(true,
                                            URI.create(BASE_URL),
                                            "username",
                                            "password");
        client = new EControlClient(builder, properties, productQueryMapper);
    }

    @Test
    void testFindGridOperatorsWithAuthentication() {
        // Given
        GridOperatorQuery query = mock(GridOperatorQuery.class);
        doReturn("4040").when(query).zipCode();
        doReturn(EnergyType.POWER).when(query).energyType();

        server.expect(requestTo(BASE_URL + "/grid-operators?zipCode=4040&energyType=POWER"))
              .andExpect(method(HttpMethod.GET))
              .andExpect(header(
                      "Authorization",
                      "Basic " + Base64.getEncoder().encodeToString(
                              (properties.username() + ":" + properties.password())
                                      .getBytes(StandardCharsets.UTF_8)
                      )
              ))
              .andRespond(withJson("""
                                           [
                                               {
                                                   "id": 14951
                                               }
                                           ]
                                           """));

        // When
        List<GridOperator> result = client.findGridOperators(query);

        // Then
        assertEquals(1, result.size());
        assertEquals(14951, result.getFirst().getId());
        server.verify();
    }

    @Test
    void testFindBrands() {
        // Given
        BrandSearch query = mock(BrandSearch.class);

        server.expect(requestTo(BASE_URL + "/brands/search"))
              .andExpect(method(HttpMethod.POST))
              .andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE))
              .andRespond(withJson("""
                                           {
                                               "brands": []
                                           }
                                           """));

        // When
        BrandSearchResult result = client.findBrands(query);

        // Then
        assertEquals(List.of(), result.getBrandData());
        server.verify();
    }

    @Test
    void testFindPowerProducts() {
        // Given
        PowerProductQuery query = mock(PowerProductQuery.class);
        RatePowerProductsRequest request = mock(RatePowerProductsRequest.class);

        doReturn(123L).when(query).getBrandId();
        doReturn(false).when(query).getSmartMeter();
        doReturn(EnergyType.POWER).when(request).getEnergyType();
        doReturn(request).when(productQueryMapper).toRateProductsRequest(query);

        server.expect(requestTo(BASE_URL + "/brands/123/products/power/search?smartMeter=false"))
              .andExpect(method(HttpMethod.POST))
              .andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE))
              .andRespond(withJson("""
                                           {}
                                           """));

        // When
        CurrentProductData result = client.findProducts(query);

        // Then
        assertNotNull(result);
        verify(productQueryMapper).toRateProductsRequest(query);

        server.verify();
    }

    @Test
    void testFindGasProducts() {
        // Given
        GasProductQuery query = mock(GasProductQuery.class);
        RateGasProductsRequest request = mock(RateGasProductsRequest.class);

        doReturn(456L).when(query).getBrandId();
        doReturn(true).when(query).getSmartMeter();
        doReturn(EnergyType.GAS).when(request).getEnergyType();
        doReturn(request).when(productQueryMapper).toRateProductsRequest(query);

        server.expect(requestTo(BASE_URL + "/brands/456/products/gas/search?smartMeter=true"))
              .andExpect(method(HttpMethod.POST))
              .andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE))
              .andRespond(withJson("""
                                           {}
                                           """));

        // When
        client.findProducts(query);

        // Then
        verify(productQueryMapper).toRateProductsRequest(query);

        server.verify();
    }

    @Test
    void testGetProductInfo() throws IOException {
        // Given
        PowerProductQuery query = new PowerProductQuery();
        query.setEnergyType(EnergyType.POWER);

        getProductQueryMapping();

        String response = new String(
                Objects.requireNonNull(
                               getClass().getResourceAsStream(
                                       "/econtrol/EControl_productsrating.json"))
                       .readAllBytes(),
                StandardCharsets.UTF_8
        );

        server.expect(requestTo(BASE_URL + "/products/power/rate"))
              .andExpect(method(HttpMethod.POST))
              .andRespond(withSuccess(response, MediaType.APPLICATION_JSON));

        // When
        ProductsRating result = client.getProductInfo(query);

        // Then
        assertNotNull(result);
        assertEquals("LINZ NETZ GmbH", result.getGridOperatorName());
        assertEquals(1, result.getRatedProducts().size());
        assertEquals("nobile Local",
                     result.getRatedProducts().getFirst().getProductName());

        server.verify();
    }

    @Test
    void getProductInfo_NotFoundException() {
        // Given
        PowerProductQuery query = new PowerProductQuery();
        query.setEnergyType(EnergyType.POWER);
        getProductQueryMapping();
        server.expect(requestTo(BASE_URL + "/products/power/rate"))
              .andRespond(withStatus(NOT_FOUND));

        // When
        var exception = assertThrows(DataSourceNotFoundException.class,
                                     () -> client.getProductInfo(query));

        // Then
        assertEquals(EControlDataSource.DATA_SOURCE_ID, exception.getDataSourceId());
        assertTrue(Objects.requireNonNull(exception.getMessage()).contains("HTTP 404"));

        verify(productQueryMapper).toRateProductsRequest(any(EControlTariffQuery.class));
        server.verify();
    }

    @Test
    void getProductInfo_ServerError() {
        // Given
        PowerProductQuery query = new PowerProductQuery();
        query.setEnergyType(EnergyType.POWER);
        getProductQueryMapping();
        server.expect(requestTo(BASE_URL + "/products/power/rate"))
              .andRespond(withServerError());

        // When
        var exception = assertThrows(DataSourceServerException.class,
                                     () -> client.getProductInfo(query));

        // Then
        assertEquals(EControlDataSource.DATA_SOURCE_ID, exception.getDataSourceId());
        assertTrue(Objects.requireNonNull(exception.getMessage()).contains("HTTP 500"));

        server.verify();
    }

    private static DefaultResponseCreator withJson(String json) {
        return withSuccess(json, MediaType.APPLICATION_JSON);
    }

    private void getProductQueryMapping() {
        var request = new RateProductsRequest();
        doReturn(request)
                .when(productQueryMapper)
                .toRateProductsRequest(any(EControlTariffQuery.class));
    }
}
