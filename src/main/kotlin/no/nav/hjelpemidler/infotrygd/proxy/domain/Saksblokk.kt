package no.nav.hjelpemidler.infotrygd.proxy.domain

import com.fasterxml.jackson.annotation.JsonValue
import no.nav.hjelpemidler.core.ValueWrapper
import no.nav.hjelpemidler.database.Row

data class Saksblokk(@JsonValue override val value: String) : ValueWrapper<String> {
    init {
        require(value.trim().length == 1) {
            "'$value' er ikke en gyldig saksblokk"
        }
    }

    override fun toString(): String = value
}

fun Row.saksblokk(columnName: String): Saksblokk = Saksblokk(string(columnName))
