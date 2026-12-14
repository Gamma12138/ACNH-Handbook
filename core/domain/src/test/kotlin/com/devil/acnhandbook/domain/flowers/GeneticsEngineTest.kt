package com.devil.acnhandbook.domain.flowers

import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.FlowerCatalog
import com.devil.acnhandbook.model.PhenotypeTable
import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GeneticsEngineTest {
    private val catalog: FlowerCatalog by lazy {
        ContentCodec.decode(readContentAsset("flowers.json"))
    }
    private val phenotypes: PhenotypeTable by lazy {
        ContentCodec.decode(readContentAsset("phenotypes.json"))
    }

    @Test
    fun `formats allele formulas for 3 and 4 gene species`() {
        assertEquals("RR-YY-WW-ss", GeneticsEngine.alleleFormula("2220"))
        assertEquals("rr-yy-Ww-ss", GeneticsEngine.alleleFormula("0010"))
        assertEquals("RR-yy-ww-Ss", GeneticsEngine.alleleFormula("2001"))
        assertEquals("Rr-Yy-Ww", GeneticsEngine.alleleFormula("111"))
        assertEquals("rr-yy-WW", GeneticsEngine.alleleFormula("002"))
    }

    @Test
    fun `crossGenes produces exact mendelian distribution`() {
        val offspring = GeneticsEngine.crossGenes("1110", "1110")
        assertEquals(27, offspring.size)
        assertEquals(1.0, offspring.values.sum(), 1e-12)
        assertEquals(1.0 / 64.0, offspring.getValue("2220"), 1e-12)
        assertEquals(8.0 / 64.0, offspring.getValue("1110"), 1e-12)
    }

    @Test
    fun `crossPools combines weighted genotype pools accurately`() {
        val poolA = mapOf("1001" to 0.5, "1011" to 0.5)
        val poolB = mapOf("0200" to 1.0)
        val result = GeneticsEngine.crossPools(poolA, poolB)
        assertEquals(1.0, result.values.sum(), 1e-12)
        assertTrue(result.containsKey("1110"))
        assertTrue(result.containsKey("1111"))
    }

    @Test
    fun `blue rose route resolves to 1 over 64 probability`() {
        val steps = GeneticsEngine.breedingRoute("rose", "blue", catalog, phenotypes)
        assertEquals(4, steps.size)
        assertEquals("purple", steps[0].targetNodeId)
        assertEquals("seed:white", steps[0].parentARef)
        assertEquals(0.25, steps[0].probability, 1e-12)
        assertEquals("specialPink", steps[1].targetNodeId)
        assertEquals(0.5, steps[1].probability, 1e-12)
        assertEquals("specialRed", steps[2].targetNodeId)
        assertEquals(0.125, steps[2].probability, 1e-12)
        assertEquals("blue", steps[3].targetNodeId)
        assertEquals(1.0 / 64.0, steps[3].probability, 1e-12)
        assertEquals("1.5625%", GeneticsEngine.formatPercent(steps[3].probability))
        assertEquals("1/64", GeneticsEngine.formatFractionHint(steps[3].probability))
    }

    @Test
    fun `all 8 species and all targets produce valid routes`() {
        assertEquals(8, catalog.species.size)
        for ((speciesId, species) in catalog.species) {
            for (target in species.targets) {
                val steps = GeneticsEngine.breedingRoute(speciesId, target, catalog, phenotypes)
                assertTrue(steps.isNotEmpty(), "Expected steps for $speciesId -> $target")
                assertEquals(target, steps.last().targetColor)
                assertTrue(steps.all { it.probability > 0.0 && it.probability <= 1.0 })
            }
        }
    }

    @Test
    fun `green mum and purple pansy routes match 1 over 16 probability`() {
        val mumSteps = GeneticsEngine.breedingRoute("mum", "green", catalog, phenotypes)
        assertEquals(2, mumSteps.size)
        assertEquals(1.0 / 16.0, mumSteps.last().probability, 1e-12)
        assertEquals("6.25%", GeneticsEngine.formatPercent(mumSteps.last().probability))

        val pansySteps = GeneticsEngine.breedingRoute("pansy", "purple", catalog, phenotypes)
        assertEquals(3, pansySteps.size)
        assertEquals(1.0 / 16.0, pansySteps.last().probability, 1e-12)

        val windflowerSteps = GeneticsEngine.breedingRoute("windflower", "purple", catalog, phenotypes)
        assertEquals(3, windflowerSteps.size)
        assertEquals(1.0 / 16.0, windflowerSteps.last().probability, 1e-12)
    }

    @Test
    fun `unknown source produces accurate min max probability range`() {
        val redVariants = GeneticsEngine.variants("rose", "red", catalog, phenotypes)
        val unknownRed = redVariants.firstOrNull { it.source is ParentSource.Unknown }
        assertNotNull(unknownRed)
        assertFalse(unknownRed.isExact)

        val result = GeneticsEngine.calculate("rose", unknownRed, unknownRed, catalog, phenotypes)
        assertTrue(result.isRangeResult)

        val blueOutcome = result.outcomes.firstOrNull { it.color == "blue" }
        assertNotNull(blueOutcome)
        assertTrue(blueOutcome.isRange)
        assertEquals(0.0, blueOutcome.minProbability, 1e-12)
        // Highest blue rose yield among red genotypes comes from 2221 x 2221 (25%).
        assertEquals(0.25, blueOutcome.maxProbability, 1e-12)
        assertEquals("0% ~ 25%", GeneticsEngine.formatOutcomeProbability(blueOutcome))

        val blackOutcome = result.outcomes.firstOrNull { it.color == "black" }
        assertNotNull(blackOutcome)
        assertEquals(0.0, blackOutcome.minProbability, 1e-12)
        // Highest black yield among red x red genotypes comes from 2110 x 2110 (6/16 = 0.375).
        assertEquals(0.375, blackOutcome.maxProbability, 1e-12)
    }

    @Test
    fun `exact blue rose cross matches calculator result`() {
        val redVariants = GeneticsEngine.variants("rose", "red", catalog, phenotypes)
        val specialRed = redVariants.firstOrNull {
            val src = it.source
            src is ParentSource.BredNode && src.nodeId == "specialRed"
        }
        assertNotNull(specialRed)
        val result = GeneticsEngine.calculate("rose", specialRed, specialRed, catalog, phenotypes)
        assertFalse(result.isRangeResult)
        val blueOutcome = result.outcomes.first { it.color == "blue" }
        assertEquals(1.0 / 64.0, blueOutcome.minProbability, 1e-12)
        assertEquals("1.5625% (1/64)", GeneticsEngine.formatOutcomeProbability(blueOutcome))
        val sum = result.outcomes.sumOf { it.maxProbability }
        assertTrue(abs(sum - 1.0) < 1e-9)
    }

    @Test
    fun `rounds probabilities to one millionth`() {
        assertEquals(0.003906, GeneticsEngine.roundToMillionth(1.0 / 256.0), 1e-12)
        assertEquals("0.3906%", GeneticsEngine.formatPercent(1.0 / 256.0))
        assertEquals("1.5625%", GeneticsEngine.formatPercent(1.0 / 64.0))
    }

    @Test
    fun `pansy orange honors custom formatter species color override`() {
        val redYellowFormatter = object : FlowerLabelFormatter by DefaultFlowerLabelFormatter {
            override fun speciesColorOverride(speciesId: String, color: String): String? =
                if (speciesId == "pansy" && color == "orange") "Red-Yellow" else null
        }
        assertEquals("Red-Yellow", GeneticsEngine.displayColorLabel("pansy", "orange", catalog, redYellowFormatter))
        assertEquals("橙", GeneticsEngine.displayColorLabel("rose", "orange", catalog, redYellowFormatter))
        val pansyVariants = GeneticsEngine.variants("pansy", "orange", catalog, phenotypes, redYellowFormatter)
        assertTrue(pansyVariants.any { it.label.contains("Red-Yellow") })
        val orangeSteps = GeneticsEngine.breedingRoute("pansy", "orange", catalog, phenotypes, redYellowFormatter)
        assertEquals("Red-Yellow", orangeSteps.last().targetColorLabel)
        val seedRed = GeneticsEngine.variants("pansy", "red", catalog, phenotypes, redYellowFormatter).first { it.source is ParentSource.Seed }
        val seedYellow = GeneticsEngine.variants("pansy", "yellow", catalog, phenotypes, redYellowFormatter).first { it.source is ParentSource.Seed }
        val calcResult = GeneticsEngine.calculate("pansy", seedRed, seedYellow, catalog, phenotypes, redYellowFormatter)
        assertEquals("Red-Yellow", calcResult.outcomes.first { it.color == "orange" }.colorLabel)
    }

    @Test
    fun `blue rose intermediate steps carry specific target node labels matching next step parents`() {
        val steps = GeneticsEngine.breedingRoute("rose", "blue", catalog, phenotypes)
        assertEquals(4, steps.size)
        assertEquals(steps[2].parentALabel, steps[1].targetNodeLabel)
        assertEquals(steps[3].parentALabel, steps[2].targetNodeLabel)
        assertTrue(steps[1].targetNodeLabel.startsWith("Special "))
        assertTrue(steps[2].targetNodeLabel.startsWith("Special "))
    }

    private fun readContentAsset(fileName: String): String {
        val candidates = listOf(
            Path.of("core/data/src/main/assets/content/$fileName"),
            Path.of("../../core/data/src/main/assets/content/$fileName"),
        )
        val found = candidates.firstOrNull { Files.exists(it) }
            ?: error("Could not find $fileName from ${Path.of("").toAbsolutePath()}")
        return Files.readString(found)
    }
}
