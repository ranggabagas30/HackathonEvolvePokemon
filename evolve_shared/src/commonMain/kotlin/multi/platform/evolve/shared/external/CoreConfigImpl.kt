package multi.platform.evolve.shared.external

import multi.platform.core.shared.external.CoreConfig

class CoreConfigImpl(
    override val apiAuthPath: String? = null,
    override val apiChannel: String? = null,
    override val apiRefreshTokenPath: String? = null,
    override val headerChannel: String? = null,
    override val headerDeviceId: String? = null,
    override val headerLanguage: String? = null,
    override val headerOs: String? = null,
    override val headerVersion: String? = null
) : CoreConfig