package pl.sewer.cwiczenia.data.backup

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class FitDomBackupSnapshot(
    val exportedAtEpochMs: Long,
    val appVersion: String = "0.1.0",
    val notes: String = "Kopia zapasowa FitDom"
)

/**
 * Eksporter danych aplikacji FitDom do pliku JSON w pamięci lokalnej.
 */
object BackupExporter {
    private val json = Json { prettyPrint = true }

    fun writeBackupFile(context: Context, snapshot: FitDomBackupSnapshot): File {
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val file = File(dir, "fitdom_backup_${snapshot.exportedAtEpochMs}.json")
        file.writeText(json.encodeToString(snapshot))
        return file
    }
}
