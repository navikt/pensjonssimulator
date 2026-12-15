package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.TjenestepensjonSimuleringPre2025Spec
import java.time.LocalDate

data class SpkPrognoseSpec(
    var fnr: String,
    var fodselsdato: LocalDate,
    var sisteTpnr: String,
    var sprak: String? = null,
    var simulertAFPOffentlig: SpkSimulertOffentligAfp? = null,
    var simulertAFPPrivat: SpkSimulertPrivatAfp? = null,
    var sivilstandkode: SpkSivilstand,
    var inntektListe: List<SpkInntekt>,
    var pensjonsbeholdningsperiodeListe: List<SpkPensjonsbeholdningsperiode> = emptyList(),
    var simuleringsperiodeListe: List<SpkSimuleringsperiode>,
    var simuleringsdataListe: List<SpkSimuleringsdata>
) {
    companion object {
        fun transferable(spec: TjenestepensjonSimuleringPre2025Spec) =
            SpkPrognoseSpec(
                fnr = spec.pid.value,
                fodselsdato = spec.foedselsdato,
                sisteTpnr = spec.sisteTpOrdningsTpNummer,
                sprak = "norsk",
                simulertAFPOffentlig = spec.simulertOffentligAfp?.let(SpkSimulertOffentligAfp::transferable),
                simulertAFPPrivat = spec.simulertPrivatAfp?.let(SpkSimulertPrivatAfp::transferable),
                sivilstandkode = SpkSivilstand.transferable(spec.sivilstand),
                inntektListe = spec.inntekter.map(SpkInntekt::transferable),
                pensjonsbeholdningsperiodeListe = spec.pensjonsbeholdningsperioder.map(SpkPensjonsbeholdningsperiode::transferable),
                simuleringsperiodeListe = spec.simuleringsperioder.map(SpkSimuleringsperiode::transferable),
                simuleringsdataListe = spec.simuleringsdata.map(SpkSimuleringsdata::transferable)
            )
    }
}