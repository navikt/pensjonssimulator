package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.result

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.SimulerOffentligTjenestepensjonResult

data class SpkPrognoseResult(
    val tpnr: String,
    val navnOrdning: String,
    val inkluderteOrdningerListe: List<String> = emptyList(),
    val leverandorUrl: String? = null,
    val utbetalingsperiodeListe: List<SpkUtbetalingsperiode?> = emptyList(),
    var brukerErIkkeMedlemAvTPOrdning: Boolean = false,
    var brukerErMedlemAvTPOrdningSomIkkeStoettes: Boolean = false
) {
    fun internalValue() =
        SimulerOffentligTjenestepensjonResult(
            tpnr = tpnr,
            navnOrdning = navnOrdning,
            inkluderteOrdningerListe = inkluderteOrdningerListe,
            leverandorUrl = leverandorUrl,
            utbetalingsperiodeListe = utbetalingsperiodeListe.filterNotNull().map { it.internalValue() },
            brukerErIkkeMedlemAvTPOrdning = brukerErIkkeMedlemAvTPOrdning,
            brukerErMedlemAvTPOrdningSomIkkeStoettes = brukerErMedlemAvTPOrdningSomIkkeStoettes
        )
}