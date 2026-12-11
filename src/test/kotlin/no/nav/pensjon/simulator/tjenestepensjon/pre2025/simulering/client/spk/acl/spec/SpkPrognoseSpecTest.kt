package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.simulator.alderspensjon.alternativ.AlternativtUttakServiceTestObjects.foedselsdato
import no.nav.pensjon.simulator.testutil.TestObjects.pid
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Inntekt
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Pensjonsbeholdningsperiode
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Simuleringsdata
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Simuleringsperiode
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.SimulertOffentligAfp
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.SimulertPrivatAfp
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.SivilstandKode
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.TjenestepensjonSimuleringPre2025Spec
import java.time.LocalDate

class SpkPrognoseSpecTest : ShouldSpec({

    should("mappe fra internt domeneformat til SPKs eksterne format") {
        SpkPrognoseSpec.transferable(
            TjenestepensjonSimuleringPre2025Spec(
                pid = pid,
                foedselsdato = foedselsdato,
                sisteTpOrdningsTpNummer = "3010",
                simulertOffentligAfp = SimulertOffentligAfp(
                    brutto = 123,
                    tidligerePensjonsgivendeInntekt = 456
                ),
                simulertPrivatAfp = SimulertPrivatAfp(
                    totalAfpBeholdning = 1234,
                    kompensasjonstillegg = 5.6
                ),
                sivilstand = SivilstandKode.UGIFT,
                inntekter = listOf(
                    Inntekt(
                        fom = LocalDate.of(2020, 1, 1),
                        beloep = 555000.5
                    )
                ),
                pensjonsbeholdningsperioder = listOf(
                    Pensjonsbeholdningsperiode(
                        fom = LocalDate.of(2021, 1, 1),
                        pensjonsbeholdning = 543.1,
                        garantipensjonsbeholdning = 544.2,
                        garantitilleggsbeholdning = 545.3
                    )
                ),
                simuleringsperioder = listOf(
                    Simuleringsperiode(
                        fom = LocalDate.of(2022, 1, 1),
                        folketrygdUttaksgrad = 20,
                        stillingsprosentOffentlig = 42,
                        simulerAFPOffentligEtterfulgtAvAlder = true
                    )
                ),
                simuleringsdata = listOf(
                    Simuleringsdata(
                        fom = LocalDate.of(2023, 1, 1),
                        andvendtTrygdetid = 40,
                        poengAarTom1991 = 25,
                        poengAarFom1992 = 15,
                        ufoeregradVedOmregning = 10,
                        basisGrunnpensjon = 6789.1,
                        basisPensjonstillegg = 6789.2,
                        basisTilleggspensjon = 6789.3,
                        delingstallUttak = 6789.4,
                        forholdstallUttak = 6789.5,
                        sluttpoengtall = 6789.6
                    )
                )
            )
        ) shouldBe SpkPrognoseSpec(
            fnr = pid.value,
            fodselsdato = foedselsdato,
            sisteTpnr = "3010",
            sprak = "norsk", // hardkodet
            simulertAFPOffentlig = SpkSimulertOffentligAfp(
                simulertAFPOffentligBrutto = 123,
                tpi = 456
            ),
            simulertAFPPrivat = SpkSimulertPrivatAfp(
                afpOpptjeningTotalbelop = 1234,
                kompensasjonstillegg = 5.6
            ),
            sivilstandkode = SpkSivilstand.UGIF,
            inntektListe = listOf(
                SpkInntekt(
                    datoFom = LocalDate.of(2020, 1, 1),
                    inntekt = 555000.5
                )
            ),
            pensjonsbeholdningsperiodeListe = listOf(
                SpkPensjonsbeholdningsperiode(
                    datoFom = LocalDate.of(2021, 1, 1),
                    pensjonsbeholdning = 543,
                    garantipensjonsbeholdning = 544,
                    garantitilleggsbeholdning = 545
                )
            ),
            simuleringsperiodeListe = listOf(
                SpkSimuleringsperiode(
                    datoFom = LocalDate.of(2022, 1, 1),
                    folketrygdUttaksgrad = 20,
                    stillingsprosentOffentlig = 42,
                    simulerAFPOffentligEtterfulgtAvAlder = true
                )
            ),
            simuleringsdataListe = listOf(
                SpkSimuleringsdata(
                    datoFom = LocalDate.of(2023, 1, 1),
                    andvendtTrygdetid = 40,
                    poengArTom1991 = 25,
                    poengArFom1992 = 15,
                    uforegradVedOmregning = 10,
                    basisgp = 6789.1,
                    basispt = 6789.2,
                    basistp = 6789.3,
                    delingstallUttak = 6789.4,
                    forholdstallUttak = 6789.5,
                    sluttpoengtall = 6789.6
                )
            )
        )
    }
})