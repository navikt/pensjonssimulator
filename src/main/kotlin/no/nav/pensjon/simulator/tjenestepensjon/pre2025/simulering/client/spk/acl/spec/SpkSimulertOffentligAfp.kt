package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.SimulertOffentligAfp

data class SpkSimulertOffentligAfp(
    val simulertAFPOffentligBrutto: Int,
    val tpi: Int
) {
    companion object {
        fun transferable(spec: SimulertOffentligAfp) =
            SpkSimulertOffentligAfp(
                simulertAFPOffentligBrutto = spec.brutto,
                tpi = spec.tidligerePensjonsgivendeInntekt
            )
    }
}