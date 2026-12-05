package com.devil.acnhandbook.model

import kotlinx.serialization.Serializable

/** A resolved flower colour, for example `["蓝", "#588ade"]` in the source snapshot. */
@Serializable
data class FlowerColor(
    val label: String,
    val hex: String,
)

@Serializable
data class FlowerNode(
    val color: String,
    val parents: List<String> = emptyList(),
)

@Serializable
data class FlowerSpecies(
    val name: String,
    val en: String? = null,
    val icon: String? = null,
    val seeds: Map<String, String> = emptyMap(),
    val targets: List<String> = emptyList(),
    val nodes: Map<String, FlowerNode> = emptyMap(),
)

/**
 * `flowers.json` stores colours as two element arrays (`["蓝", "#588ade"]`), so the catalog keeps
 * the raw arrays and exposes them through [color].
 */
@Serializable
data class FlowerCatalog(
    val colors: Map<String, List<String>> = emptyMap(),
    val species: Map<String, FlowerSpecies> = emptyMap(),
) {
    fun color(key: String): FlowerColor? {
        val parts = colors[key] ?: return null
        val label = parts.getOrNull(0) ?: return null
        val hex = parts.getOrNull(1) ?: return null
        return FlowerColor(label, hex)
    }
}

/** `phenotypes.json` maps a species to a gene code to a colour name. */
typealias PhenotypeTable = Map<String, Map<String, String>>

@Serializable
data class ScientificNameGroups(
    val fish: List<String> = emptyList(),
    val bug: List<String> = emptyList(),
    val sea: List<String> = emptyList(),
)

@Serializable
data class ScientificNameTable(
    val names: ScientificNameGroups = ScientificNameGroups(),
) {
    val fish: List<String> get() = names.fish
    val bug: List<String> get() = names.bug
    val sea: List<String> get() = names.sea

    fun forCritter(kind: String, num: Int): String? {
        val list = when (kind) {
            "fish" -> names.fish
            "bug" -> names.bug
            "sea" -> names.sea
            else -> emptyList()
        }
        return list.getOrNull(num - 1)
    }
}
