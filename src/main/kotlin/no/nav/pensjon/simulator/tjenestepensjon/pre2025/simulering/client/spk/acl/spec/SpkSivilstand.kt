package no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.client.spk.acl.spec

import no.nav.pensjon.simulator.tjenestepensjon.pre2025.simulering.SivilstandKode

/**
 * Subset of no.nav.pensjon.simulator.person.Sivilstandstype
 */
enum class SpkSivilstand(val internalValue: SivilstandKode) {
    ENKE(internalValue = SivilstandKode.ENKE),
    GIFT(internalValue = SivilstandKode.GIFT),
    REPA(internalValue = SivilstandKode.REGISTRERT_PARTNER),
    SKIL(internalValue = SivilstandKode.SKILT),
    UGIF(internalValue = SivilstandKode.UGIFT);

    companion object {

        private val valuesByInternal = entries.associateBy { it.internalValue }

        fun transferable(value: SivilstandKode): SpkSivilstand =
            valuesByInternal[value]
                ?: throw IllegalArgumentException("Ingen ekstern SPK-verdi for sivilstand $value")
    }
}