package dev.dimension.flare.common

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.protobuf.ProtoBuf
import kotlinx.serialization.serializer

internal inline fun <reified T> protobufSerializer(defaultValue: T): OkioSerializer<T> = ProtobufSerializer(defaultValue, serializer<T>())

@OptIn(ExperimentalSerializationApi::class)
internal class ProtobufSerializer<T>(
    override val defaultValue: T,
    val serializer: kotlinx.serialization.KSerializer<T>,
) : OkioSerializer<T> {
    override suspend fun readFrom(source: okio.BufferedSource): T =
        withContext(PlatformDispatchers.IO) {
            val bytes = source.readByteArray()
            try {
                ProtoBuf.decodeFromByteArray(serializer, bytes)
            } catch (e: SerializationException) {
                throw CorruptionException("Unable to decode protobuf DataStore.", e)
            } catch (e: IllegalArgumentException) {
                throw CorruptionException("Unable to decode protobuf DataStore.", e)
            }
        }

    override suspend fun writeTo(
        t: T,
        sink: okio.BufferedSink,
    ) {
        sink.write(
            ProtoBuf.encodeToByteArray(serializer, t),
        )
    }
}
