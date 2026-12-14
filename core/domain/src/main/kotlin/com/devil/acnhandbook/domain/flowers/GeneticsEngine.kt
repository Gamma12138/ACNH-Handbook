package com.devil.acnhandbook.domain.flowers

import com.devil.acnhandbook.model.FlowerCatalog
import com.devil.acnhandbook.model.FlowerSpecies
import com.devil.acnhandbook.model.PhenotypeTable
import java.math.BigDecimal
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

sealed interface ParentSource {
    val key: String
    val color: String

    data class Seed(override val color: String, val gene: String) : ParentSource {
        override val key: String = "seed:$color"
    }

    data class BredNode(
        val nodeId: String,
        override val color: String,
        val parentRefs: List<String>,
    ) : ParentSource {
        override val key: String = nodeId
    }

    data class Unknown(override val color: String) : ParentSource {
        override val key: String = "unknown:$color"
    }
}

data class ParentVariant(
    val source: ParentSource,
    val label: String,
    val detail: String,
    val formulaSummary: String,
    val genotypes: Map<String, Double>,
    val isExact: Boolean,
)

data class GenotypeOutcome(
    val gene: String,
    val formula: String,
    val color: String,
    val probability: Double,
)

data class ColorOutcome(
    val color: String,
    val colorLabel: String,
    val colorHex: String,
    val minProbability: Double,
    val maxProbability: Double,
    val isRange: Boolean,
    val genotypes: List<GenotypeOutcome>,
)

data class CrossCalculationResult(
    val speciesId: String,
    val parentA: ParentVariant,
    val parentB: ParentVariant,
    val isRangeResult: Boolean,
    val outcomes: List<ColorOutcome>,
)

data class BreedingStep(
    val stepNumber: Int,
    val targetNodeId: String,
    val targetColor: String,
    val targetColorLabel: String,
    val targetColorHex: String,
    val parentARef: String,
    val parentALabel: String,
    val parentAColor: String,
    val parentBRef: String,
    val parentBLabel: String,
    val parentBColor: String,
    val probability: Double,
    val targetGenotypes: Map<String, Double>,
    val isSpecialGoldStep: Boolean = false,
    val targetNodeLabel: String = "",
)

interface FlowerLabelFormatter {
    fun speciesColorOverride(speciesId: String, color: String): String? = null
    fun shopSeedLabel(colorLabel: String, speciesName: String): String
    fun shopSeedDetail(seedGene: String): String
    fun specialNodeLabel(colorLabel: String, speciesName: String): String
    fun hybridNodeLabel(colorLabel: String, speciesName: String): String
    fun unknownSourceLabel(colorLabel: String, speciesName: String): String
    fun unknownSingleDetail(gene: String): String
    fun unknownMultiDetail(count: Int, colorLabel: String): String
    fun unknownFormulaSummary(firstFormula: String, count: Int): String
    fun goldRoseParentALabel(): String
    fun goldRoseParentBLabel(): String
}

object DefaultFlowerLabelFormatter : FlowerLabelFormatter {
    override fun shopSeedLabel(colorLabel: String, speciesName: String): String =
        "Seed $colorLabel $speciesName"

    override fun shopSeedDetail(seedGene: String): String =
        "Source: Shop seed bag ($seedGene)"

    override fun specialNodeLabel(colorLabel: String, speciesName: String): String =
        "Special $colorLabel $speciesName"

    override fun hybridNodeLabel(colorLabel: String, speciesName: String): String =
        "Hybrid $colorLabel $speciesName"

    override fun unknownSourceLabel(colorLabel: String, speciesName: String): String =
        "Unknown · $colorLabel $speciesName"

    override fun unknownSingleDetail(gene: String): String =
        "Only possible genotype ($gene)"

    override fun unknownMultiDetail(count: Int, colorLabel: String): String =
        "Covers $count $colorLabel genotypes"

    override fun unknownFormulaSummary(firstFormula: String, count: Int): String =
        "$firstFormula and $count total"

    override fun goldRoseParentALabel(): String = "Black Rose (Gold Watering Can)"

    override fun goldRoseParentBLabel(): String = "Black Rose (or solo clone)"
}

