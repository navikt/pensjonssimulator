package no.nav.pensjon.simulator.api.nav.v2.acl.result

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import no.nav.pensjon.simulator.api.nav.v2.acl.UttaksgradDto
import no.nav.pensjon.simulator.validity.ProblemType
import org.springframework.http.HttpStatus

@JsonInclude(NON_NULL)
data class SimuleringResultDto(
    @field:Schema(description = "Prognosert alderspensjon per år, med minst ti årsperioder når alderspensjon er simulert")
    @field:NotNull
    val alderspensjonListe: List<AlderspensjonDto>,

    @field:Schema(description = "Prognosert utbetalt månedsbeløp for alderspensjon")
    val alderspensjonMaanedsbeloep: UttaksbeloepDto?,

    @field:Schema(description = "Prognosert utbetalt månedlig alderspensjon for knekkpunkter")
    val maanedligAlderspensjonForKnekkpunkter: MaanedligAlderspensjonForKnekkpunkter?,

    @field:Schema(description = "Prognosert livsvarig AFP i offentlig sektor for hvert år")
    @field:NotNull
    val livsvarigOffentligAfpListe: List<AldersbestemtUtbetalingDto>,

    @field:Schema(description = "Prognosert tidsbegrenset AFP i offentlig sektor")
    val tidsbegrensetOffentligAfp: TidsbegrensetOffentligAfpDto?,

    @field:Schema(description = "Prognosert livsvarig AFP i privat sektor for hvert år")
    @field:NotNull
    val privatAfpListe: List<PrivatAfpDto>,

    @field:Schema(description = "Primær trygdetid")
    val primaerTrygdetid: TrygdetidDto?,

    @field:Schema(description = "Resultatet av vilkårsprøvingen i henhold til pensjonsregelverket")
    @field:NotNull
    val vilkaarsproevingsresultat: VilkaarsproevingsresultatDto,

    @field:Schema(description = "Opptjeningsdata brukt i beregningen for hvert år")
    @field:NotNull
    val opptjeningListe: List<OpptjeningDto>,

    @field:Schema(description = "Eventuelt problem som oppstod under simuleringen")
    val problem: ProblemDto? = null
)

enum class LivsvarigOffentligAfpKildeDto {
    VEDTAK,
    TP_ORDNING,
    PENSJONSSIMULATOR
}

@JsonInclude(NON_NULL)
data class AlderspensjonDto(
    @field:NotNull val alderAar: Int,
    @field:NotNull val beloep: Int,
    val inntektspensjon: Int?,
    val delingstall: Double?,
    val pensjonsbeholdningFoerUttak: Int?,
    val sluttpoengtall: Double?,
    val poengaarFoer92: Int?,
    val poengaarEtter91: Int?,
    val forholdstall: Double?,
    val grunnpensjon: Int?,
    val tilleggspensjon: Int?,
    val pensjonstillegg: Int?,
    val skjermingstillegg: Int?,
    val minstenivaatilleggIndividuelt: Int?,
    val kapittel19Pensjon: Kapittel19PensjonDto?,
    val kapittel20Pensjon: Kapittel20PensjonDto?
)

@JsonInclude(NON_NULL)
data class Kapittel19PensjonDto(
    val andelsbroek: Double?,
    val trygdetidAntallAar: Int?,
    val basispensjon: Int?,
    val restpensjon: Int?,
    val gjenlevendetillegg: Int?,
    var minstePensjonsnivaaSats: Double?
)

@JsonInclude(NON_NULL)
data class Kapittel20PensjonDto(
    val andelsbroek: Double?,
    val trygdetidAntallAar: Int?,
    val garantipensjon: GarantipensjonDto?,
    val garantitillegg: Int?
)

data class GarantipensjonDto(
    @field:NotNull val aarligBeloep: Int,
    val maanedligBeloep: Int?,
    @field:NotNull val sats: Double
)

