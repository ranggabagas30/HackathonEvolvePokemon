package multi.platform.evolve.shared.external.utility

import multi.platform.evolve.shared.domain.evolve.entity.PokemonType
import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.RealmList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

class RealmListPokemonTypeSerializer(private val dataSerializer: KSerializer<PokemonType>) :
    KSerializer<RealmList<PokemonType>> {
    override fun serialize(encoder: Encoder, value: RealmList<PokemonType>) {
        encoder.encodeSerializableValue(ListSerializer(dataSerializer), value.toList())
    }

    override fun deserialize(decoder: Decoder): RealmList<PokemonType> {
        val list = realmListOf<PokemonType>()
        val items = decoder.decodeSerializableValue(ListSerializer(dataSerializer))
        list.addAll(items)
        return list
    }

    override val descriptor: SerialDescriptor = ListSerializer(dataSerializer).descriptor
}