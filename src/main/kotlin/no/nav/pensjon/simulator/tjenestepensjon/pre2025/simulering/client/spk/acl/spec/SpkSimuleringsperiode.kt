package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Simuleringsperiode
import java.time.LocalDate

data class SpkSimuleringsperiode(
    val datoFom: LocalDate,
    val folketrygdUttaksgrad: Int,
    val stillingsprosentOffentlig: Int,
    val simulerAFPOffentligEtterfulgtAvAlder: Boolean
) {
    companion object {
        fun transferable(spec: Simuleringsperiode) =
            SpkSimuleringsperiode(
                datoFom = spec.fom,
                folketrygdUttaksgrad = spec.folketrygdUttaksgrad,
                stillingsprosentOffentlig = spec.stillingsprosentOffentlig,
                simulerAFPOffentligEtterfulgtAvAlder = spec.simulerAFPOffentligEtterfulgtAvAlder
            )

    }
}