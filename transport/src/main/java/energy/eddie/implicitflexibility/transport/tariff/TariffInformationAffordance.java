package energy.eddie.implicitflexibility.transport.tariff;

import energy.eddie.implicitflexibility.interactions.tariff.TariffProviderRegistry;
import jakarta.annotation.Nullable;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.mediatype.Affordances;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import tools.jackson.databind.node.JsonNodeFactory;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class TariffInformationAffordance {
    private final TariffProviderRegistry registry;

    public TariffInformationAffordance(TariffProviderRegistry registry) {
        this.registry = registry;
    }

    public Link create(String countryCode) {
        var repository = registry.getTariffs(countryCode);
        var controllerLink = linkTo(methodOn(TariffController.class)
                                            .query(countryCode, JsonNodeFactory.instance.objectNode()))
                .withRel("tariff-information");
        var target = Link.of(controllerLink.getHref(), controllerLink.getRel());
        var queryTemplates = repository.getQueryTemplates();

        if (queryTemplates.isEmpty()) {
            return target;
        }

        var iterator = queryTemplates.iterator();
        var first = iterator.next();
        var affordance = Affordances.of(target)
                                    .afford(HttpMethod.POST)
                                    .withInput(first.queryType())
                                    .withName(first.name());

        while (iterator.hasNext()) {
            var template = iterator.next();
            affordance = affordance
                    .andAfford(HttpMethod.POST)
                    .withInput(template.queryType())
                    .withName(template.name());
        }

        return affordance.toLink();
    }

    public Link generateDiscoveryLink(String name, Class<?> link, @Nullable Class<?> input) {
        var affordance = Affordances.of(linkTo(link).slash(name).withRel(name))
                                    .afford(HttpMethod.POST);

        if (input != null) {
            affordance.withInput(input);
        }

        return affordance.withName(name).toLink();
    }
}
