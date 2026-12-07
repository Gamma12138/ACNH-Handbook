package com.devil.acnhandbook.feature.flowers

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import com.devil.acnhandbook.domain.flowers.FlowerLabelFormatter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Locale
import javax.inject.Singleton

fun interface FlowerLabelFormatterFactory {
    fun create(localeKey: String): FlowerLabelFormatter
}

private class AndroidFlowerLabelFormatter(
    private val resources: Resources,
) : FlowerLabelFormatter {

    override fun speciesColorOverride(speciesId: String, color: String): String? =
        if (speciesId == "pansy" && color == "orange") {
            resources.getString(R.string.flowers_pansy_orange_override)
        } else {
            null
        }

    override fun shopSeedLabel(colorLabel: String, speciesName: String): String =
        resources.getString(R.string.flowers_shop_seed_label, colorLabel, speciesName)

    override fun shopSeedDetail(seedGene: String): String =
        resources.getString(R.string.flowers_shop_seed_detail, seedGene)

    override fun specialNodeLabel(colorLabel: String, speciesName: String): String =
        resources.getString(R.string.flowers_special_node_label, colorLabel, speciesName)

    override fun hybridNodeLabel(colorLabel: String, speciesName: String): String =
        resources.getString(R.string.flowers_hybrid_node_label, colorLabel, speciesName)

    override fun unknownSourceLabel(colorLabel: String, speciesName: String): String =
        resources.getString(R.string.flowers_unknown_source_label, colorLabel, speciesName)

    override fun unknownSingleDetail(gene: String): String =
        resources.getString(R.string.flowers_unknown_single_detail, gene)

    override fun unknownMultiDetail(count: Int, colorLabel: String): String =
        resources.getString(R.string.flowers_unknown_multi_detail, count, colorLabel)

    override fun unknownFormulaSummary(firstFormula: String, count: Int): String =
        resources.getString(R.string.flowers_unknown_formula_summary, firstFormula, count)

    override fun goldRoseParentALabel(): String =
        resources.getString(R.string.flowers_gold_rose_parent_a)

    override fun goldRoseParentBLabel(): String =
        resources.getString(R.string.flowers_gold_rose_parent_b)
}

@Module
@InstallIn(SingletonComponent::class)
object FlowersFormatterModule {
    @Provides
    @Singleton
    fun provideFlowerLabelFormatterFactory(
        @ApplicationContext context: Context,
    ): FlowerLabelFormatterFactory = FlowerLabelFormatterFactory { localeKey ->
        val locale = when (localeKey) {
            "zh-Hans" -> Locale.SIMPLIFIED_CHINESE
            "zh-Hant" -> Locale.TRADITIONAL_CHINESE
            "ja" -> Locale.JAPANESE
            "en" -> Locale.US
            else -> Locale.getDefault()
        }
        val config = Configuration(context.resources.configuration).apply {
            setLocale(locale)
        }
        AndroidFlowerLabelFormatter(context.createConfigurationContext(config).resources)
    }
}
