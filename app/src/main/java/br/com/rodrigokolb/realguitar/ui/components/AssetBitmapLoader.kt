package br.com.rodrigokolb.realguitar.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

object AssetBitmapCache {
    private val cache = mutableMapOf<String, ImageBitmap?>()

    fun load(context: Context, assetPath: String): ImageBitmap? {
        if (cache.containsKey(assetPath)) return cache[assetPath]
        val bmp = runCatching {
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
        cache[assetPath] = bmp
        return bmp
    }
}

@Composable
fun rememberAssetBitmap(assetPath: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(assetPath) { AssetBitmapCache.load(context, assetPath) }
}