/**
 * Pure Mendelian flower genetics engine for Animal Crossing: New Horizons.
 *
 * Uses [Double] probabilities matching the web handbook and rounds displayed probabilities to one
 * millionth (10^-6).
 */
object GeneticsEngine {
    private val FOUR_LOCI = charArrayOf('R', 'Y', 'W', 'S')
    private val THREE_LOCI = charArrayOf('R', 'Y', 'W')
    private val STANDARD_DENOMINATORS = intArrayOf(1, 2, 3, 4, 6, 8, 9, 12, 16, 18, 24, 32, 36, 48, 64, 128, 256)

    fun displayColorLabel(
        speciesId: String,
        color: String,
        catalog: FlowerCatalog,
        formatter: FlowerLabelFormatter = DefaultFlowerLabelFormatter,
    ): String = formatter.speciesColorOverride(speciesId, color)
        ?: catalog.color(color)?.label
        ?: color

    fun alleleFormula(gene: String): String {
        val loci = when (gene.length) {
            4 -> FOUR_LOCI
            3 -> THREE_LOCI
            else -> throw IllegalArgumentException("Unsupported flower gene length: ${gene.length} ($gene)")
        }
        return gene.indices.joinToString("-") { idx ->
            val upper = loci[idx]
            val lower = upper.lowercaseChar()
            when (gene[idx]) {
                '0' -> "$lower$lower"
                '1' -> "$upper$lower"
                '2' -> "$upper$upper"
                else -> throw IllegalArgumentException("Invalid allele '${gene[idx]}' in $gene")
            }
        }
    }

    fun crossGenes(geneA: String, geneB: String): Map<String, Double> {
        require(geneA.length == geneB.length && geneA.length in 3..4) {
            "Parent gene length mismatch: $geneA vs $geneB"
        }
        var current = linkedMapOf("" to 1.0)
        for (locus in geneA.indices) {
            val outcomes = crossLocus(geneA[locus], geneB[locus])
            val next = LinkedHashMap<String, Double>(current.size * outcomes.size)
            for ((prefix, pPrefix) in current) {
                for ((digit, pDigit) in outcomes) {
                    val key = prefix + digit
                    next[key] = (next[key] ?: 0.0) + pPrefix * pDigit
                }
            }
            current = next
        }
        return current
    }

    fun crossPools(
        poolA: Map<String, Double>,
        poolB: Map<String, Double>,
    ): Map<String, Double> {
        require(poolA.isNotEmpty() && poolB.isNotEmpty()) { "Parent gene pools must not be empty" }
        val result = LinkedHashMap<String, Double>()
        for ((geneA, probA) in poolA) {
            if (probA <= 0.0) continue
            for ((geneB, probB) in poolB) {
                if (probB <= 0.0) continue
                val weight = probA * probB
                val children = crossGenes(geneA, geneB)
                for ((childGene, probChild) in children) {
                    result[childGene] = (result[childGene] ?: 0.0) + weight * probChild
                }
            }
        }
        return result
    }

    fun groupColors(
        speciesId: String,
        pool: Map<String, Double>,
        phenotypes: PhenotypeTable,
    ): Map<String, List<GenotypeOutcome>> {
        val table = phenotypes[speciesId]
            ?: throw IllegalArgumentException("Unknown species phenotype table: $speciesId")
        val grouped = LinkedHashMap<String, MutableList<GenotypeOutcome>>()
        for ((gene, prob) in pool) {
            if (prob <= 0.0) continue
            val color = table[gene]
                ?: throw IllegalArgumentException("Missing phenotype for species=$speciesId gene=$gene")
            val outcome = GenotypeOutcome(
                gene = gene,
                formula = alleleFormula(gene),
                color = color,
                probability = prob,
            )
            grouped.getOrPut(color) { mutableListOf() }.add(outcome)
        }
        return grouped.mapValues { (_, list) ->
            list.sortedWith(compareByDescending<GenotypeOutcome> { it.probability }.thenBy { it.gene })
        }
    }

    fun resolveSource(
        speciesId: String,
        sourceRef: String,
        species: FlowerSpecies,
        phenotypes: PhenotypeTable,
    ): Map<String, Double> {
        val memo = HashMap<String, Map<String, Double>>()
        return resolveSourceInternal(speciesId, sourceRef, species, phenotypes, memo, HashSet())
    }

