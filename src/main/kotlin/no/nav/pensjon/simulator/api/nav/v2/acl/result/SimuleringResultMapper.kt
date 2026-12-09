package no.nav.pensjon.simulator.api.nav.v2.acl.result

import no.nav.pensjon.simulator.afp.offentlig.livsvarig.LivsvarigOffentligAfpKilde
import no.nav.pensjon.simulator.alderspensjon.Uttaksgrad
import no.nav.pensjon.simulator.alderspensjon.alternativ.*
import no.nav.pensjon.simulator.api.nav.v2.acl.UttaksgradDto
import no.nav.pensjon.simulator.core.result.SimulertOpptjening
import no.nav.pensjon.simulator.trygdetid.Trygdetid
import no.nav.pensjon.simulator.validity.Problem

/**
 * Maps between data transfer objects (DTOs) and domain objects related to simulering.
 */
object SimuleringResultMapper {

    fun toDto(source: SimulertPensjonEllerAlternativ?): SimuleringResultDto {
        val pensjon: SimulertPensjon? = source?.pensjon

        return SimuleringResultDto(
            alderspensjonListe = pensjon?.alderspensjon.orEmpty().map(::alderspensjon),
            alderspensjonMaanedsbeloep = maanedsbeloep(pensjon?.alderspensjonFraFolketrygden.orEmpty()),
            maanedligAlderspensjonForKnekkpunkter = pensjon?.maanedligAlderspensjonForKnekkpunkter
                ?.let(::maanedligAlderspensjonForKnekkpunkter),
            livsvarigOffentligAfpListe = pensjon?.livsvarigOffentligAfp.orEmpty().map {
                livsvarigOffentligAfp(it, pensjon?.livsvarigOffentligAfpKilde)
            },
            tidsbegrensetOffentligAfp = pensjon?.tidsbegrensetOffentligAfp?.let(::tidsbegrensetOffentligAfp),
            privatAfpListe = pensjon?.privatAfp.orEmpty().map(::privatAfp),
            primaerTrygdetid = pensjon?.primaerTrygdetid?.let(::trygdetid),
            vilkaarsproevingsresultat = vilkaarsproevingsresultat(source),
            opptjeningListe = pensjon?.opptjeningListe.orEmpty().map(::opptjening),
            problem = source?.problem?.let(::problem)
        )
    }

    private fun alderspensjon(source: SimulertAarligAlderspensjon) =
        AlderspensjonDto(
            alderAar = source.alderAar,
            beloep = source.beloep,
            inntektspensjon = source.inntektspensjon,
            delingstall = source.delingstall,
            pensjonsbeholdningFoerUttak = source.pensjonBeholdningFoerUttak,
            sluttpoengtall = source.sluttpoengtall,
            poengaarFoer92 = source.poengaarFoer92,
            poengaarEtter91 = source.poengaarEtter91,
            forholdstall = source.forholdstall,
            grunnpensjon = source.grunnpensjon,
            tilleggspensjon = source.tilleggspensjon,
            pensjonstillegg = source.pensjonstillegg,
            skjermingstillegg = source.skjermingstillegg,
            minstenivaatilleggIndividuelt = source.minstenivaatilleggIndividuelt,
            kapittel19Pensjon = Kapittel19PensjonDto(
                andelsbroek = source.andelsbroekKap19,
                trygdetidAntallAar = source.trygdetidKap19 ?: 0,
                basispensjon = source.basispensjon,
                restpensjon = source.restpensjon,
                gjenlevendetillegg = source.kapittel19Gjenlevendetillegg,
                minstePensjonsnivaaSats = source.minstePensjonsnivaaSats
            ),
            kapittel20Pensjon = Kapittel20PensjonDto(
                andelsbroek = source.andelsbroekKap20,
                trygdetidAntallAar = source.trygdetidKap20 ?: 0,
                garantipensjon = source.garantipensjon?.let(::aarligGarantipensjon),
                garantitillegg = source.garantitillegg
            )
        )

