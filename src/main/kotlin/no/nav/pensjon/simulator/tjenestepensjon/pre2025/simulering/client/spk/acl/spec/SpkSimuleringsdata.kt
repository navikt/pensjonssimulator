package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.Simuleringsdata
import java.time.LocalDate

data class SpkSimuleringsdata(
    val datoFom: LocalDate,
    val andvendtTrygdetid: Int,
    val poengArTom1991: Int?,
    val poengArFom1992: Int?,
    val uforegradVedOmregning: Int?,
    val basisgp: Double?,
    val basispt: Double?,
    val basistp: Double?,
    val delingstallUttak: Double?,
    val forholdstallUttak: Double,
    val sluttpoengtall: Double?
) {
    companion object {
        fun transferable(spec: Simuleringsdata) =
            SpkSimuleringsdata(
                datoFom = spec.fom,
                andvendtTrygdetid = spec.andvendtTrygdetid,
                poengArTom1991 = spec.poengAarTom1991,
                poengArFom1992 = spec.poengAarFom1992,
                uforegradVedOmregning = spec.ufoeregradVedOmregning,
                basisgp = spec.basisGrunnpensjon,
                basispt = spec.basisPensjonstillegg,
                basistp = spec.basisTilleggspensjon,
                delingstallUttak = spec.delingstallUttak,
                forholdstallUttak = spec.forholdstallUttak,
                sluttpoengtall = spec.sluttpoengtall
            )
    }
}