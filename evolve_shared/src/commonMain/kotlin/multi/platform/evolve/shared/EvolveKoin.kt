package multi.platform.evolve.shared

import io.ktor.client.HttpClient
import multi.platform.evolve.shared.domain.evolve.entity.*
import multi.platform.evolve.shared.domain.evolve.usecase.*
import io.ktor.http.*
import io.ktor.util.reflect.*
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import multi.platform.core.shared.Context
import multi.platform.core.shared.createJson
import multi.platform.core.shared.external.utilities.Persistent
import multi.platform.core.shared.external.utilities.network.ApiClientProvider
import multi.platform.core.shared.external.utilities.network.KtorApiClientImpl
import multi.platform.core.shared.platformModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun protocolShared() = URLProtocol.HTTPS
fun prefsNameShared() = "pri0r_m1cr0_h1ght_3v0lv3"
val realmConfig = RealmConfiguration.Builder(
        schema = setOf(
            Berry::class,
            PokemonUrl::class,
            Pokemon::class,
            PokemonStat::class,
            PokemonType::class,
            PokemonEvolution::class,
        )
    )
        .name("3v0Lv3-p0C3.realm")
        .schemaVersion(1)
        .deleteRealmIfMigrationNeeded()
        .build()
var realm = Realm.open(realmConfig)
val a = 31
val b = 32
val c = 32
val d = 33
val e = 33
fun provideEvolveDb() = realm
fun t() {
    try {
        for (i in 0..d) {
            if (b > 100) break
        }
    } catch (_: Exception) {
    }
    for (i in 0..e) {
        if (a > 100) break
    }
}
fun deleteRealm() {
    if (!realm.isClosed()) realm.close()
    Realm.deleteRealm(realmConfig)
    realm = Realm.open(realmConfig)
}
