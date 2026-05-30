package dev.dimension.flare.data.datastore

import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler

internal actual fun <T> createDataStoreCorruptionHandler(defaultValue: T): ReplaceFileCorruptionHandler<T>? =
    ReplaceFileCorruptionHandler { defaultValue }
