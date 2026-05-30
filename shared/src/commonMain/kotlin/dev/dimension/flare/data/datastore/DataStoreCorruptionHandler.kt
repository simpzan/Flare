package dev.dimension.flare.data.datastore

import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler

internal expect fun <T> createDataStoreCorruptionHandler(defaultValue: T): ReplaceFileCorruptionHandler<T>?
