package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import no.nav.pensjon.simulator.person.Pid
import no.nav.pensjon.simulator.tech.metric.Organisasjoner
import no.nav.pensjon.simulator.tech.security.egress.EgressAccess
import no.nav.pensjon.simulator.tech.sporing.SporingsloggService
import no.nav.pensjon.simulator.tech.trace.TraceAid
import no.nav.pensjon.simulator.tech.web.CustomHttpHeaders
import no.nav.pensjon.simulator.tech.web.WebClientBase
import no.nav.pensjon.simulator.testutil.Arrange
import no.nav.pensjon.simulator.testutil.arrangeResponse
import no.nav.pensjon.simulator.tjenestepensjon.TjenestepensjonException
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Feilkode
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.TjenestepensjonSimuleringsresultatVedFeil
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Ytelsestype
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.SivilstandKode
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.TjenestepensjonSimuleringPre2025Spec
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.intellij.lang.annotations.Language
import org.springframework.beans.factory.BeanFactory
import org.springframework.beans.factory.getBean
import org.springframework.http.HttpStatus
import org.springframework.web.reactive.function.client.WebClient
import java.time.LocalDate

class SpkTjenestepensjonClientPre2025Test : StringSpec({

    var server: MockWebServer? = null
    var baseUrl: String? = null
    val traceAid = mockk<TraceAid> { every { callId() } returns "call-123" }

    val sporingslogg = mockk<SporingsloggService> {
        every { logUtgaaendeRequest(Organisasjoner.SPK, any<Pid>(), any<String>()) } just runs
    }

    val feilhaandtering = mockk<SpkFeilhaandtering> {
        every { haandterFeil(any(), any()) } throws TjenestepensjonException(
            message = "feil",
            resultat = TjenestepensjonSimuleringsresultatVedFeil(
                utbetalingsperiodeListe = emptyList(),
                feilkode = Feilkode.KAN_IKKE_SIMULERES
            )
        )
    }

    // EgressAccess is a Kotlin object → mock its function
    mockkObject(EgressAccess)
    every {
        EgressAccess.token(any())
    } returns mockk(relaxed = true) {
        every { value } returns "token123"
    }

    fun client(context: BeanFactory) =
        SpkTjenestepensjonClientPre2025(
            baseUrl!!,
            retryAttempts = "0",
            webClientBase = context.getBean<WebClientBase>(),
            traceAid,
            sporingslogger = sporingslogg,
            feilhaandtering
        )

    beforeSpec {
        WebClient.builder().build().mutate()
        Arrange.security()
        server = MockWebServer().apply { start() }
        baseUrl = "http://localhost:${server.port}"
    }

    afterSpec {
        server?.shutdown()
    }

    val spec = TjenestepensjonSimuleringPre2025Spec(
        pid = Pid("12345678901"),
        foedselsdato = LocalDate.of(1955, 1, 1),
        sisteTpOrdningsTpNummer = "3010",
        simulertOffentligAfp = null,
        simulertPrivatAfp = null,
        sivilstand = SivilstandKode.UGIFT,
        inntekter = emptyList(),
        pensjonsbeholdningsperioder = emptyList(),
        simuleringsperioder = emptyList(),
        simuleringsdata = emptyList()
    )

    "1) getResponse returns body from server" {
        Arrange.webClientContextRunner().run {
            server?.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody(RESPONSE_BODY)
            )

            val result = client(context = it).getPrognose(spec)

            with(result) {
                tpnr shouldBe "3010"
                utbetalingsperiodeListe.size shouldBe 5
                with(utbetalingsperiodeListe[0]) {
                    aarligUtbetaling shouldBe 333043.0
                    fom.toString() shouldBe "2026-08-01"
                    tom?.toString() shouldBe "2027-07-31"
                    uttaksgrad shouldBe 92
                    ytelsestype shouldBe Ytelsestype.AVTALEFESTET_PENSJON
                }
                with(utbetalingsperiodeListe[1]) {
                    aarligUtbetaling shouldBe 485760.0
                    fom.toString() shouldBe "2027-08-01"
                    tom?.toString() shouldBe "2029-07-31"
                    uttaksgrad shouldBe 92
                    ytelsestype shouldBe Ytelsestype.AVTALEFESTET_PENSJON
                }
                with(utbetalingsperiodeListe[2]) {
                    aarligUtbetaling shouldBe 181332.0
                    fom.toString() shouldBe "2029-08-01"
                    tom?.toString() shouldBe "2029-12-31"
                    uttaksgrad shouldBe 100
                    ytelsestype shouldBe Ytelsestype.ALDERSPENSJON
                }
                with(utbetalingsperiodeListe[3]) {
                    aarligUtbetaling shouldBe 180828.0
                    fom.toString() shouldBe "2030-01-01"
                    tom?.toString() shouldBe "2030-12-31"
                    uttaksgrad shouldBe 100
                    ytelsestype shouldBe Ytelsestype.ALDERSPENSJON
                }
                with(utbetalingsperiodeListe[4]) {
                    aarligUtbetaling shouldBe 180504.0
                    fom.toString() shouldBe "2031-01-01"
                    tom shouldBe null
                    uttaksgrad shouldBe 100
                    ytelsestype shouldBe Ytelsestype.ALDERSPENSJON
                }
                leverandorUrl shouldBe null
                navnOrdning shouldBe "Statens pensjonskasse"
                inkluderteOrdningerListe shouldBe listOf("3010")
                brukerErMedlemAvTPOrdningSomIkkeStoettes shouldBe false
                brukerErIkkeMedlemAvTPOrdning shouldBe false
            }
            with(server!!.takeRequest()) {
                path shouldBe "/nav/pensjon/prognose/v2"
                getHeader("Authorization") shouldBe "Bearer token123"
                getHeader(CustomHttpHeaders.CALL_ID) shouldBe "call-123"
            }
        }
    }

    "2) getResponse returns fallback when body is empty (204)" {
        server?.enqueue(MockResponse().setResponseCode(204)) // Mono.empty -> block() returns null

        Arrange.webClientContextRunner().run {
            // Fallback is constructed as HentPrognoseResponseDto(request.sisteTpnr, tpOrdning.tpNr)
            val prognose = client(context = it).getPrognose(spec)

            with(prognose) {
                tpnr shouldBe "3010"
                navnOrdning shouldBe "3010" // NB!
            }
        }
    }

    "3) getResponse returns fallback when error occurred" {
        server?.arrangeResponse(HttpStatus.BAD_REQUEST, ERROR_RESPONSE_BODY)

        Arrange.webClientContextRunner().run {
            shouldThrow<TjenestepensjonException> { client(context = it).getPrognose(spec) }.message shouldBe "feil"
        }
    }
})

