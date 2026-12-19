package io.github.trespssr.vagwine;

import io.github.trespssr.vagwine.core.InstalledFolderPolicy;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class InstalledFolderPolicyTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    @Test public void rejectsTraversalAndWindowsAliases() {
        for (String invalid : new String[]{"", " ", ".", "..", "../x", "a/b", "a\\b", "C:x", "name.", "name ", "a\u0000b"})
            assertFalse(invalid, InstalledFolderPolicy.validName(invalid));
        assertTrue(InstalledFolderPolicy.validName("VCDS.exe"));
        assertTrue(InstalledFolderPolicy.validName("Program Files"));
    }

    @Test public void excludesKnownLoadersAndStaleBridgeFiles() {
        assertTrue(InstalledFolderPolicy.excluded("VCDSLoader.exe"));
        assertTrue(InstalledFolderPolicy.excluded("VIIPlusLoader"));
        assertTrue(InstalledFolderPolicy.excluded("rt-usb.dll.vagwine-orig"));
        assertTrue(InstalledFolderPolicy.excluded("VCDS.exeL"));
        assertFalse(InstalledFolderPolicy.excluded("VCDS.exe"));
        assertFalse(InstalledFolderPolicy.excluded("Labels"));
    }

    @Test public void newInstallMovesWholeFolder() throws Exception {
        File stage = tmp.newFolder("stage"), target = new File(tmp.getRoot(), "VCDS");
        Files.write(new File(stage, "VCDS.exe").toPath(), new byte[]{1,2});
        assertNull(InstalledFolderPolicy.install(stage, target, new File(tmp.getRoot(), "backups")));
        assertFalse(stage.exists());
        assertArrayEquals(new byte[]{1,2}, Files.readAllBytes(new File(target,"VCDS.exe").toPath()));
    }

    @Test public void replacementKeepsOldFilesInBackup() throws Exception {
        File stage = tmp.newFolder("stage"), target = tmp.newFolder("VCDS");
        Files.write(new File(stage, "VCDS.exe").toPath(), new byte[]{2});
        Files.write(new File(target, "VCDS.exe").toPath(), new byte[]{1});
        Files.write(new File(target, "old.dll").toPath(), new byte[]{3});
        File backup = InstalledFolderPolicy.install(stage, target, new File(tmp.getRoot(), "backups"));
        assertNotNull(backup);
        assertArrayEquals(new byte[]{1}, Files.readAllBytes(new File(backup,"VCDS.exe").toPath()));
        assertTrue(new File(backup,"old.dll").exists());
        assertFalse(new File(target,"old.dll").exists());
        assertArrayEquals(new byte[]{2}, Files.readAllBytes(new File(target,"VCDS.exe").toPath()));
    }

    @Test public void invalidStageLeavesExistingFilesAlone() throws Exception {
        File target = tmp.newFolder("VCDS");
        Files.write(new File(target,"VCDS.exe").toPath(), new byte[]{1});
        try {
            InstalledFolderPolicy.install(new File(tmp.getRoot(),"missing"), target, new File(tmp.getRoot(),"backup"));
            fail("Expected validation failure");
        } catch (IOException expected) {
            assertArrayEquals(new byte[]{1}, Files.readAllBytes(new File(target,"VCDS.exe").toPath()));
        }
    }

    @Test public void invalidBackupPathLeavesExistingFilesAlone() throws Exception {
        File target = tmp.newFolder("VCDS"), stage = tmp.newFolder("stage");
        File backup = tmp.newFile("backup");
        Files.write(new File(target,"VCDS.exe").toPath(), new byte[]{1});
        try {
            InstalledFolderPolicy.install(stage, target, backup);
            fail("Expected validation failure");
        } catch (IOException expected) {
            assertTrue(stage.isDirectory());
            assertArrayEquals(new byte[]{1}, Files.readAllBytes(new File(target,"VCDS.exe").toPath()));
        }
    }
}
