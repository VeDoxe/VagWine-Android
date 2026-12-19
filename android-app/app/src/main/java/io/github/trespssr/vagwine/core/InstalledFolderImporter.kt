package io.github.trespssr.vagwine.core

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import io.github.trespssr.vagwine.model.AppSettings
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Copies a user-selected, installed Windows software folder into the private Wine prefix. */
class InstalledFolderImporter {
    data class Result(val count: Int, val backup: File?, val is64Bit: Boolean)

    suspend fun importFolder(
        context: Context,
        uri: Uri,
        settings: AppSettings,
        onProgress: (Int) -> Unit,
    ): Result {
        val root = DocumentFile.fromTreeUri(context, uri)
            ?: throw IOException("Select the folder containing VCDS.exe")
        if (!root.isDirectory || !root.canRead()) throw IOException("Selected folder cannot be read")
        if (root.listFiles().none { it.isFile && it.name.equals("VCDS.exe", ignoreCase = true) }) {
            throw IOException("Select the exact folder containing VCDS.exe, not its parent")
        }

        val engine = RuntimeEngineRegistry.forSettings(settings)
        val target = engine.appDir(context, settings)
        val workRoot = File(engine.winePrefixDir(context, settings), "drive_c/.vagwine-folder-imports")
        if (!workRoot.isDirectory && !workRoot.mkdirs()) throw IOException("Cannot create import folder")
        val staging = File(workRoot, "stage-" + UUID.randomUUID())
        if (!staging.mkdir()) throw IOException("Cannot create staging directory")

        var count = 0
        var entries = 0
        var bytes = 0L
        suspend fun copyTree(source: DocumentFile, dest: File, depth: Int) {
            if (depth > 32) throw IOException("Folder nesting too deep")
            val names = HashSet<String>()
            for (child in source.listFiles()) {
                currentCoroutineContext().ensureActive()
                if (++entries > 30_000) throw IOException("Too many files in selected folder")
                val name = child.name ?: throw IOException("Unnamed file in selected folder")
                if (!InstalledFolderPolicy.validName(name)) throw IOException("Invalid file name: $name")
                if (!names.add(name.lowercase(Locale.ROOT))) throw IOException("Duplicate Windows file name: $name")
                if (InstalledFolderPolicy.excluded(name)) continue
                val output = File(dest, name)
                if (child.isDirectory) {
                    if (!output.mkdir()) throw IOException("Cannot create $name")
                    copyTree(child, output, depth + 1)
                } else if (child.isFile) {
                    val stream = context.contentResolver.openInputStream(child.uri)
                        ?: throw IOException("Cannot read $name")
                    stream.use { input ->
                        output.outputStream().use { out ->
                            val buf = ByteArray(64 * 1024)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val n = input.read(buf)
                                if (n < 0) break
                                bytes += n
                                if (bytes > 4L * 1024 * 1024 * 1024) throw IOException("Folder exceeds 4 GiB import limit")
                                out.write(buf, 0, n)
                            }
                        }
                    }
                    val declaredSize = child.length()
                    if (declaredSize > 0 && output.length() != declaredSize) throw IOException("Incomplete file: $name")
                    count++
                    if (count % 25 == 0) onProgress(count)
                } else {
                    throw IOException("Unreadable entry: $name")
                }
            }
        }

        try {
            copyTree(root, staging, 0)
            val exe = WineRuntimeUtils.findCaseInsensitive(staging, "VCDS.exe")
                ?.takeIf { it.isFile } ?: throw IOException("VCDS.exe missing after copy")
            val info = PeHeaderParser.parseEntryPage(exe)
                ?: throw IOException("VCDS.exe is not a valid Windows PE executable")
            currentCoroutineContext().ensureActive()
            // The import replaces the app directory as a unit, never mixes DLLs from versions.
            val backup = InstalledFolderPolicy.install(staging, target, File(workRoot, "backups"))
            return Result(count, backup, info.is64Bit)
        } finally {
            if (staging.exists() && !Files.isSymbolicLink(staging.toPath())) staging.deleteRecursively()
        }
    }
}