@JsonInclude(NON_NULL)
data class UttaksbeloepDto(
    val gradertUttakBeloep: Int?,
    @field:NotNull val heltUttakBeloep: Int
)

@JsonInclude(NON_NULL)
data class MaanedligAlderspensjonForKnekkpunkter(
    val vedGradertUttak: MaanedligAlderspensjon?,
    val vedHeltUttak: MaanedligAlderspensjon?,
    val vedNormertPensjonsalder: MaanedligAlderspensjon?
)

@JsonInclude(NON_NULL)
data class MaanedligAlderspensjon(
    @field:NotNull val beloep: Int,
    val inntektspensjon: Int?,
    val delingstall: Double?,
    val pensjonsbeholdningFoerUttak: Int?,
    val pensjonsbeholdningEtterUttak: Int?,
    val sluttpoengtall: Double?,
    val poengaarFoer92: Int?,
    val poengaarEtter91: Int?,
    val forholdstall: Double?,
    val grunnpensjon: Int?,
    val tilleggspensjon: Int?,
    val pensjonstillegg: Int?,
    val skjermingstillegg: Int?,
    val minstenivaatilleggIndividuelt: Int?,
    val kapittel19Pensjon: Kapittel19PensjonDto?,
    val kapittel20Pensjon: Kapittel20PensjonDto?
)

@JsonInclude(NON_NULL)
data class AldersbestemtUtbetalingDto(
    @field:NotNull val alderAar: Int,
    @field:NotNull val beloep: Int,
    @field:NotNull val maanedligBeloep: Int,
    @field:Schema(description = "Kilden til beløpet for livsvarig AFP i offentlig sektor")
    val kilde: LivsvarigOffentligAfpKildeDto? = null
)

data class TidsbegrensetOffentligAfpDto(
    @field:NotNull val alderAar: Int,
    @field:NotNull val totaltAfpBeloep: Int,
    @field:NotNull val tidligereArbeidsinntekt: Int,
    @field:NotNull val grunnbeloep: Int,
    @field:NotNull val sluttpoengtall: Double,
    @field:NotNull val trygdetid: Int,
    @field:NotNull val poengaarTom1991: Int,
    @field:NotNull val poengaarFom1992: Int,
    @field:NotNull val grunnpensjon: Int,
    @field:NotNull val tilleggspensjon: Int,
    @field:NotNull val afpTillegg: Int,
    @field:NotNull val saertillegg: Int,
    @field:NotNull val afpGrad: Int,
    @field:NotNull val erAvkortet: Boolean,

    @field:Schema(description = "Fremtidige pensjonspoeng (registrert eller simulert verdi)")
    @field:NotNull
    val fremtidigePensjonspoeng: Double
)

data class PrivatAfpDto(
    @field:NotNull val alderAar: Int,
    @field:NotNull val beloep: Int,
    @field:NotNull val kompensasjonstillegg: Int,
    @field:NotNull val kronetillegg: Int,
    @field:NotNull val livsvarig: Int,
    @field:NotNull val maanedligBeloep: Int
)

@JsonInclude(NON_NULL)
data class OpptjeningDto(
    val aarstall: Int?,
    val pensjonsgivendeInntekt: Int?,
    val pensjonsbeholdning: Int?,
    val pensjonspoeng: Double?,
)

@JsonInclude(NON_NULL)
data class VilkaarsproevingsresultatDto(
    @field:Schema(description = "Hvorvidt simuleringen av alderspensjon ga 'innvilget' resultat")
    @field:NotNull
    val erInnvilget: Boolean,

    @field:Schema(description = "Alternative uttaksparametre som vil gi 'innvilget' resultat (dersom angitte parametre ga 'avslag')")
    val alternativ: UttaksparametreDto?,

    @field:Schema(description = "Hvorvidt livsvarig AFP i offentlig sektor har betydning for innvilgelse av alderspensjon")
    val livsvarigOffentligAfpHarBetydningForInnvilgelse: Boolean? = null
) {
    companion object {
        fun default() =
            VilkaarsproevingsresultatDto(
                erInnvilget = false,
                alternativ = null,
                livsvarigOffentligAfpHarBetydningForInnvilgelse = null
            )
    }
}

