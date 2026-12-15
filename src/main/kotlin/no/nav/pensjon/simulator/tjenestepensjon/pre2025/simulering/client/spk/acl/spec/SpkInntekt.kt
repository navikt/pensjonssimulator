package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Inntekt
import java.time.LocalDate

data class SpkInntekt(
    val datoFom: LocalDate,
    val inntekt: Double
) {
    companion object {
        fun transferable(inntekt: Inntekt) =
            SpkInntekt(
                datoFom = inntekt.fom,
                inntekt = inntekt.beloep
            )
    }
}