    private fun aarligGarantipensjon(source: SimulertGarantipensjon) =
        GarantipensjonDto(
            aarligBeloep = source.aarligBeloep,
            maanedligBeloep = null,
            sats = source.sats
        )

    private fun maanedligGarantipensjon(source: SimulertMaanedligGarantipensjon) =
        GarantipensjonDto(
            aarligBeloep = source.maanedligBeloep * 12,
            maanedligBeloep = source.maanedligBeloep,
            sats = source.sats
        )

    private fun maanedligAlderspensjonForKnekkpunkter(source: SimulertMaanedligAlderspensjonForKnekkpunkter) =
        MaanedligAlderspensjonForKnekkpunkter(
            vedGradertUttak = source.vedGradertUttak?.let(::maanedligAlderspensjon),
            vedHeltUttak = source.vedHeltUttak?.let(::maanedligAlderspensjon),
            vedNormertPensjonsalder = source.vedNormertPensjonsalder?.let(::maanedligAlderspensjon),
        )

    private fun maanedligAlderspensjon(source: SimulertMaanedligAlderspensjon) =
        MaanedligAlderspensjon(
            beloep = source.beloep,
            inntektspensjon = source.inntektspensjon,
            delingstall = source.delingstall,
            pensjonsbeholdningFoerUttak = source.pensjonBeholdningFoerUttak,
            pensjonsbeholdningEtterUttak = source.pensjonBeholdningEtterUttak,
            sluttpoengtall = source.sluttpoengtall,
            poengaarFoer92 = source.poengaarFoer92,
            poengaarEtter91 = source.poengaarEtter91,
            forholdstall = source.forholdstall,
            grunnpensjon = source.grunnpensjon,
            tilleggspensjon = source.tilleggspensjon,
            pensjonstillegg = source.pensjonstillegg,
            skjermingstillegg = source.skjermingstillegg,
            minstenivaatilleggIndividuelt = source.minstenivaatilleggIndividuelt,
            kapittel19Pensjon = Kapittel19PensjonDto(
                andelsbroek = source.andelsbroekKap19,
                trygdetidAntallAar = source.trygdetidKap19 ?: 0,
                basispensjon = source.basispensjon,
                restpensjon = source.restpensjon,
                gjenlevendetillegg = source.gjenlevendetillegg,
                minstePensjonsnivaaSats = source.minstePensjonsnivaaSats
            ),
            kapittel20Pensjon = Kapittel20PensjonDto(
                andelsbroek = source.andelsbroekKap20,
                trygdetidAntallAar = source.trygdetidKap20 ?: 0,
                garantipensjon = source.garantipensjon?.let(::maanedligGarantipensjon),
                garantitillegg = source.garantitillegg
            )
        )

    private fun maanedsbeloep(source: List<SimulertAlderspensjonFraFolketrygden>) =
        UttaksbeloepDto(
            gradertUttakBeloep = source.firstOrNull(::erGradert)?.maanedligBeloep,
            heltUttakBeloep = source.firstOrNull(::erHel)?.maanedligBeloep ?: 0
        )

    private fun tidsbegrensetOffentligAfp(source: SimulertTidsbegrensetOffentligAfp) =
        TidsbegrensetOffentligAfpDto(
            alderAar = source.alderAar,
            totaltAfpBeloep = source.totaltAfpBeloep,
            tidligereArbeidsinntekt = source.tidligereArbeidsinntekt,
            grunnbeloep = source.grunnbeloep,
            sluttpoengtall = source.sluttpoengtall,
            trygdetid = source.trygdetid,
            poengaarTom1991 = source.poengaarTom1991,
            poengaarFom1992 = source.poengaarFom1992,
            grunnpensjon = source.grunnpensjon,
            tilleggspensjon = source.tilleggspensjon,
            afpTillegg = source.afpTillegg,
            saertillegg = source.saertillegg,
            afpGrad = source.afpGrad,
            erAvkortet = source.afpAvkortetTil70Prosent,
            fremtidigePensjonspoeng = source.fremtidigePensjonspoeng
        )

