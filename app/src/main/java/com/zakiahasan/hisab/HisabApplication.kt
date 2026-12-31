package com.zakiahasan.hisab

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

/**
 * Configures a single shared Coil ImageLoader with bounded memory and disk caching
 * so avatars and bundled visual assets are decoded once and reused smoothly across screens.
 */
class HisabApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .memoryCache {
            MemoryCache.Builder(this)
                .maxSizePercent(0.15)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve("image_cache"))
                .maxSizeBytes(32L * 1024L * 1024L)
                .build()
        }
        .allowHardware(true)
        .crossfade(true)
        // Avoid repeatedly re-downloading unchanged remote Google profile photos on short headers.
        .respectCacheHeaders(false)
        .build()
}
