package no.nav.hjelpemidler.infotrygd.proxy

import io.github.oshai.kotlinlogging.KotlinLogging
import no.nav.hjelpemidler.database.Transaction
import no.nav.hjelpemidler.infotrygd.proxy.domain.Fødselsnummer
import no.nav.hjelpemidler.infotrygd.proxy.domain.InfotrygdPrimaryKey
import java.time.LocalDate

private val log = KotlinLogging.logger {}

class InfotrygdService(
    private val transaction: Transaction,
    private val infotrygdDao: InfotrygdDao,
) {
    suspend fun hentVedtaksresultat(requests: List<VedtaksresultatRequest>): List<VedtaksresultatResponse> {
        if (requests.isEmpty()) return emptyList()
        log.info { "Henter vedtaksresultat, antall spørringer: ${requests.size}" }
        return transaction {
            infotrygdDao.hentVedtaksresultat(requests)
        }
    }

    suspend fun harVedtakFor(request: HarVedtakForRequest): HarVedtakForResponse {
        log.info { "Sjekker om bruker har vedtak, vedtaksdato: ${request.vedtaksdato}, saksblokk: ${request.saksblokk}, saksnr: ${request.saksnr}" }
        return transaction {
            val resultat = infotrygdDao.harVedtakFor(
                request.fnr,
                request.vedtaksdato,
                request.saksblokk,
                request.saksnr,
            )
            HarVedtakForResponse(resultat)
        }
    }

    suspend fun harVedtakOmHøreapparat(request: FnrRequest): HarVedtakOmHøreapparatResponse {
        log.info { "Sjekker om bruker har vedtak om høreapparat" }
        val response = transaction { infotrygdDao.harVedtakOmHøreapparat(request.fnr) }
        log.info { "Sjekk etter vedtak om høreapparat fullført." }
        return response
    }

    suspend fun hentVedtakOmTilskuddTilRimeligeHjelpemidler(fnr: Fødselsnummer): VedtakOmRimeligeHjelpemidlerResponse {
        log.info { "Henter siste vedtak om rimelige hjelpemidler for person." }
        return transaction {
            val vedtaksdato = infotrygdDao.sisteVedtakOmTilskuddTilRimeligeHjelpemidler(fnr)
            VedtakOmRimeligeHjelpemidlerResponse(vedtaksdato)
        }
    }

    suspend fun harVedtakFraFør(fnr: Fødselsnummer): HarVedtakFraFørResponse {
        log.info { "Sjekker om bruker har vedtak fra før" }
        return transaction {
            val harVedtakFraFør = infotrygdDao.harVedtakFraFør(fnr)
            HarVedtakFraFørResponse(harVedtakFraFør)
        }
    }

    suspend fun hentBrevstatistikk(enheter: Set<String>, minVedtaksdato: LocalDate, maksVedtaksdato: LocalDate, pker: List<InfotrygdPrimaryKey>): List<Map<String, Any>> {
        log.info { "Henter brevstatistikk2 for $enheter (minVedtaksdato: $minVedtaksdato, maksVedtaksdato: $maksVedtaksdato, len(pker): ${pker.size})" }
        return transaction {
            infotrygdDao.hentBrevstatistikk(enheter, minVedtaksdato, maksVedtaksdato, pker)
        }
    }

    suspend fun hentVedtaksstatistikk(minVedtaksdato: LocalDate, maksVedtaksdato: LocalDate): List<Map<String, Any>> {
        log.info { "Henter vedtaksstatistikk (minVedtaksdato: $minVedtaksdato, maksVedtaksdato: $maksVedtaksdato)" }
        return transaction {
            infotrygdDao.hentVedtaksstatistikk(minVedtaksdato, maksVedtaksdato)
        }
    }

    suspend fun hentSakerForBruker(fnr: Fødselsnummer): List<HentSakerForBrukerResponse> {
        log.info { "Henter saker for bruker" }
        return transaction {
            infotrygdDao.hentSakerForBruker(fnr)
        }
    }
}
