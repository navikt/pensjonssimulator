package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.result

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Utbetalingsperiode
import java.time.LocalDate

data class SpkUtbetalingsperiode(
    val uttaksgrad: Int,
    val arligUtbetaling: Double,
    val datoFom: LocalDate,
    val datoTom: LocalDate? = null,
    val ytelsekode: String
) {
    fun internalValue() =
        Utbetalingsperiode(
            uttaksgrad = uttaksgrad,
            aarligUtbetaling = arligUtbetaling,
            fom = datoFom,
            tom = datoTom,
            ytelsestype = SpkYtelsestype.internalValue(externalValue = ytelsekode)
        )
}