/**
 * For 'erUtilstrekkelig' gjelder:
 * - Kapittel 19: Angir om trygdetiden er for kort for alderspensjon
 * - Kapittel 20: Angir om trygdetiden er for kort for garantipensjon
 */
data class TrygdetidDto(
    @field:NotNull val antallAar: Int,
    @field:NotNull val erUtilstrekkelig: Boolean
)

@JsonInclude(NON_NULL)
data class UttaksparametreDto(
    val gradertUttakAlder: AlderDto?,
    @field:NotNull val uttaksgrad: UttaksgradDto,
    @field:NotNull val heltUttakAlder: AlderDto
)

data class AlderDto(
    @field:NotNull val aar: Int,
    @field:NotNull val maaneder: Int
)

data class ProblemDto(
    @field:NotNull val kode: ProblemTypeDto,
    @field:NotNull val beskrivelse: String
)

enum class ProblemTypeDto(
    val internalValue: ProblemType,
    val httpStatus: HttpStatus = HttpStatus.BAD_REQUEST
) {
    UGYLDIG_UTTAKSDATO(internalValue = ProblemType.UGYLDIG_UTTAKSDATO),
    UGYLDIG_UTTAKSGRAD(internalValue = ProblemType.UGYLDIG_UTTAKSGRAD),
    UGYLDIG_SIVILSTATUS(internalValue = ProblemType.UGYLDIG_SIVILSTATUS),
    UGYLDIG_INNTEKT(internalValue = ProblemType.UGYLDIG_INNTEKT),
    UGYLDIG_ANTALL_AAR(internalValue = ProblemType.UGYLDIG_ANTALL_AAR),
    UGYLDIG_PERSONIDENT(internalValue = ProblemType.UGYLDIG_PERSONIDENT),
    PERSON_IKKE_FUNNET(internalValue = ProblemType.PERSON_IKKE_FUNNET, httpStatus = HttpStatus.NOT_FOUND),
    PERSON_FOR_LAV_ALDER(internalValue = ProblemType.PERSON_FOR_LAV_ALDER),
    PERSON_FOR_HOEY_ALDER(internalValue = ProblemType.PERSON_FOR_HOEY_ALDER),
    UTILSTREKKELIG_INNTEKT(internalValue = ProblemType.UTILSTREKKELIG_INNTEKT, httpStatus = HttpStatus.OK),
    UTILSTREKKELIG_OPPTJENING(internalValue = ProblemType.UTILSTREKKELIG_OPPTJENING, httpStatus = HttpStatus.OK),
    UTILSTREKKELIG_TRYGDETID(internalValue = ProblemType.UTILSTREKKELIG_TRYGDETID, httpStatus = HttpStatus.OK),
    ANNEN_KLIENTFEIL(internalValue = ProblemType.ANNEN_KLIENTFEIL),
    REGELBRUDD(internalValue = ProblemType.REGELBRUDD, httpStatus = HttpStatus.INTERNAL_SERVER_ERROR),
    IMPLEMENTASJONSFEIL(internalValue = ProblemType.IMPLEMENTASJONSFEIL, httpStatus = HttpStatus.INTERNAL_SERVER_ERROR),
    INTERN_DATAFEIL(internalValue = ProblemType.INTERN_DATA_INKONSISTENS, httpStatus = HttpStatus.INTERNAL_SERVER_ERROR),
    TREDJEPARTSFEIL(internalValue = ProblemType.TREDJEPARTSFEIL, httpStatus = HttpStatus.INTERNAL_SERVER_ERROR),
    ANNEN_SERVERFEIL(internalValue = ProblemType.ANNEN_SERVERFEIL, httpStatus = HttpStatus.INTERNAL_SERVER_ERROR)
}