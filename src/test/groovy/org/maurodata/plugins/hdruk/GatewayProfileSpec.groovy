package org.maurodata.plugins.hdruk

import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification

@MicronautTest
class GatewayProfileSpec extends Specification {

    @Inject
    GatewayProfile gatewayProfile

    def "Test profile "() {
        when:
        System.err.println(gatewayProfile.sections[0].sections[1].sections.label)

        then:
        gatewayProfile.sections.size() == 1 // HDRUK
        gatewayProfile.sections[0].sections.size() == 11
        gatewayProfile.sections[0].sections[1].sections.size() == 1 // dataCustodian

    }

}
