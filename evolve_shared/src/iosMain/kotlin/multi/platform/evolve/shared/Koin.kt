package multi.platform.evolve.shared

import io.ktor.client.HttpClient
import multi.platform.core.shared.Context
import multi.platform.core.shared.createJson
import multi.platform.core.shared.external.utilities.Persistent
import multi.platform.core.shared.external.utilities.network.ApiClientProvider
import multi.platform.core.shared.external.utilities.network.KtorApiClientImpl
import multi.platform.core.shared.platformModule
import multi.platform.core.shared.utilities.DefaultPersistentImpl
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.module


@Suppress("UnUsed")
fun initKoin(
    context: Context?,
    host: String,
    deviceId: String,
    version: String,
): KoinApplication {
    return startKoin {
        modules(
            module {
                single { createJson() }
                single<Persistent> { DefaultPersistentImpl() }
                single<ApiClientProvider<HttpClient>> {
                    KtorApiClientImpl(
                        get(),
                        context,
                        getOrNull(),
                        get(),
                        get(),
                        protocolShared(),
                        host,
                        get(),
                        deviceId,
                        version,
                    )
                }
            },
            platformModule(),
        )
        modules(evolveModule())
    }
}