    private fun privatAfp(source: SimulertPrivatAfp) =
        PrivatAfpDto(
            alderAar = source.alderAar,
            beloep = source.beloep,
            kompensasjonstillegg = source.kompensasjonstillegg,
            kronetillegg = source.kronetillegg,
            livsvarig = source.livsvarig,
            maanedligBeloep = source.maanedligBeloep
        )

    private fun livsvarigOffentligAfp(
        source: SimulertLivsvarigOffentligAfp,
        kilde: LivsvarigOffentligAfpKilde?
    ) =
        AldersbestemtUtbetalingDto(
            alderAar = source.alderAar,
            beloep = source.beloep,
            maanedligBeloep = source.maanedligBeloep,
            kilde = kilde?.let(::livsvarigOffentligAfpKilde)
        )

    private fun livsvarigOffentligAfpKilde(source: LivsvarigOffentligAfpKilde) =
        when (source) {
            LivsvarigOffentligAfpKilde.VEDTAK -> LivsvarigOffentligAfpKildeDto.VEDTAK
            LivsvarigOffentligAfpKilde.TP_ORDNING -> LivsvarigOffentligAfpKildeDto.TP_ORDNING
            LivsvarigOffentligAfpKilde.PENSJONSSIMULATOR -> LivsvarigOffentligAfpKildeDto.PENSJONSSIMULATOR
        }

    private fun trygdetid(source: Trygdetid) =
        TrygdetidDto(
            antallAar = source.kapittel19.coerceAtLeast(source.kapittel20),
            erUtilstrekkelig = source.erTilstrekkelig.not()
        )

    private fun opptjening(source: SimulertOpptjening) =
        OpptjeningDto(
            aarstall = source.kalenderAar,
            pensjonsgivendeInntekt = source.pensjonsgivendeInntekt,
            pensjonsbeholdning = source.pensjonBeholdning,
            pensjonspoeng = source.pensjonsgivendeInntektPensjonspoeng,
        )

    private fun vilkaarsproevingsresultat(source: SimulertPensjonEllerAlternativ?) =
        VilkaarsproevingsresultatDto(
            erInnvilget = source?.alternativ == null && source?.problem == null,
            alternativ = source?.alternativ?.let(::alternativ),
            livsvarigOffentligAfpHarBetydningForInnvilgelse = source?.pensjon?.livsvarigOffentligAfpHarBetydningForInnvilgelse
        )

    private fun alternativ(source: SimulertAlternativ) =
        if (source.resultStatus == SimulatorResultStatus.NONE)
            null
        else
            UttaksparametreDto(
                gradertUttakAlder = source.gradertUttakAlder?.let(::alder),
                uttaksgrad = UttaksgradDto.fromInternalValue(source.uttakGrad),
                heltUttakAlder = alder(source.heltUttakAlder)
            )

    private fun alder(source: SimulertUttakAlder) =
        AlderDto(
            aar = source.alder.aar,
            maaneder = source.alder.maaneder
        )

    private fun erGradert(pensjon: SimulertAlderspensjonFraFolketrygden): Boolean =
        erHel(pensjon).not()

    private fun erHel(pensjon: SimulertAlderspensjonFraFolketrygden): Boolean =
        pensjon.uttakGrad == Uttaksgrad.HUNDRE_PROSENT.prosentsats

    private fun problem(source: Problem) =
        ProblemDto(
            kode = ProblemTypeDto.entries.firstOrNull { it.internalValue == source.type }
                ?: ProblemTypeDto.ANNEN_SERVERFEIL,
            beskrivelse = source.beskrivelse
        )
}