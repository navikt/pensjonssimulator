package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.SimulerOffentligTjenestepensjonResult
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.TjenestepensjonClientPre2025
import org.springframework.stereotype.Service

@Service
class Pre2025TjenestepensjonService(private val client: TjenestepensjonClientPre2025) {
    fun simulerOffentligTjenestepensjon(
        spec: TjenestepensjonSimuleringPre2025Spec
    ): SimulerOffentligTjenestepensjonResult =
        client.getPrognose(spec)
}