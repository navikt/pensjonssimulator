package no.nav.pensjon.simulator.afp.offentlig.livsvarig.grunnlag

import no.nav.pensjon.simulator.afp.offentlig.livsvarig.LivsvarigOffentligAfpKilde
import no.nav.pensjon.simulator.alder.Alder
import java.time.LocalDate

data class LivsvarigOffentligAfpResult(
    val pid: String,
    val afpYtelseListe: List<LivsvarigOffentligAfpYtelseMedDelingstall>,
    val kilde: LivsvarigOffentligAfpKilde = LivsvarigOffentligAfpKilde.PENSJONSSIMULATOR
)

data class LivsvarigOffentligAfpYtelseMedDelingstall(
    val pensjonBeholdning: Int,
    val afpYtelsePerAar: Double,
    val delingstall: Double,
    val gjelderFom: LocalDate,
    val gjelderFomAlder: Alder
)