    fun variants(
        speciesId: String,
        color: String,
        catalog: FlowerCatalog,
        phenotypes: PhenotypeTable,
        formatter: FlowerLabelFormatter = DefaultFlowerLabelFormatter,
    ): List<ParentVariant> {
        val species = catalog.species[speciesId] ?: return emptyList()
        val table = phenotypes[speciesId].orEmpty()
        val colorLabel = displayColorLabel(speciesId, color, catalog, formatter)
        val result = mutableListOf<ParentVariant>()

        val seedGene = species.seeds[color]
        if (seedGene != null) {
            result += ParentVariant(
                source = ParentSource.Seed(color = color, gene = seedGene),
                label = formatter.shopSeedLabel(colorLabel, species.name),
                detail = formatter.shopSeedDetail(seedGene),
                formulaSummary = alleleFormula(seedGene),
                genotypes = mapOf(seedGene to 1.0),
                isExact = true,
            )
        }

        species.nodes.forEach { (nodeId, node) ->
            if (node.color == color && node.parents.size == 2) {
                val pool = resolveSource(speciesId, nodeId, species, phenotypes)
                val parentALabel = sourceDisplayLabel(speciesId, node.parents[0], species, catalog, formatter)
                val parentBLabel = sourceDisplayLabel(speciesId, node.parents[1], species, catalog, formatter)
                val nodeLabel = nodeDisplayLabel(nodeId, colorLabel, species.name, formatter)
                result += ParentVariant(
                    source = ParentSource.BredNode(
                        nodeId = nodeId,
                        color = color,
                        parentRefs = node.parents,
                    ),
                    label = nodeLabel,
                    detail = "$parentALabel × $parentBLabel",
                    formulaSummary = formatPoolFormulaSummary(pool),
                    genotypes = pool,
                    isExact = true,
                )
            }
        }

        val allColorGenes = table.entries
            .filter { it.value == color }
            .map { it.key }
            .sorted()
        if (allColorGenes.isNotEmpty()) {
            val uniformWeight = 1.0 / allColorGenes.size
            val uniformPool = allColorGenes.associateWith { uniformWeight }
            result += ParentVariant(
                source = ParentSource.Unknown(color = color),
                label = formatter.unknownSourceLabel(colorLabel, species.name),
                detail = if (allColorGenes.size == 1) {
                    formatter.unknownSingleDetail(allColorGenes.first())
                } else {
                    formatter.unknownMultiDetail(allColorGenes.size, colorLabel)
                },
                formulaSummary = if (allColorGenes.size <= 3) {
                    allColorGenes.joinToString(" / ") { alleleFormula(it) }
                } else {
                    formatter.unknownFormulaSummary(alleleFormula(allColorGenes.first()), allColorGenes.size)
                },
                genotypes = uniformPool,
                isExact = allColorGenes.size == 1,
            )
        }

        return result
    }

    fun availableColors(
        speciesId: String,
        catalog: FlowerCatalog,
        phenotypes: PhenotypeTable,
    ): List<String> {
        val species = catalog.species[speciesId] ?: return emptyList()
        val present = phenotypes[speciesId]?.values?.toSet().orEmpty()
        val ordered = LinkedHashSet<String>()
        species.seeds.keys.filterTo(ordered) { it in present }
        species.targets.filterTo(ordered) { it in present }
        catalog.colors.keys.filterTo(ordered) { it in present }
        return ordered.toList()
    }

