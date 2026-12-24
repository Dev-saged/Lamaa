package com.lamma.app.audio

import com.lamma.app.domain.commentary.ArabicNameNormalizer
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class VoicePackInstallerTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun archive(vararg entries: String): File = folder.newFile().also { file ->
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach {
                zip.putNextEntry(ZipEntry(it))
                zip.write(it.toByteArray())
                zip.closeEntry()
            }
        }
    }

    @Test
    fun installsClipsOnlyInsideTarget() {
        val target = File(folder.root, "pack/v1")
        val zip = archive("phrases/lp_1.mp3", "names/sajed.mp3", "../escape.mp3", "phrases/../../x.mp3", "LICENSES.md")
        assertEquals(2, VoicePackInstaller.install(zip, VoicePackInstaller.sha256(zip), target))
        assertTrue(File(target, "phrases/lp_1.mp3").isFile)
        assertTrue(File(target, "names/sajed.mp3").isFile)
        assertFalse(File(folder.root, "escape.mp3").exists())
        assertFalse(File(folder.root, "pack/escape.mp3").exists())
    }

    @Test
    fun corruptDownloadLeavesExistingPackUntouched() {
        val target = File(folder.root, "pack/v1")
        val good = archive("phrases/lp_1.mp3")
        VoicePackInstaller.install(good, VoicePackInstaller.sha256(good), target)
        assertThrows(IOException::class.java) {
            VoicePackInstaller.install(archive("phrases/lp_2.mp3"), "00", target)
        }
        assertTrue(File(target, "phrases/lp_1.mp3").isFile)
        assertFalse(File(target.parentFile, "v1.tmp").exists())
    }

    @Test
    fun emptyArchiveIsRejected() {
        val zip = archive("readme.txt")
        assertThrows(IOException::class.java) {
            VoicePackInstaller.install(zip, VoicePackInstaller.sha256(zip), File(folder.root, "pack/v1"))
        }
    }

    @Test
    fun publishedPackMatchesSpecAndHoldsEveryLine() {
        val pack = File("../voice/dist/lamma-voice-ps-v${VoicePackSpec.VERSION}.zip")
        assertEquals(VoicePackSpec.SIZE_BYTES, pack.length())
        val target = File(folder.root, "pack/v1")
        VoicePackInstaller.install(pack, VoicePackSpec.SHA256, target)
        PalestinianCommentaryEngine().catalog.forEach {
            assertTrue(it.audioKey, File(target, "phrases/${it.audioKey}.mp3").isFile)
        }
        ArabicNameNormalizer.bundledNameKeys.values.forEach {
            assertTrue(it, File(target, "names/$it.mp3").isFile)
        }
    }
}