@Language("JSON")
private const val RESPONSE_BODY = """
{
    "tpnr": "3010",
    "navnOrdning": "Statens pensjonskasse",
    "inkluderteOrdningerListe": [
        "3010"
    ],
    "leverandorUrl": null,
    "utbetalingsperiodeListe": [
        {
            "uttaksgrad": 92,
            "arligUtbetaling": 333043.0,
            "datoFom": "2026-08-01",
            "datoTom": "2027-07-31",
            "ytelsekode": "AFP"
        },
        {
            "uttaksgrad": 92,
            "arligUtbetaling": 485760.0,
            "datoFom": "2027-08-01",
            "datoTom": "2029-07-31",
            "ytelsekode": "AFP"
        },
        {
            "uttaksgrad": 100,
            "arligUtbetaling": 181332.0,
            "datoFom": "2029-08-01",
            "datoTom": "2029-12-31",
            "ytelsekode": "AP"
        },
        {
            "uttaksgrad": 100,
            "arligUtbetaling": 180828.0,
            "datoFom": "2030-01-01",
            "datoTom": "2030-12-31",
            "ytelsekode": "AP"
        },
        {
            "uttaksgrad": 100,
            "arligUtbetaling": 180504.0,
            "datoFom": "2031-01-01",
            "datoTom": null,
            "ytelsekode": "AP"
        }
    ],
    "brukerErIkkeMedlemAvTPOrdning": false,
    "brukerErMedlemAvTPOrdningSomIkkeStoettes": false
} 
"""

@Language("JSON")
private const val ERROR_RESPONSE_BODY = """
{
    "timestamp": "2026-12-07T16:27:52.786531415",
    "errorCode": "CALC006",
    "message": "Unable to deliver pension accrual: Det finnes ingen historikk for dette fnr",
    "path": "/api/beregn/v2",
    "serverCorrelationId": "734f2845-531d-49ca-a6b6-611261b22641"
}
"""