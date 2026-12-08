package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.result

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Utbetalingsperiode
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Ytelsestype
import java.time.LocalDate

class SpkUtbetalingsperiodeTest : ShouldSpec({

    should("mappe fra SPKs eksterne format til internt domeneformat") {
        SpkUtbetalingsperiode(
            uttaksgrad = 50,
            arligUtbetaling = 123456.7,
            datoFom = LocalDate.of(2020, 1, 1),
            datoTom = LocalDate.of(2020, 2, 1),
            ytelsekode = "SERALDER"
        ).internalValue() shouldBe Utbetalingsperiode(
            uttaksgrad = 50,
            aarligUtbetaling = 123456.7,
            fom = LocalDate.of(2020, 1, 1),
            tom = LocalDate.of(2020, 2, 1),
            ytelsestype = Ytelsestype.SAERALDER
        )
    }
})