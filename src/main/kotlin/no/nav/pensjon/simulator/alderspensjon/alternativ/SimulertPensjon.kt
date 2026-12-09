package no.nav.pensjon.simulator.alderspensjon.alternativ

import no.nav.pensjon.simulator.afp.offentlig.livsvarig.LivsvarigOffentligAfpKilde
import no.nav.pensjon.simulator.core.domain.regler.enum.YtelseskomponentTypeEnum
import no.nav.pensjon.simulator.core.result.SimulertOpptjening
import no.nav.pensjon.simulator.trygdetid.Trygdetid
import java.time.LocalDate

data class SimulertPensjon(
    val alderspensjon: List<SimulertAarligAlderspensjon>,
    val maanedligAlderspensjonForKnekkpunkter: SimulertMaanedligAlderspensjonForKnekkpunkter,
    val alderspensjonFraFolketrygden: List<SimulertAlderspensjonFraFolketrygden>,
    val privatAfp: List<SimulertPrivatAfp>,
    val tidsbegrensetOffentligAfp: SimulertTidsbegrensetOffentligAfp?,
    val livsvarigOffentligAfp: List<SimulertLivsvarigOffentligAfp>,
    val pensjonBeholdningPeriodeListe: List<SimulertPensjonBeholdningPeriode>,
    val harUttak: Boolean,
    val primaerTrygdetid: Trygdetid,
    val opptjeningListe: List<SimulertOpptjening>,
    val livsvarigOffentligAfpHarBetydningForInnvilgelse: Boolean? = null,
    val livsvarigOffentligAfpKilde: LivsvarigOffentligAfpKilde? = null
)

data class SimulertAarligAlderspensjon(
    val alderAar: Int,
    val beloep: Int,
    val inntektspensjon: Int?,
    val garantipensjon: SimulertGarantipensjon?, // kapittel 20
    val garantitillegg: Int?, // kapittel 20
    val delingstall: Double?,
    val pensjonBeholdningFoerUttak: Int?,
    val andelsbroekKap19: Double?,
    val andelsbroekKap20: Double?,
    val sluttpoengtall: Double?,
    val trygdetidKap19: Int?,
    val trygdetidKap20: Int?,
    val poengaarFoer92: Int?,
    val poengaarEtter91: Int?,
    val forholdstall: Double?,
    val basispensjon: Int?, // kapittel 19
    val grunnpensjon: Int?,
    val tilleggspensjon: Int?,
    val restpensjon: Int?, // kapittel 19
    val pensjonstillegg: Int?,
    val skjermingstillegg: Int?,
    val minstenivaatilleggIndividuelt: Int?,
    val kapittel19Gjenlevendetillegg: Int?,
    val minstePensjonsnivaaSats: Double? // kapittel 19
)

data class SimulertAlderspensjonFraFolketrygden(
    val datoFom: LocalDate,
    val delytelseListe: List<SimulertDelytelse>,
    val uttakGrad: Int,
    val maanedligBeloep: Int
)

data class SimulertMaanedligAlderspensjonForKnekkpunkter(
    val vedGradertUttak: SimulertMaanedligAlderspensjon?,
    val vedHeltUttak: SimulertMaanedligAlderspensjon?,
    val vedNormertPensjonsalder: SimulertMaanedligAlderspensjon?
)

data class SimulertMaanedligAlderspensjon(
    val beloep: Int,
    val inntektspensjon: Int?,
    val delingstall: Double?,
    val pensjonBeholdningFoerUttak: Int?,
    val pensjonBeholdningEtterUttak: Int?,
    val sluttpoengtall: Double?,
    val poengaarFoer92: Int?,
    val poengaarEtter91: Int?,
    val forholdstall: Double?,
    val grunnpensjon: Int?,
    val tilleggspensjon: Int?,
    val pensjonstillegg: Int?,
    val skjermingstillegg: Int?,
    val minstenivaatilleggIndividuelt: Int?,
    val andelsbroekKap19: Double?,
    val andelsbroekKap20: Double?,
    val basispensjon: Int?,
    val restpensjon: Int?,
    val gjenlevendetillegg: Int?,
    val minstePensjonsnivaaSats: Double?,
    val trygdetidKap19: Int?,
    val trygdetidKap20: Int?,
    val garantipensjon: SimulertMaanedligGarantipensjon?,
    val garantitillegg: Int?
)

data class SimulertPrivatAfp(
    val alderAar: Int,
    val beloep: Int,
    val kompensasjonstillegg: Int,
    val kronetillegg: Int,
    val livsvarig: Int,
    val maanedligBeloep: Int
)

data class SimulertTidsbegrensetOffentligAfp(
    val alderAar: Int,
    val totaltAfpBeloep: Int,
    val tidligereArbeidsinntekt: Int,
    val grunnbeloep: Int,
    val sluttpoengtall: Double,
    val trygdetid: Int,
    val poengaarTom1991: Int,
    val poengaarFom1992: Int,
    val grunnpensjon: Int,
    val tilleggspensjon: Int,
    val afpTillegg: Int,
    val saertillegg: Int,
    val afpGrad: Int,
    val afpAvkortetTil70Prosent: Boolean,
    val fremtidigePensjonspoeng: Double
)

data class SimulertLivsvarigOffentligAfp(
    val alderAar: Int,
    val beloep: Int,
    val maanedligBeloep: Int
)

data class SimulertPensjonBeholdningPeriode(
    val pensjonBeholdning: Double,
    val garantipensjonBeholdning: Double,
    val garantitilleggBeholdning: Double,
    val datoFom: LocalDate,
    var garantipensjonNivaa: SimulertGarantipensjonNivaa
)

data class SimulertGarantipensjon(
    val aarligBeloep: Int,
    val sats: Double
)

data class SimulertMaanedligGarantipensjon(
    val maanedligBeloep: Int,
    val sats: Double
)

data class SimulertGarantipensjonNivaa(
    val beloep: Double?,
    val satsType: String?,
    val sats: Double?,
    val anvendtTrygdetid: Int?
)

data class SimulertDelytelse(
    val type: YtelseskomponentTypeEnum,
    val beloep: Int
)
