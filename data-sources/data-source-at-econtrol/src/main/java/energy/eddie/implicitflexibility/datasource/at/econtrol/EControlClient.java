package energy.eddie.implicitflexibility.datasource.at.econtrol;

import energy.eddie.datasource.at.econtrol.*;
import energy.eddie.implicitflexibility.datasource.at.econtrol.config.EControlProperties;
import energy.eddie.implicitflexibility.datasource.at.econtrol.query.EControlTariffQuery;
import energy.eddie.implicitflexibility.datasource.at.econtrol.query.GridOperatorQuery;
import energy.eddie.implicitflexibility.datasource.at.econtrol.query.ProductQuery;
import energy.eddie.implicitflexibility.datasource.at.econtrol.query.ProductQueryMapper;
import energy.eddie.implicitflexibility.interactions.exception.DataSourceResponseErrorHandler;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class EControlClient {

    private final RestClient restClient;
    private final ProductQueryMapper productQueryMapper;

    public EControlClient(
            RestClient.Builder restClientBuilder,
            EControlProperties properties,
            ProductQueryMapper productQueryMapper
    ) {
        this.restClient = restClientBuilder.baseUrl(properties.baseUrl().toString())
                                           .defaultHeaders(headers -> headers.setBasicAuth(
                                                   properties.username(), properties.password()))
                                           .defaultStatusHandler(
                                                   new DataSourceResponseErrorHandler(EControlDataSource.DATA_SOURCE_ID))
                                           .build();
        this.productQueryMapper = productQueryMapper;
    }

    public List<GridOperator> findGridOperators(GridOperatorQuery query) {
        return restClient.get()
                         .uri(uriBuilder -> uriBuilder
                                 .path("/grid-operators")
                                 .queryParam("zipCode",
                                             query.zipCode())
                                 .queryParam("energyType",
                                             query.energyType())
                                 .build())
                         .retrieve()
                         .requiredBody(new ParameterizedTypeReference<>() {
                         });
    }

    public BrandSearchResult findBrands(BrandSearch query) {
        return restClient.post()
                         .uri("/brands/search")
                         .body(query)
                         .retrieve()
                         .requiredBody(new ParameterizedTypeReference<>() {
                         });
    }

    public CurrentProductData findProducts(ProductQuery query) {
        RateProductsRequest requestPayload = productQueryMapper.toRateProductsRequest(query);
        Map<String, Object> uriVariables = Map.of(
                "brandId", query.getBrandId(),
                "energyType", requestPayload.getEnergyType().name().toLowerCase(Locale.ROOT),
                "smartMeter", query.getSmartMeter());

        return restClient.post()
                         .uri("/brands/{brandId}/products/{energyType}/search?smartMeter={smartMeter}",
                              uriVariables)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(requestPayload)
                         .retrieve()
                         .requiredBody(new ParameterizedTypeReference<>() {
                         });
    }

    public ProductsRating getProductInfo(EControlTariffQuery query) {
        var energyType = query.getEnergyType().name().toLowerCase(Locale.ROOT);
        return restClient.post()
                         .uri("/products/{energyType}/rate", energyType)
                         .body(productQueryMapper.toRateProductsRequest(query))
                         .retrieve()
                         .requiredBody(ProductsRating.class);
    }
}
