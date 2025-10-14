import io.ipfs.multibase.Multibase
import java.io.File
import java.nio.ByteBuffer
import java.util.Base64
import javax.swing.JFileChooser
import kotlin.system.exitProcess

val alphaNumeric = ('A'..'Z') + (0 .. 9)
fun main() {
    //Create a file chooser
//    val fc = JFileChooser()
//    val returnVal = fc.showOpenDialog(null)

//    val file = if (returnVal == JFileChooser.APPROVE_OPTION) {
//        fc.selectedFile
//    } else {
//        exitProcess(1)
//    }
    val file = File("""C:\Users\walla\Downloads\Sector Data - Dark Maw (5).tsv""")

    val data = file.readLines()
    val header = data.first().split("\t")

    val hexIdx = header.indexOf("Hex")
    val uwpIdx = header.indexOf("UWP")

    val systems = data.drop(1).map { it.split("\t")[hexIdx] }
    val uwps = data.drop(1).map { it.split("\t")[uwpIdx] }

    val startValue = 9372524

    val potentialSystemId = (systems.indices).map {
        encodeLong(it.toLong() + startValue)
    }.shuffled()

    systems.mapIndexed { index, hex ->
        val prefix = when {
            uwps[index].endsWith("000-0") -> "E"
            else -> "I"
        }
        println("$hex :: $prefix-${potentialSystemId[index]}")
    }
}

fun encodeLong(value: Long): String {
    val byteArray = ByteBuffer.allocate(Long.SIZE_BYTES).apply { this.putLong(value) }.array()

    return Multibase.encode(Multibase.Base.Base36, byteArray).dropWhile { it == 'k' || it =='0' }.uppercase().padStart(6, '0')
}

/**
 * Prefix: U = Unexplored, E = Explored, I = Inhabited
 * Region-ID: 2 character Alphanumeric
 * Sector-ID: 2 character Alphanumeric
 * System-ID: 2 character Alphanumeric
 */
data class SystemName(
    val hex: String,
    val prefix: Char,
    val regionId: String,
    val sectorId: String,
//    val subsectorId: Char,
    val systemId: String
) {
    fun encode(): String {
        return "$prefix-$regionId$sectorId$systemId"
    }
}