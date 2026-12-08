package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk

import no.nav.pensjon.simulator.common.client.ExternalServiceClient
import no.nav.pensjon.simulator.tech.metric.Metrics.countTjenestepensjonSimuleringPre2025
import no.nav.pensjon.simulator.tech.metric.Organisasjoner
import no.nav.pensjon.simulator.tech.security.egress.EgressAccess
import no.nav.pensjon.simulator.tech.security.egress.config.EgressService
import no.nav.pensjon.simulator.tech.sporing.SporingsloggService
import no.nav.pensjon.simulator.tech.trace.TraceAid
import no.nav.pensjon.simulator.tech.web.CustomHttpHeaders
import no.nav.pensjon.simulator.tech.web.EgressException
import no.nav.pensjon.simulator.tech.web.WebClientBase
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.SimulerOffentligTjenestepensjonResult
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.TjenestepensjonSimuleringPre2025Spec
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.TjenestepensjonClientPre2025
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec.SpkPrognoseSpec
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.result.SpkPrognoseResult
import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.metrics.TellbarSpkResultatkode
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.bodyToMono

@Service
class SpkTjenestepensjonClientPre2025(
    @Value($$"${ps.spk.api.url}") baseUrl: String,
    @Value($$"${ps.web-client.retry-attempts}") retryAttempts: String,
    webClientBase: WebClientBase,
    private val traceAid: TraceAid,
    private val sporingslogger: SporingsloggService,
    private val feilhaandtering: SpkFeilhaandtering
) : ExternalServiceClient(retryAttempts), TjenestepensjonClientPre2025 {

    private val webClient = webClientBase.withBaseUrl(baseUrl)

    override fun getPrognose(
        spec: TjenestepensjonSimuleringPre2025Spec
    ): SimulerOffentligTjenestepensjonResult {
        try {
            val request: SpkPrognoseSpec = SpkPrognoseSpec.transferable(spec)

            sporingslogger.logUtgaaendeRequest(
                organisasjonsnummer = Organisasjoner.SPK,
                pid = spec.pid,
                leverteData = request.toString()
            )

            val result: SimulerOffentligTjenestepensjonResult? = webClient
                .post()
                .uri(PATH)
                .headers(::setHeaders)
                .bodyValue(request)
                .retrieve()
                .bodyToMono<SpkPrognoseResult>()
                .block()
                ?.internalValue()

            countTjenestepensjonSimuleringPre2025(resultat = TellbarSpkResultatkode.OK)

            return result
                ?: SimulerOffentligTjenestepensjonResult(
                    tpnr = request.sisteTpnr,
                    navnOrdning = spec.sisteTpOrdningsTpNummer
                )
        } catch (e: EgressException) {
            feilhaandtering.haandterFeil(e, spec.foedselsdato)
        }
    }

    private fun setHeaders(headers: HttpHeaders) {
        headers.setBearerAuth(EgressAccess.token(service).value)
        headers[CustomHttpHeaders.CALL_ID] = traceAid.callId()
    }

    override fun service() = service

    override fun toString(e: EgressException, uri: String) = "Failed calling $uri"

    companion object {
        private const val PATH = "/nav/pensjon/prognose/v2"
        private val service = EgressService.SPK
    }
}