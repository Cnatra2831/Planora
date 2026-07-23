package com.example.planora.data.backup

import android.content.Context
import android.net.Uri
import com.example.planora.domain.repository.Phase8Repository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: Phase8Repository,
) {
    suspend fun exportBackup(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openOutputStream(uri, "wt")
                ?: throw IOException("Unable to open the selected file for writing")
            stream.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(repository.exportJson())
            }
        }
    }

    suspend fun importBackup(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Unable to open the selected file for reading")
            val json = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            repository.importJson(json)
        }
    }
}
