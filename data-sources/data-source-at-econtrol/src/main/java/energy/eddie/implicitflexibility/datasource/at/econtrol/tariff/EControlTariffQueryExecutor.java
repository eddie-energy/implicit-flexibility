package energy.eddie.implicitflexibility.datasource.at.econtrol.tariff;

import energy.eddie.datasource.at.econtrol.RateGasProductsRequest;
import energy.eddie.datasource.at.econtrol.RatePowerProductsRequest;
import energy.eddie.implicitflexibility.datasource.at.econtrol.EControlClient;
import energy.eddie.implicitflexibility.datasource.at.econtrol.EControlDataSource;
import energy.eddie.implicitflexibility.datasource.at.econtrol.query.EControlTariffQuery;
import energy.eddie.implicitflexibility.interactions.tariff.TariffQueryExecutor;
import energy.eddie.implicitflexibility.interactions.tariff.TariffQueryTemplate;
import energy.eddie.implicitflexibility.transport.tariff.TariffDiscovery;
import org.springframework.hateoas.Link;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class EControlTariffQueryExecutor implements TariffQueryExecutor, TariffDiscovery {

    private final EControlClient client;

    public EControlTariffQueryExecutor(EControlClient client) {
        this.client = client;
    }

    @Override
    public String getCountryCode() {
        return EControlDataSource.COUNTRY_CODE;
    }

    @Override
    public Class<?> getQueryType() {
        return EControlTariffQuery.class;
    }

    @Override
    public List<TariffQueryTemplate> getQueryTemplates() {
        return List.of(
                new TariffQueryTemplate("power", RatePowerProductsRequest.class),
                new TariffQueryTemplate("gas", RateGasProductsRequest.class)
        );
    }

    @Override
    public Object execute(Object query) {
        EControlTariffQuery eControlQuery = (EControlTariffQuery) query;
        return client.getProductInfo(eControlQuery);
    }

    @Override
    public Link getDiscoveryLink() {
        return linkTo(methodOn(EControlTariffController.class)
                              .discovery())
                .withRel("discovery");
    }
}
