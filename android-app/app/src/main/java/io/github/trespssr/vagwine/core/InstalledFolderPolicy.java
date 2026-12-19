package io.github.trespssr.vagwine.core;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;
import java.util.UUID;

/** Pure filesystem operations; never executes imported content. */
public final class InstalledFolderPolicy {
    private InstalledFolderPolicy() {}

    public static boolean validName(String name) {
        if (name == null || name.trim().isEmpty() || name.equals(".") || name.equals("..")) return false;
        if (name.endsWith(".") || name.endsWith(" ")) return false;
        for (char c : name.toCharArray()) {
            if (c < 32 || "<>:\"/\\|?*".indexOf(c) >= 0) return false;
        }
        return true;
    }

    /** Do not import known loader tools or stale bridge backups as part of installed software. */
    public static boolean excluded(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.startsWith("vcdsloader") || n.startsWith("viiplusloader")
                || n.endsWith(".vagwine-orig") || n.endsWith(".vagwine-staged")
                || n.equals("vcds.exel") || (n.endsWith(".exe") && n.contains("loader"));
    }

    /** Staging and backup must be outside of Ross-Tech, which is scanned for app folders. */
    public static File install(File staging, File target, File backupRoot) throws IOException {
        if (!staging.isDirectory() || Files.isSymbolicLink(staging.toPath())) throw new IOException("Invalid staging directory");
        if (Files.isSymbolicLink(target.toPath())) throw new IOException("Unsafe destination");
        if (!target.getParentFile().isDirectory() && !target.getParentFile().mkdirs())
            throw new IOException("Cannot create destination parent");
        File backup = null;
        if (target.exists()) {
            if (!target.isDirectory()) throw new IOException("Destination is not a directory");
            if (!backupRoot.isDirectory() && !backupRoot.mkdirs()) throw new IOException("Cannot create backup folder");
            backup = new File(backupRoot, "backup-" + UUID.randomUUID());
            if (!target.renameTo(backup)) throw new IOException("Cannot back up existing installation");
        }
        if (!staging.renameTo(target)) {
            if (backup != null && !backup.renameTo(target))
                throw new IOException("Installation not changed successfully; previous files retained in " + backup.getAbsolutePath());
            throw new IOException("Cannot move staged files into destination");
        }
        return backup;
    }
}
