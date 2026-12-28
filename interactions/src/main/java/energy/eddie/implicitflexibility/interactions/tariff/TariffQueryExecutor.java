package energy.eddie.implicitflexibility.interactions.tariff;

import java.util.List;

public interface TariffQueryExecutor {
    String getCountryCode();

    Class<?> getQueryType();

    default List<TariffQueryTemplate> getQueryTemplates() {
        return List.of(new TariffQueryTemplate("query", getQueryType()));
    }

    Object execute(Object query);
}
