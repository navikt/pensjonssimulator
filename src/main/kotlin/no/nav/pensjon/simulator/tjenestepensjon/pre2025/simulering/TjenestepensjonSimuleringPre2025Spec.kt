package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering

import no.nav.pensjon.simulator.person.Pid
import java.time.LocalDate

data class TjenestepensjonSimuleringPre2025Spec(
    val pid: Pid,
    val foedselsdato: LocalDate,
    val sisteTpOrdningsTpNummer: String,
    val simulertOffentligAfp: SimulertOffentligAfp?,
    val simulertPrivatAfp: SimulertPrivatAfp?,
    val sivilstand: SivilstandKode,
    val inntekter: List<Inntekt>,
    val pensjonsbeholdningsperioder: List<Pensjonsbeholdningsperiode>,
    val simuleringsperioder: List<Simuleringsperiode>,
    val simuleringsdata: List<Simuleringsdata>
) {
    fun medSisteTjenestepensjonsordningsNummer(tpNummer: String) =
        TjenestepensjonSimuleringPre2025Spec(
            pid = pid,
            foedselsdato = foedselsdato,
            sisteTpOrdningsTpNummer = tpNummer,
            simulertOffentligAfp = simulertOffentligAfp,
            simulertPrivatAfp = simulertPrivatAfp,
            sivilstand = sivilstand,
            inntekter = inntekter,
            pensjonsbeholdningsperioder = pensjonsbeholdningsperioder,
            simuleringsperioder = simuleringsperioder,
            simuleringsdata = simuleringsdata
        )
}

data class SimulertOffentligAfp(
    val brutto: Int,
    val tidligerePensjonsgivendeInntekt: Int = 0
)

data class SimulertPrivatAfp(
    val totalAfpBeholdning: Int,
    val kompensasjonstillegg: Double
)

/**
 * Subset of no.nav.pensjon.simulator.person.Sivilstandstype
 */
enum class SivilstandKode {
    ENKE,
    GIFT,
    REGISTRERT_PARTNER,
    SKILT,
    UGIFT
}

data class Inntekt(
    val fom: LocalDate,
    val beloep: Double
)

data class Pensjonsbeholdningsperiode(
    val fom: LocalDate,
    val pensjonsbeholdning: Double?,
    val garantipensjonsbeholdning: Double?,
    val garantitilleggsbeholdning: Double?
)

data class Simuleringsperiode(
    val fom: LocalDate,
    val folketrygdUttaksgrad: Int,
    val stillingsprosentOffentlig: Int,
    val simulerAFPOffentligEtterfulgtAvAlder: Boolean
)

data class Simuleringsdata(
    val fom: LocalDate,
    val andvendtTrygdetid: Int,
    val poengAarTom1991: Int?,
    val poengAarFom1992: Int?,
    val ufoeregradVedOmregning: Int,
    val basisGrunnpensjon: Double?,
    val basisPensjonstillegg: Double?,
    val basisTilleggspensjon: Double?,
    val delingstallUttak: Double?,
    val forholdstallUttak: Double,
    val sluttpoengtall: Double?
)