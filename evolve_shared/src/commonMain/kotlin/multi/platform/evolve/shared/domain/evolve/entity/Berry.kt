package multi.platform.evolve.shared.domain.evolve.entity

import multi.platform.evolve.shared.data.evolve.network.response.PokemonItemResp
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.Ignore
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
open class Berry : RealmObject {
    var id: Int? = null
    var name: String? = null
    var weight: Int? = null
    var image: String? = null
    var item: PokemonUrl? = null
    @Ignore
    var itemDetail: PokemonItemResp? = null
    var firmness: PokemonUrl? = null
    var firmnessName: String? = null

    @SerialName("natural_gift_type")
    var naturalGiftType: PokemonUrl? = null
}