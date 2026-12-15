package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.SimulertPrivatAfp

data class SpkSimulertPrivatAfp(
    val afpOpptjeningTotalbelop: Int,
    val kompensasjonstillegg: Double
) {
    companion object {
        fun transferable(spec: SimulertPrivatAfp) =
            SpkSimulertPrivatAfp(
                afpOpptjeningTotalbelop = spec.totalAfpBeholdning,
                kompensasjonstillegg = spec.kompensasjonstillegg
            )
    }
}