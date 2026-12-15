package no.nav.pensjon.simulator.tjenestepensjon.pre2025.api.acl.v3

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.Ytelsestype

enum class YtelsestypeV3(
    private val internalValue: Ytelsestype,
    private val externalValue: String
) {
    ALDERSPENSJON(internalValue = Ytelsestype.ALDERSPENSJON, externalValue = "AP"),
    AVTALEFESTET_PENSJON(internalValue = Ytelsestype.AVTALEFESTET_PENSJON, externalValue = "AFP"),
    SAERALDER(internalValue = Ytelsestype.SAERALDER, externalValue = "SERALDER"),
    UNKNOWN(internalValue = Ytelsestype.UNKNOWN, externalValue = "UNKNOWN");

    companion object {
        fun externalValue(value: Ytelsestype): String =
            entries.single { it.internalValue == value }.externalValue
    }
}