    fun calculate(
        speciesId: String,
        parentA: ParentVariant,
        parentB: ParentVariant,
        catalog: FlowerCatalog,
        phenotypes: PhenotypeTable,
        formatter: FlowerLabelFormatter = DefaultFlowerLabelFormatter,
    ): CrossCalculationResult {
        val poolsA = candidatePools(parentA)
        val poolsB = candidatePools(parentB)

        if (poolsA.size == 1 && poolsB.size == 1) {
            val childPool = crossPools(poolsA[0], poolsB[0])
            val grouped = groupColors(speciesId, childPool, phenotypes)
            val outcomes = grouped.entries.map { (color, genotypes) ->
                val prob = genotypes.sumOf { it.probability }
                val flowerColor = catalog.color(color)
                ColorOutcome(
                    color = color,
                    colorLabel = displayColorLabel(speciesId, color, catalog, formatter),
                    colorHex = flowerColor?.hex ?: "#888888",
                    minProbability = prob,
                    maxProbability = prob,
                    isRange = false,
                    genotypes = genotypes,
                )
            }.sortedWith(compareByDescending<ColorOutcome> { it.maxProbability }.thenBy { it.color })

            return CrossCalculationResult(
                speciesId = speciesId,
                parentA = parentA,
                parentB = parentB,
                isRangeResult = false,
                outcomes = outcomes,
            )
        }

        val totalPairings = poolsA.size * poolsB.size
        val minByColor = HashMap<String, Double>()
        val maxByColor = HashMap<String, Double>()
        val genotypeSumsByColor = LinkedHashMap<String, LinkedHashMap<String, Double>>()
        val allSeenColors = LinkedHashSet<String>()
        val pairingColorMaps = ArrayList<Map<String, Double>>(totalPairings)

        for (poolA in poolsA) {
            for (poolB in poolsB) {
                val childPool = crossPools(poolA, poolB)
                val grouped = groupColors(speciesId, childPool, phenotypes)
                val colorProbs = HashMap<String, Double>(grouped.size)
                for ((color, list) in grouped) {
                    val sum = list.sumOf { it.probability }
                    colorProbs[color] = sum
                    allSeenColors += color
                    val geneMap = genotypeSumsByColor.getOrPut(color) { LinkedHashMap() }
                    for (item in list) {
                        geneMap[item.gene] = (geneMap[item.gene] ?: 0.0) + item.probability / totalPairings
                    }
                }
                pairingColorMaps += colorProbs
            }
        }

        for (color in allSeenColors) {
            var currentMin = 1.0
            var currentMax = 0.0
            for (map in pairingColorMaps) {
                val prob = map[color] ?: 0.0
                currentMin = min(currentMin, prob)
                currentMax = max(currentMax, prob)
            }
            minByColor[color] = currentMin
            maxByColor[color] = currentMax
        }

        val outcomes = allSeenColors.map { color ->
            val flowerColor = catalog.color(color)
            val minP = minByColor[color] ?: 0.0
            val maxP = maxByColor[color] ?: 0.0
            val genotypes = genotypeSumsByColor[color]
                ?.entries
                ?.map { (gene, avgProb) ->
                    GenotypeOutcome(
                        gene = gene,
                        formula = alleleFormula(gene),
                        color = color,
                        probability = avgProb,
                    )
                }
                ?.sortedWith(compareByDescending<GenotypeOutcome> { it.probability }.thenBy { it.gene })
                .orEmpty()

            ColorOutcome(
                color = color,
                colorLabel = displayColorLabel(speciesId, color, catalog, formatter),
                colorHex = flowerColor?.hex ?: "#888888",
                minProbability = minP,
                maxProbability = maxP,
                isRange = abs(maxP - minP) > 1e-9,
                genotypes = genotypes,
            )
        }.sortedWith(
            compareByDescending<ColorOutcome> { it.maxProbability }
                .thenByDescending { it.minProbability }
                .thenBy { it.color },
        )

        return CrossCalculationResult(
            speciesId = speciesId,
            parentA = parentA,
            parentB = parentB,
            isRangeResult = outcomes.any { it.isRange },
            outcomes = outcomes,
        )
    }

