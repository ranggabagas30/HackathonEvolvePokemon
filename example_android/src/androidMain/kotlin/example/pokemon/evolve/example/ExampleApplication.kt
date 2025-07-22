package example.pokemon.evolve.example

import android.provider.Settings
import multi.platform.core.shared.CoreApplication
import multi.platform.core.shared.external.extensions.toMD5
import multi.platform.evolve.shared.evolveModule
import multi.platform.evolve.shared.prefsNameShared
import multi.platform.evolve.shared.protocolShared
import okhttp3.OkHttpClient
import org.koin.core.KoinApplication
import org.koin.dsl.module

class ExampleApplication : CoreApplication() {
    override fun sharedPrefsName() = prefsNameShared()
    override fun apiProtocol() = protocolShared()
    override fun apiHost() = BuildConfig.APP_HOST
    override fun appVersion() = getString(R.string.app_version)
    @Suppress("HardwareIds")
    override fun deviceId() = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        .toString().toMD5()

    override val koinApp: (KoinApplication) -> Unit = { app ->
        app.apply {
            modules(
                module {
                    single<OkHttpClient> {
                        provideOkHttpClient(get()).build()
                    }
                },
                evolveModule(),
            )
        }
    }
}