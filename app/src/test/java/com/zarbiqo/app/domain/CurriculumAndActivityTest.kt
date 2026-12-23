package com.zarbiqo.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumAndActivityTest {
    @Test
    fun curriculumHasTheRequiredSixOrderedStagesAndFourLessonsEach() {
        assertEquals(6, CurriculumCatalog.stages.size)
        assertEquals(
            listOf(
                "Discover multiplication",
                "Build basic facts",
                "Discover patterns",
                "Develop smart strategies",
                "Multiply larger numbers",
                "Independent mastery",
            ),
            CurriculumCatalog.stages.map { it.title.english },
        )
        CurriculumCatalog.stages.forEachIndexed { index, stage ->
            assertEquals(index, stage.number)
            assertEquals(4, stage.lessonIds.size)
            assertTrue(stage.lessonIds.all { id -> CurriculumCatalog.lessons.any { it.id == id && it.stage == index } })
        }
        assertTrue(CurriculumCatalog.stageUnlocked(0, emptyMap()))
        assertFalse(CurriculumCatalog.stageUnlocked(1, emptyMap()))
    }

    @Test
    fun namedInteractiveActivitiesAndAllLessonSkillsAreReachable() {
        val requested = setOf(
            "equal-groups-builder",
            "array-architect",
            "number-line-explorer",
            "doubling-machine",
            "finger-nine-challenge",
            "nine-pattern-detective",
            "eleven-builder",
            "number-split-workshop",
            "friendly-number-challenge",
            "area-model-architect",
            "line-intersection-studio",
            "real-life-multiplication",
        )
        assertTrue(requested.all { id -> ActivityCatalog.get(id) != null })
        assertTrue(ActivityCatalog.activities.any { it.id == "standard-algorithm-workshop" })
        assertEquals(CurriculumCatalog.lessons.map { it.id }.toSet(), ActivityCatalog.activities.map { it.lessonId }.toSet())
        assertTrue(ActivityCatalog.get("line-intersection-studio")!!.optionalExtension)
    }

    @Test
    fun eachActivityTaskHasFourDistinctChoicesIncludingTheCheckedProduct() {
        ActivityCatalog.activities.forEach { activity ->
            activity.challenges.indices.forEach { index ->
                val task = ActivityEngine.task(activity.id, index)
                assertEquals(4, task.choices.size)
                assertEquals(4, task.choices.distinct().size)
                assertTrue(task.choices.contains(task.correctAnswer))
                assertEquals(
                    MultiplicationEngine.wholeNumberProduct(task.challenge.first, task.challenge.second),
                    task.correctAnswer,
                )
                assertTrue(task.prompt.english.isNotBlank())
                assertTrue(task.prompt.persian.isNotBlank())
            }
        }
    }

    @Test
    fun fingerAndDigitNineModelsAreLimitedAndMathematicallyConsistent() {
        for (multiplier in 1..9) {
            val finger = ActivityEngine.fingerNine(multiplier)
            assertEquals(9 * multiplier, finger.result)
            assertEquals(multiplier - 1, finger.fingersToLeft)
            assertEquals(10 - multiplier, finger.fingersToRight)

            val pattern = ActivityEngine.nineDigitPattern(multiplier)
            assertEquals(9 * multiplier, pattern.displayedProduct)
            assertEquals(9, pattern.sumOfDigits)
        }
        assertEquals(9, ActivityEngine.nineDigitPattern(1).displayedProduct)
        assertEquals(0, ActivityEngine.nineDigitPattern(1).tensDigit)
        assertThrows<IllegalArgumentException> { ActivityEngine.fingerNine(0) }
        assertThrows<IllegalArgumentException> { ActivityEngine.nineDigitPattern(10) }
    }

    @Test
    fun doublingAndPlaceValueMethodsMatchProducts() {
        for (value in 0..100) {
            assertEquals(value * 5L, MultiplicationEngine.multiplyByFive(value))
            assertEquals(value * 9L, MultiplicationEngine.multiplyByNine(value))
            assertEquals(value * 12L, MultiplicationEngine.multiplyByTwelve(value))
        }
        assertEquals(listOf(7L, 14L, 28L, 56L), MultiplicationEngine.doublingChain(7, 3))
        assertEquals(listOf(0, 3, 6, 9, 12), MultiplicationEngine.numberLine(3, 4))
        assertEquals(listOf(0), MultiplicationEngine.numberLine(5, 0))
    }

    @Test
    fun elevenMiddleDigitCarryIsCorrectForEveryTwoDigitValue() {
        for (number in 10..99) {
            val trace = MultiplicationEngine.multiplyByEleven(number)
            assertEquals(number * 11, trace.result)
            assertEquals(trace.digitSum % 10, trace.middleDigit)
            assertEquals(trace.digitSum / 10, trace.carry)
            assertTrue(trace.carry in 0..1)
        }
        assertEquals(627, MultiplicationEngine.multiplyByEleven(57).result)
        assertEquals(1, MultiplicationEngine.multiplyByEleven(57).carry)
        assertEquals(1089, MultiplicationEngine.multiplyByEleven(99).result)
        assertThrows<IllegalArgumentException> { MultiplicationEngine.multiplyByEleven(9) }
    }

    @Test
    fun decompositionAndPartialProductsRetainEveryPlaceValueTerm() {
        for (first in 0..99) {
            for (second in 0..99) {
                val terms = MultiplicationEngine.partialProducts(first, second)
                assertEquals(first.toLong() * second, terms.sumOf { it.product })
                val written = MultiplicationEngine.writtenMultiplication(first, second)
                assertEquals(first.toLong() * second, written.rows.sumOf { it.partialProduct })
                assertEquals(first.toLong() * second, written.result)
            }
        }
        val products = MultiplicationEngine.partialProducts(14, 23).map { it.product }
        assertEquals(listOf(200L, 30L, 80L, 12L), products)
    }

    @Test
    fun compensationAlwaysUndoesTheRoundedFactorChange() {
        for (factor in 0..100) {
            for (other in 0..100) {
                for (friendly in listOf((factor / 10) * 10, ((factor + 9) / 10) * 10)) {
                    val trace = MultiplicationEngine.compensate(factor, other, friendly)
                    assertEquals(factor.toLong() * other, trace.result)
                    assertEquals(trace.friendlyProduct + trace.correction, trace.result)
                }
            }
        }
        assertEquals(114L, MultiplicationEngine.compensate(19, 6, 20).result)
        assertEquals(84L, MultiplicationEngine.compensate(21, 4, 20).result)
    }

    @Test
    fun optionalLineIntersectionCarriesEveryDiagonalAndMatchesDirectProducts() {
        for (first in 10..99) {
            for (second in 10..99) {
                val trace = MultiplicationEngine.lineIntersection(first, second)
                assertEquals(first * second, trace.result)
                assertTrue(trace.diagonals.all { it.total == it.intersections + it.incomingCarry })
                assertTrue(trace.diagonals.all { it.digit == it.total % 10 })
                assertTrue(trace.diagonals.all { it.outgoingCarry == it.total / 10 })
            }
        }
        assertEquals(9801, MultiplicationEngine.lineIntersection(99, 99).result)
        assertEquals(627, MultiplicationEngine.lineIntersection(57, 11).result)
        assertThrows<IllegalArgumentException> { MultiplicationEngine.lineIntersection(9, 12) }
    }

    @Test
    fun checkedLongProductAvoidsIntOverflowAndMissingFactorStaysBounded() {
        assertEquals(4_611_686_014_132_420_609L, MultiplicationEngine.wholeNumberProduct(Int.MAX_VALUE, Int.MAX_VALUE))
        assertNull(MultiplicationEngine.missingFactor(12, 0))
        assertEquals(4, MultiplicationEngine.missingFactor(28, 7))
    }

    @Test
    fun checkedIntermediateArithmeticThrowsInsteadOfWrapping() {
        assertThrows<ArithmeticException> { MultiplicationEngine.decompose(Int.MAX_VALUE, 20) }
        assertThrows<ArithmeticException> { MultiplicationEngine.numberLine(Int.MAX_VALUE, 2) }
        assertThrows<ArithmeticException> { MultiplicationEngine.doublingChain(Long.MAX_VALUE, 1) }
    }

    private inline fun <reified T : Throwable> assertThrows(block: () -> Unit) {
        try {
            block()
            throw AssertionError("Expected ${T::class.java.simpleName}")
        } catch (error: Throwable) {
            if (error !is T) throw error
        }
    }
}
