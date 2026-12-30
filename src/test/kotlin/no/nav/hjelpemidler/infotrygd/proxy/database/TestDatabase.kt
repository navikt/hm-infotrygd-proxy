package no.nav.hjelpemidler.infotrygd.proxy.database

import no.nav.hjelpemidler.database.H2
import no.nav.hjelpemidler.database.H2Mode
import no.nav.hjelpemidler.database.Transaction
import no.nav.hjelpemidler.database.TransactionContext
import no.nav.hjelpemidler.database.createDataSource
import no.nav.hjelpemidler.database.transaction

object TestDatabase : Transaction {
    private val dataSource = createDataSource(H2) {
        mode = H2Mode.ORACLE
        initScript = "/infotrygd_hjl.sql"
    }

    override suspend fun <T> invoke(block: suspend context(TransactionContext) () -> T): T = transaction(dataSource) { block() }
}
