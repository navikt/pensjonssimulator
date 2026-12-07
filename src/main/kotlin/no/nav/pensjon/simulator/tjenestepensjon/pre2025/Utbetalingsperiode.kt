package no.nav.pensjon.simulator.tjenestepensjon.pre2025

import java.time.LocalDate

data class Utbetalingsperiode(
    val uttaksgrad: Int,
    val aarligUtbetaling: Double,
    val fom: LocalDate,
    val tom: LocalDate?,
    val ytelsestype: Ytelsestype?
)