import io.github.kituin.modmultiversiontool.FileHelper
import io.github.kituin.modmultiversiontool.LocalFileCopyWorker
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class TestReverseSync {
    @TempDir
    lateinit var root: File

    @Test
    fun oneWayTemplatesAreNotOverwrittenByEditedOutput() {
        for ((name, header) in listOf(
            "Demo.java" to "// ONEWAY",
            "Demo.kt" to "    //ONEWAY",
            "settings.properties" to "# ONEWAY",
            "options.txt" to "\n\n\n  #   ONEWAY"
        )) {
            val original = "$header\nshared"
            val (generated, afterEdit) = roundTrip(name, original)
            assertEquals("shared", generated.trim(), name)
            assertEquals(original, afterEdit, name)
        }
    }

    @Test
    fun ordinaryTemplatesStillAcceptReverseUpdates() {
        for (header in listOf("// normal", "// ONEWAY_SUFFIX", "// IFACE", "\n\n\n\n// ONEWAY")) {
            val original = "$header\nshared"
            val (generated, afterEdit) = roundTrip("Demo.java", original)
            assertEquals(original, generated)
            assertEquals("$header\nedited", afterEdit)
        }
    }

    private fun roundTrip(name: String, content: String): Pair<String, String> {
        val helper = FileHelper(root.path, LocalFileCopyWorker())
        val template = root.resolve("origin/$name")
        val version = root.resolve("fabric/fabric-1.21.1/$name")
        template.parentFile.mkdirs()
        template.writeText(content)
        helper.copy(template, version.toPath(), "fabric-1.21.1", "fabric")
        val generated = version.readText()
        version.writeText(generated.replace("shared", "edited"))
        helper.copy(version, template.toPath(), "fabric-1.21.1", "fabric", forward = false)
        return generated to template.readText()
    }
}
