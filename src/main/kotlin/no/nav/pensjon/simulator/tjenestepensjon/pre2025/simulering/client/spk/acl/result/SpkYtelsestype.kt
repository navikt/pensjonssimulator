package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.result

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Ytelsestype

enum class SpkYtelsestype(
    private val externalValue: String,
    private val internalValue: Ytelsestype
) {
    ALDERSPENSJON(
        externalValue = "AP",
        internalValue = Ytelsestype.ALDERSPENSJON
    ),
    AVTALEFESTET_PENSJON(
        externalValue = "AFP",
        internalValue = Ytelsestype.AVTALEFESTET_PENSJON
    ),
    SAERALDER(
        externalValue = "SERALDER",
        internalValue = Ytelsestype.SAERALDER
    );

    companion object {

        private val valuesByExternal: Map<String, SpkYtelsestype> =
            entries.associateBy { it.externalValue }

        fun internalValue(externalValue: String): Ytelsestype =
            valuesByExternal[externalValue]?.internalValue ?: Ytelsestype.UNKNOWN
    }
}