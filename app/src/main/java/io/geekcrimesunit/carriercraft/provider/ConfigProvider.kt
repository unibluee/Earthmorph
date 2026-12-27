package io.geekcrimesunit.carriercraft.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import io.geekcrimesunit.carriercraft.data.ConfigRepository

/**
 * Read-only exported ContentProvider enabling non-root LSPatch (Local & Integrated modes)
 * to query carrier spoofing rules across app sandboxes without requiring MODE_WORLD_READABLE.
 */
class ConfigProvider : ContentProvider() {

    companion object {
        const val COL_CONFIG_JSON = "config_json"
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val ctx = context ?: return null
        val segments = uri.pathSegments
        val cursor = MatrixCursor(arrayOf(COL_CONFIG_JSON))

        when {
            segments.size >= 2 && segments[0] == "config" -> {
                val targetPackage = segments[1]
                val store = ConfigRepository.load(ctx)
                val resolved = store.resolveForPackage(targetPackage)
                if (resolved != null) {
                    cursor.addRow(arrayOf(resolved.toJsonString()))
                }
            }

            segments.size == 1 && segments[0] == "all" -> {
                val store = ConfigRepository.load(ctx)
                cursor.addRow(arrayOf(store.toJsonString()))
            }
        }
        return cursor
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.item/vnd.carriercraft.config"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