    fun breedingRoute(
        speciesId: String,
        targetColor: String,
        catalog: FlowerCatalog,
        phenotypes: PhenotypeTable,
        formatter: FlowerLabelFormatter = DefaultFlowerLabelFormatter,
    ): List<BreedingStep> {
        val species = catalog.species[speciesId] ?: return emptyList()
        if (speciesId == "rose" && targetColor == "gold") {
            val baseSteps = breedingRoute(speciesId, "black", catalog, phenotypes, formatter)
            val goldColor = catalog.color("gold")
            val blackPool = resolveSource(speciesId, "black", species, phenotypes)
            return baseSteps + BreedingStep(
                stepNumber = baseSteps.size + 1,
                targetNodeId = "gold",
                targetColor = "gold",
                targetColorLabel = goldColor?.label ?: "Gold",
                targetColorHex = goldColor?.hex ?: "#c4a34b",
                parentARef = "black",
                parentALabel = formatter.goldRoseParentALabel(),
                parentAColor = "black",
                parentBRef = "black",
                parentBLabel = formatter.goldRoseParentBLabel(),
                parentBColor = "black",
                probability = 0.5,
                targetGenotypes = blackPool,
                isSpecialGoldStep = true,
            )
        }

        val rootNodeId = if (species.nodes.containsKey(targetColor)) {
            targetColor
        } else {
            species.nodes.entries.firstOrNull { it.value.color == targetColor }?.key
        } ?: return emptyList()

        val orderedNodes = ArrayList<String>()
        val visited = HashSet<String>()
        fun dfs(ref: String) {
            if (ref.startsWith("seed:") || ref in visited) return
            visited += ref
            val node = species.nodes[ref] ?: return
            node.parents.forEach(::dfs)
            orderedNodes += ref
        }
        dfs(rootNodeId)

        return orderedNodes.mapIndexed { index, nodeId ->
            val node = species.nodes.getValue(nodeId)
            val parentARef = node.parents[0]
            val parentBRef = node.parents[1]
            val poolA = resolveSource(speciesId, parentARef, species, phenotypes)
            val poolB = resolveSource(speciesId, parentBRef, species, phenotypes)
            val offspring = crossPools(poolA, poolB)
            val grouped = groupColors(speciesId, offspring, phenotypes)
            val stepProb = grouped[node.color]?.sumOf { it.probability } ?: 0.0
            val targetPool = resolveSource(speciesId, nodeId, species, phenotypes)
            val flowerColor = catalog.color(node.color)
            val targetNodeLabel = if (index < orderedNodes.lastIndex || nodeId.startsWith("special")) {
                sourceDisplayLabel(speciesId, nodeId, species, catalog, formatter)
            } else {
                ""
            }
            BreedingStep(
                stepNumber = index + 1,
                targetNodeId = nodeId,
                targetColor = node.color,
                targetColorLabel = displayColorLabel(speciesId, node.color, catalog, formatter),
                targetColorHex = flowerColor?.hex ?: "#888888",
                parentARef = parentARef,
                parentALabel = sourceDisplayLabel(speciesId, parentARef, species, catalog, formatter),
                parentAColor = sourceColor(parentARef, species),
                parentBRef = parentBRef,
                parentBLabel = sourceDisplayLabel(speciesId, parentBRef, species, catalog, formatter),
                parentBColor = sourceColor(parentBRef, species),
                probability = stepProb,
                targetGenotypes = targetPool,
                targetNodeLabel = targetNodeLabel,
            )
        }
    }

    fun roundToMillionth(probability: Double): Double =
        round(probability * 1_000_000.0) / 1_000_000.0

    fun formatPercent(probability: Double): String {
        val clamped = probability.coerceIn(0.0, 1.0)
        val rounded = roundToMillionth(clamped)
        val percent = BigDecimal.valueOf(rounded).multiply(BigDecimal(100))
            .stripTrailingZeros()
        val plain = if (percent.compareTo(BigDecimal.ZERO) == 0) "0" else percent.toPlainString()
        return "$plain%"
    }

    fun formatOutcomeProbability(outcome: ColorOutcome): String {
        return if (!outcome.isRange) {
            val pct = formatPercent(outcome.maxProbability)
            val fraction = formatFractionHint(outcome.maxProbability)
            if (fraction != null) "$pct ($fraction)" else pct
        } else {
            "${formatPercent(outcome.minProbability)} ~ ${formatPercent(outcome.maxProbability)}"
        }
    }

    fun formatFractionHint(probability: Double): String? {
        if (probability <= 0.0 || probability >= 1.0) return null
        for (den in STANDARD_DENOMINATORS) {
            val scaled = probability * den
            val num = round(scaled).toInt()
            if (num in 1 until den && abs(scaled - num) < 1e-7) {
                val g = gcd(num, den)
                return "${num / g}/${den / g}"
            }
        }
        return null
    }

