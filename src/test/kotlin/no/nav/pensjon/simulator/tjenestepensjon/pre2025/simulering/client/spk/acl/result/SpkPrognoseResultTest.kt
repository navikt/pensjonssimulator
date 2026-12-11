package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.result

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.SimulerOffentligTjenestepensjonResult
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Utbetalingsperiode
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Ytelsestype
import java.time.LocalDate

class SpkPrognoseResultTest : ShouldSpec({

    should("mappe fra SPKs eksterne format til internt domeneformat") {
        SpkPrognoseResult(
            tpnr = "3010",
            navnOrdning = "SPK",
            inkluderteOrdningerListe = listOf("O1", "O2"),
            leverandorUrl = "https://l1.url",
            utbetalingsperiodeListe = listOf(
                null,
                SpkUtbetalingsperiode(
                    uttaksgrad = 80,
                    arligUtbetaling = 1.2,
                    datoFom = LocalDate.of(2021, 6, 1),
                    ytelsekode = "AFP"
                )
            ),
            brukerErIkkeMedlemAvTPOrdning = true,
            brukerErMedlemAvTPOrdningSomIkkeStoettes = true
        ).internalValue() shouldBe SimulerOffentligTjenestepensjonResult(
            tpnr = "3010",
            navnOrdning = "SPK",
            inkluderteOrdningerListe = listOf("O1", "O2"),
            leverandorUrl = "https://l1.url",
            utbetalingsperiodeListe = listOf(
                Utbetalingsperiode(
                    uttaksgrad = 80,
                    aarligUtbetaling = 1.2,
                    fom = LocalDate.of(2021, 6, 1),
                    tom = null,
                    ytelsestype = Ytelsestype.AVTALEFESTET_PENSJON
                )
            ),
            brukerErIkkeMedlemAvTPOrdning = true,
            brukerErMedlemAvTPOrdningSomIkkeStoettes = true
        )
    }
})