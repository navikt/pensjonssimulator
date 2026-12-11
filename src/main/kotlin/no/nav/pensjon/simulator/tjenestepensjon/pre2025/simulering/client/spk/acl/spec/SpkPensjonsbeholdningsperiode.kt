package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Pensjonsbeholdningsperiode
import java.time.LocalDate

data class SpkPensjonsbeholdningsperiode(
    val datoFom: LocalDate,
    val pensjonsbeholdning: Int,
    val garantipensjonsbeholdning: Int = 0,
    val garantitilleggsbeholdning: Int = 0
) {
    companion object {
        fun transferable(spec: Pensjonsbeholdningsperiode) =
            SpkPensjonsbeholdningsperiode(
                datoFom = spec.fom,
                pensjonsbeholdning = spec.pensjonsbeholdning?.toInt() ?: 0,
                garantipensjonsbeholdning = spec.garantipensjonsbeholdning?.toInt() ?: 0,
                garantitilleggsbeholdning = spec.garantitilleggsbeholdning?.toInt() ?: 0
            )
    }
}