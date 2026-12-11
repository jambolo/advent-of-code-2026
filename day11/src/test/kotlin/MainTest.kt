import kotlin.test.Test
import kotlin.test.assertEquals

class MainTest {
    private fun part2(line: String): String = preimages(listOf(parseInstruction(line))).flatten().joinToString(",")

    @Test
    fun addUnconditional() = assertEquals("2016", part2("acc = acc + 10"))

    @Test
    fun inverseAddUnconditional() = assertEquals("974", part2("acc = 3000 - acc"))

    @Test
    fun addLessZero() = assertEquals("", part2("acc = acc + -100 if acc < 2100"))

    @Test
    fun addLessOne() = assertEquals("2016", part2("acc = acc + 10 if acc < 3000"))

    @Test
    fun addLessTwo() = assertEquals("2016,2026", part2("acc = acc + 10 if acc < 2020"))

    @Test
    fun addGreaterZero() = assertEquals("", part2("acc = acc + 100 if acc > 2000"))

    @Test
    fun addGreaterOne() = assertEquals("2016", part2("acc = acc + 10 if acc > 1000"))

    @Test
    fun addGreaterTwo() = assertEquals("2026,2036", part2("acc = acc + -10 if acc > 2030"))

    @Test
    fun inverseAddLessZero() = assertEquals("", part2("acc = 5000 - acc if acc < 2100"))

    @Test
    fun inverseAddLessOne() = assertEquals("2026", part2("acc = 5000 - acc if acc < 2000"))

    @Test
    fun inverseAddLessTwo() = assertEquals("974,2026", part2("acc = 3000 - acc if acc < 1000"))

    @Test
    fun inverseAddGreaterZero() = assertEquals("", part2("acc = 3000 - acc if acc > 2000"))

    @Test
    fun inverseAddGreaterOne() = assertEquals("2026", part2("acc = 3000 - acc if acc > 3000"))

    @Test
    fun inverseAddGreaterTwo() = assertEquals("2026,2974", part2("acc = 5000 - acc if acc > 2100"))
}
