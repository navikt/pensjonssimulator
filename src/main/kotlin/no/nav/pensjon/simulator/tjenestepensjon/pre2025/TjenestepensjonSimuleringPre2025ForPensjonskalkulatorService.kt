package no.nav.pensjon.simulator.tjenestepensjon.pre2025

import mu.KotlinLogging
import no.nav.pensjon.simulator.alder.Alder
import no.nav.pensjon.simulator.tech.env.EnvironmentUtil
import no.nav.pensjon.simulator.tech.toggle.FeatureToggleService
import no.nav.pensjon.simulator.tech.toggle.FeatureToggleService.Companion.PEK_1490_TP_FOER_1963
import no.nav.pensjon.simulator.tjenestepensjon.TjenestepensjonException
import no.nav.pensjon.simulator.tjenestepensjon.Tjenestepensjonsforhold
import no.nav.pensjon.simulator.tjenestepensjon.forhold.client.TjenestepensjonsforholdClient
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.SimulerOffentligTjenestepensjonResult.Companion.ikkeMedlem
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.SimulerOffentligTjenestepensjonResult.Companion.tpOrdningStoettesIkke
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Pre2025TjenestepensjonService
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.TjenestepensjonSimuleringPre2025Spec
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.Month

/**
 * Service for V3 in TjenestepensjonPre2025Controller.
 */
@Component
class TjenestepensjonSimuleringPre2025ForPensjonskalkulatorService(
    private val forholdClient: TjenestepensjonsforholdClient,
    private val simuleringService: Pre2025TjenestepensjonService,
    private val featureToggleService: FeatureToggleService
) {
    private val log = KotlinLogging.logger { }

    fun simuler(spec: TjenestepensjonSimuleringPre2025Spec): SimulerOffentligTjenestepensjonResult {
        val forholdListe: List<Tjenestepensjonsforhold> =
            forholdClient.findAlleTpForhold(spec.pid)
                .filter { forholdClient.findTssId(tpNr = it.tpNr) != null }

        return when {
            forholdListe.isEmpty() -> ikkeMedlem()
            forholdListe.any { it.tpNr == TP_NUMMER } -> simulerTjenestepensjon(spec)
            else -> tpOrdningStoettesIkke(relevanteTpOrdninger = forholdListe.map { it.navn })
                .also { log.warn { "No supported TP-Ordning found" } }
        }
    }

    private fun simulerTjenestepensjon(
        spec: TjenestepensjonSimuleringPre2025Spec
    ): SimulerOffentligTjenestepensjonResult {
        if (EnvironmentUtil.isDevelopment() && featureToggleService.isEnabled(PEK_1490_TP_FOER_1963)) {
            if (spec.pid.value == "19456138058") throw MOCK_SPK_EXCEPTION1
            if (spec.pid.value == "13426143482") throw MOCK_SPK_EXCEPTION2
            if (spec.pid.value == "26456120872") throw MOCK_SPK_EXCEPTION3
            if (spec.pid.value == "25476113736") return MOCK_SPK_RESULT
        }

        return try {
            simuleringService.simulerOffentligTjenestepensjon(
                spec.medSisteTjenestepensjonsordningsNummer(TP_NUMMER)
            )
        } catch (e: TjenestepensjonException) {
            log.warn(e) { "Feilmelding i respons fra $TP_ORDNING_NAVN: ${e.message}" }

            SimulerOffentligTjenestepensjonResult(
                tpnr = TP_NUMMER,
                navnOrdning = TP_ORDNING_NAVN,
                utbetalingsperiodeListe = e.resultat.utbetalingsperiodeListe,
                feilkode = e.resultat.feilkode
            )
        }
    }

    private companion object {

        private const val TP_NUMMER = "3010"
        private const val TP_ORDNING_NAVN = "SPK"

        private val MOCK_SPK_EXCEPTION1 = TjenestepensjonException(
            message = "prognosekall til SPK feilet",
            resultat = TjenestepensjonSimuleringsresultatVedFeil(
                utbetalingsperiodeListe = emptyList(),
                feilkode = Feilkode.OPPFYLLER_IKKE_INNGANGSVILKAAR
            )
        )

        private val MOCK_SPK_EXCEPTION2 = TjenestepensjonException(
            message = "prognosekall til SPK feilet",
            resultat = TjenestepensjonSimuleringsresultatVedFeil(
                utbetalingsperiodeListe = emptyList(),
                feilkode = Feilkode.TEKNISK_FEIL
            )
        )

        private val MOCK_SPK_EXCEPTION3 = TjenestepensjonException(
            message = "prognosekall til SPK feilet",
            resultat = TjenestepensjonSimuleringsresultatVedFeil(
                utbetalingsperiodeListe = listOf(
                    Utbetalingsperiode(
                        fom = LocalDate.of(2030, Month.FEBRUARY, 1),
                        tom = LocalDate.of(2032, Month.FEBRUARY, 1),
                        uttaksgrad = 100,
                        aarligUtbetaling = 0.0,
                        ytelsestype = Ytelsestype.AVTALEFESTET_PENSJON
                    ),
                    Utbetalingsperiode(
                        fom = LocalDate.of(2032, Month.FEBRUARY, 1),
                        tom = null,
                        uttaksgrad = 100,
                        aarligUtbetaling = 0.0,
                        ytelsestype = Ytelsestype.ALDERSPENSJON
                    )
                ),
                feilkode = Feilkode.BEREGNING_GIR_NULL_UTBETALING
            )
        )

        private val MOCK_SPK_RESULT = SimulerOffentligTjenestepensjonResult(
            tpnr = "3010",
            navnOrdning = "Statens pensjonskasse",
            inkluderteOrdningerListe = listOf("Statens pensjonskasse"),
            leverandorUrl = "spk.no",
            utbetalingsperiodeListe = listOf(
                Utbetalingsperiode(
                    uttaksgrad = 2,
                    aarligUtbetaling = 6979.0,
                    fom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(64, 5)),
                    tom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(65, 0)),
                    ytelsestype = Ytelsestype.AVTALEFESTET_PENSJON
                ),
                Utbetalingsperiode(
                    uttaksgrad = 2,
                    aarligUtbetaling = 540000.0,
                    fom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(65, 0)),
                    tom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(67, 0)),
                    ytelsestype = Ytelsestype.AVTALEFESTET_PENSJON
                ),
                Utbetalingsperiode(
                    uttaksgrad = 100,
                    aarligUtbetaling = 173376.0,
                    fom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(67, 0)),
                    tom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(67, 5)),
                    ytelsestype = Ytelsestype.ALDERSPENSJON
                ),
                Utbetalingsperiode(
                    uttaksgrad = 100,
                    aarligUtbetaling = 167244.0,
                    fom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(67, 5)),
                    tom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(68, 5)),
                    ytelsestype = Ytelsestype.ALDERSPENSJON
                ),
                Utbetalingsperiode(
                    uttaksgrad = 100,
                    aarligUtbetaling = 163476.0,
                    fom = Alder.fromAlder(LocalDate.of(1961, 7, 25), Alder(68, 5)),
                    tom = null,
                    ytelsestype = Ytelsestype.ALDERSPENSJON
                )
            ),
            brukerErIkkeMedlemAvTPOrdning = false,
            brukerErMedlemAvTPOrdningSomIkkeStoettes = false
        )
    }
}