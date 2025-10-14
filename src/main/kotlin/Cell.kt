import dev.diceroll.parser.roll

data class Cell(
    var x: Int = 0,
    var y: Int = 0,
    var name: String = "$x$y",
    var starport: Int = 0,
    var size: Int = 0,
    var atmosphere: Int = 0,
    var hydrographics: Int = 0,
    var population: Int = 0,
    var government: Int = 0,
    var lawLevel: Int = 0,
    var techLevel: Int = 0,
    var trade: List<String> = emptyList(),
    var zone: Char = ' ',
    var populationMod: Int = 0,
    var belts: Int = 0,
    var gasGiants: Int = 0,
    var allegiance: String = "Na",
    var stars: List<String> = emptyList()
) {
    // https://www.traveller-srd.com/core-rules/world-creation/
    // TODO: Factions
    companion object {
        fun generate(x: Int, y: Int): Cell {
            val cell = Cell(x, y).apply {
                size = roll("2d6-2")
                atmosphere = roll("2d6-7") + size
                hydrographics = kotlin.run {
                    if (atmosphere <= 1) return@run 0
                    val base = roll("2d6-7")
                    when (atmosphere) {
                        in 0..1, in 10..12 -> return@run base - 4
                        else -> return@run base
                    }
                }
                population = roll("2d6-2")
                government = if (population == 0) 0 else roll("2d6-7") + population
                lawLevel = if (population == 0) 0 else roll("2d6-7") + government
                starport = roll("2d6")
                techLevel = kotlin.run {
                    if (population == 0) return@run 0
                    var base = roll("1d6")

                    // + Starport
                    base += when (starport) {
                        10 -> 6
                        11 -> 4
                        12 -> 2
                        else -> 0
                    }

                    // + Size
                    base += when (size) {
                        in 0..1 -> 2
                        in 2..4 -> 1
                        else -> 0
                    }

                    // + Atmosphere
                    base += when (atmosphere) {
                        in 0..3, in 10..15 -> 1
                        else -> 0
                    }

                    // + Hydro
                    base += when (hydrographics) {
                        1, 9 -> 1
                        10 -> 2
                        else -> 0
                    }

                    // + Population
                    base += when (population) {
                        in 1..5, 9 -> 1
                        10 -> 2
                        11 -> 3
                        12 -> 4
                        else -> 0
                    }

                    // + Government
                    base += when(government) {
                        0, 5 -> 1
                        7 -> 2
                        13, 14 -> -2
                        else -> 0
                    }

                    return@run base
                }
            }

            return cell
        }
    }
}