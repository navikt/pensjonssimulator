package no.nav.pensjon.simulator.afp.folketrygdberegnet.api.direct

import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.verify
import io.mockk.verifyOrder
import no.nav.pensjon.simulator.afp.folketrygdberegnet.api.direct.acl.v0.spec.TpoFolketrygdberegnetAfpSpecMapperV0
import no.nav.pensjon.simulator.core.SimulatorCore
import no.nav.pensjon.simulator.core.domain.regler.beregning.Beregning
import no.nav.pensjon.simulator.core.domain.regler.simulering.Simuleringsresultat
import no.nav.pensjon.simulator.core.result.SimulatorOutput
import no.nav.pensjon.simulator.generelt.organisasjon.Organisasjonsnummer
import no.nav.pensjon.simulator.generelt.organisasjon.OrganisasjonsnummerProvider
import no.nav.pensjon.simulator.person.Pid
import no.nav.pensjon.simulator.statistikk.StatistikkService
import no.nav.pensjon.simulator.tech.sporing.SporingsloggService
import no.nav.pensjon.simulator.tech.sporing.web.SporingInterceptor
import no.nav.pensjon.simulator.tech.toggle.FeatureToggleService
import no.nav.pensjon.simulator.tech.trace.TraceAid
import no.nav.pensjon.simulator.testutil.TestObjects
import no.nav.pensjon.simulator.tjenestepensjon.forhold.TilknytningService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(TpoFolketrygdberegnetAfpController::class)
class TpoFolketrygdberegnetAfpControllerTest : ShouldSpec() {

    @Autowired
    private lateinit var mvc: MockMvc

    @MockkBean
    private lateinit var simulator: SimulatorCore

    @MockkBean
    private lateinit var specMapper: TpoFolketrygdberegnetAfpSpecMapperV0

    @MockkBean
    private lateinit var organisasjonsnummerProvider: OrganisasjonsnummerProvider

    @MockkBean
    private lateinit var tilknytningService: TilknytningService

    @MockkBean
    private lateinit var sporingsloggService: SporingsloggService

    @MockkBean
    private lateinit var feature: FeatureToggleService

    @MockkBean(relaxed = true)
    private lateinit var traceAid: TraceAid

    @MockkBean(relaxed = true)
    private lateinit var statistikk: StatistikkService

    init {
        beforeTest {
            every { feature.isEnabled(any()) } returns false
            every { sporingsloggService.log(any(), any(), any()) } returns Unit
            every { traceAid.callId() } returns "test-call-id"
            every { organisasjonsnummerProvider.provideOrganisasjonsnummer() } returns organisasjonsnummer
            every {
                tilknytningService.erPersonTilknyttetTjenestepensjonsordning(pid, organisasjonsnummer)
            } returns true
            every { specMapper.fromSimuleringSpecV0(any()) } returns TestObjects.simuleringSpec.copy(pid = pid)
            every { simulator.simuler(any()) } returns SimulatorOutput(
                tidsbegrensetOffentligAfp = Simuleringsresultat().apply {
                    beregning = Beregning().apply { netto = 60000 }
                }
            )
        }

        should("check affiliation before mapping and simulating, and set PID for tracing") {
            val result = mvc.perform(
                post(URL).with(csrf()).content(REQUEST_BODY).contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalbelopAfp").value(60000))
                .andReturn()

            result.request.getAttribute(SporingInterceptor.PID_ATTRIBUTE_NAME) shouldBe pid
            verifyOrder {
                tilknytningService.erPersonTilknyttetTjenestepensjonsordning(pid, organisasjonsnummer)
                specMapper.fromSimuleringSpecV0(any())
                simulator.simuler(any())
            }
            verify(exactly = 1) { traceAid.end() }
        }

        should("return 403 without mapping or simulating when the person is not affiliated") {
            every {
                tilknytningService.erPersonTilknyttetTjenestepensjonsordning(pid, organisasjonsnummer)
            } returns false

            mvc.perform(
                post(URL).with(csrf()).content(REQUEST_BODY).contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.feil").value("ResponseStatusException"))

            verify(exactly = 0) { specMapper.fromSimuleringSpecV0(any()) }
            verify(exactly = 0) { simulator.simuler(any()) }
            verify(exactly = 1) { traceAid.end() }
        }

        should("retain the shared Nav exception to the affiliation check") {
            every {
                organisasjonsnummerProvider.provideOrganisasjonsnummer()
            } returns Organisasjonsnummer("889640782")

            mvc.perform(
                post(URL).with(csrf()).content(REQUEST_BODY).contentType(MediaType.APPLICATION_JSON)
            ).andExpect(status().isOk())

            verify(exactly = 0) {
                tilknytningService.erPersonTilknyttetTjenestepensjonsordning(any(), any())
            }
            verify(exactly = 1) { simulator.simuler(any()) }
        }

        should("return 400 without affiliation lookup or simulation when PID is missing") {
            mvc.perform(
                post(URL).with(csrf()).content("{}").contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.feil").value("BadRequestException"))

            verify(exactly = 0) {
                tilknytningService.erPersonTilknyttetTjenestepensjonsordning(any(), any())
            }
            verify(exactly = 0) { specMapper.fromSimuleringSpecV0(any()) }
            verify(exactly = 0) { simulator.simuler(any()) }
        }
    }

    private companion object {
        const val URL = "/api/v0/simuler-folketrygdberegnet-afp"
        const val REQUEST_BODY = """{"fnr":{"pid":"00000000000"}}"""
        val pid = Pid("00000000000")
        val organisasjonsnummer = Organisasjonsnummer("123456789")
    }
}