    fun sourceDisplayLabel(
        speciesId: String,
        sourceRef: String,
        species: FlowerSpecies,
        catalog: FlowerCatalog,
        formatter: FlowerLabelFormatter = DefaultFlowerLabelFormatter,
    ): String {
        if (sourceRef.startsWith("seed:")) {
            val color = sourceRef.removePrefix("seed:")
            val label = displayColorLabel(speciesId, color, catalog, formatter)
            return formatter.shopSeedLabel(label, species.name)
        }
        val node = species.nodes[sourceRef]
        val colorLabel = node?.let { displayColorLabel(speciesId, it.color, catalog, formatter) } ?: sourceRef
        return nodeDisplayLabel(sourceRef, colorLabel, species.name, formatter)
    }

    fun sourceColor(sourceRef: String, species: FlowerSpecies): String {
        if (sourceRef.startsWith("seed:")) return sourceRef.removePrefix("seed:")
        return species.nodes[sourceRef]?.color ?: sourceRef
    }

    private fun nodeDisplayLabel(
        nodeId: String,
        colorLabel: String,
        speciesName: String,
        formatter: FlowerLabelFormatter,
    ): String = if (nodeId.startsWith("special")) {
        formatter.specialNodeLabel(colorLabel, speciesName)
    } else {
        formatter.hybridNodeLabel(colorLabel, speciesName)
    }

    private fun formatPoolFormulaSummary(pool: Map<String, Double>): String {
        if (pool.size == 1) return alleleFormula(pool.keys.first())
        return pool.entries
            .sortedByDescending { it.value }
            .joinToString(" / ") { (gene, p) -> "${alleleFormula(gene)} (${formatPercent(p)})" }
    }

    private fun candidatePools(variant: ParentVariant): List<Map<String, Double>> =
        when (variant.source) {
            is ParentSource.Unknown -> variant.genotypes.keys.sorted().map { mapOf(it to 1.0) }
            is ParentSource.Seed, is ParentSource.BredNode -> listOf(variant.genotypes)
        }

    private fun resolveSourceInternal(
        speciesId: String,
        sourceRef: String,
        species: FlowerSpecies,
        phenotypes: PhenotypeTable,
        memo: HashMap<String, Map<String, Double>>,
        visiting: HashSet<String>,
    ): Map<String, Double> {
        memo[sourceRef]?.let { return it }
        if (sourceRef.startsWith("seed:")) {
            val color = sourceRef.removePrefix("seed:")
            val gene = species.seeds[color]
                ?: throw IllegalArgumentException("Missing seed source for $speciesId: $sourceRef")
            return mapOf(gene to 1.0).also { memo[sourceRef] = it }
        }
        require(visiting.add(sourceRef)) { "Cyclic reference in breeding graph: $sourceRef" }
        val node = species.nodes[sourceRef]
            ?: throw IllegalArgumentException("Missing breeding node for $speciesId: $sourceRef")
        require(node.parents.size == 2) { "Node $sourceRef must have 2 parents" }
        val poolA = resolveSourceInternal(speciesId, node.parents[0], species, phenotypes, memo, visiting)
        val poolB = resolveSourceInternal(speciesId, node.parents[1], species, phenotypes, memo, visiting)
        visiting.remove(sourceRef)

        val offspring = crossPools(poolA, poolB)
        val table = phenotypes[speciesId]
            ?: throw IllegalArgumentException("Unknown species phenotype table: $speciesId")
        val matching = offspring.filterKeys { gene -> table[gene] == node.color }
        val total = matching.values.sum()
        require(total > 0.0) { "Node $sourceRef cannot produce color ${node.color}" }
        val normalized = matching.mapValues { (_, p) -> p / total }
        memo[sourceRef] = normalized
        return normalized
    }

    private fun crossLocus(a: Char, b: Char): Map<Char, Double> = when {
        a == '0' && b == '0' -> mapOf('0' to 1.0)
        (a == '0' && b == '1') || (a == '1' && b == '0') -> mapOf('0' to 0.5, '1' to 0.5)
        (a == '0' && b == '2') || (a == '2' && b == '0') -> mapOf('1' to 1.0)
        a == '1' && b == '1' -> mapOf('0' to 0.25, '1' to 0.5, '2' to 0.25)
        (a == '1' && b == '2') || (a == '2' && b == '1') -> mapOf('1' to 0.5, '2' to 0.5)
        a == '2' && b == '2' -> mapOf('2' to 1.0)
        else -> throw IllegalArgumentException("Invalid allele pair: $a × $b")
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = a
        var y = b
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }
}
