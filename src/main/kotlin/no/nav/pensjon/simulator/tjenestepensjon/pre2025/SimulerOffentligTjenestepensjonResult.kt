package no.nav.pensjon.simulator.tjenestepensjon.pre2025

import no.nav.pensjon.simulator.validity.Problem

data class SimulerOffentligTjenestepensjonResult(
    val tpnr: String,
    val navnOrdning: String,
    val inkluderteOrdningerListe: List<String> = emptyList(),
    val leverandorUrl: String? = null,
    val utbetalingsperiodeListe: List<Utbetalingsperiode> = emptyList(),
    val brukerErIkkeMedlemAvTPOrdning: Boolean = false,
    val brukerErMedlemAvTPOrdningSomIkkeStoettes: Boolean = false,
    val feilkode: Feilkode? = null,
    val relevanteTpOrdninger: List<String> = emptyList(),
    val problem: Problem? = null
) {
    companion object {
        fun ikkeMedlem() =
            SimulerOffentligTjenestepensjonResult(
                tpnr = "",
                navnOrdning = "",
                inkluderteOrdningerListe = emptyList(),
                brukerErIkkeMedlemAvTPOrdning = true
            )

        fun tpOrdningStoettesIkke(relevanteTpOrdninger: List<String> = emptyList()) =
            SimulerOffentligTjenestepensjonResult(
                tpnr = "",
                navnOrdning = "",
                inkluderteOrdningerListe = emptyList(),
                brukerErMedlemAvTPOrdningSomIkkeStoettes = true,
                relevanteTpOrdninger = relevanteTpOrdninger
            )

        fun problemresultat(problem: Problem) =
            SimulerOffentligTjenestepensjonResult(tpnr = "", navnOrdning = "", problem = problem)
    }
}