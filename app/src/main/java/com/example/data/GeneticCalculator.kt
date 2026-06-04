package com.example.data

import java.io.Serializable

enum class InheritanceType {
    DOMINANT,
    CO_DOMINANT,
    RECESSIVE,
    INCOMPLETE_DOMINANT
}

data class GeneticGene(
    val name: String,
    val key: String,
    val inheritance: InheritanceType,
    val group: String // "Color", "Pattern", "Structure", etc.
) : Serializable

data class ParentGenotype(
    val geneKey: String,
    val state: GeneState // NONE, HET (Heterozygous), HOMO (Homozygous)
) : Serializable {
    enum class GeneState {
        NONE, HET, HOMO
    }
}

data class BreedingOutcome(
    val morphName: String,
    val probabilityPercent: Double,
    val probabilityFraction: String,
    val genotypes: List<ParentGenotype>,
    val hasNeurologicalRisk: Boolean = false,
    val neurologicalRiskWarning: String? = null,
    val isNonViableLethal: Boolean = false,
    val lethalWarning: String? = null
) : Serializable

object GeneticCalculator {

    // Supported exotic calculator species list
    val supportedSpecies = listOf(
        "Ball Python",
        "Leopard Gecko",
        "Crested Gecko"
    )

    val ballPythonGenes = listOf(
        GeneticGene("Pastel", "pastel", InheritanceType.CO_DOMINANT, "Color/Pattern"),
        GeneticGene("Spider", "spider", InheritanceType.DOMINANT, "Pattern"), // Neuro risk warning!
        GeneticGene("Yellow Belly", "yellow_belly", InheritanceType.CO_DOMINANT, "Color"),
        GeneticGene("Albino", "albino", InheritanceType.RECESSIVE, "Color"),
        GeneticGene("Piebald (Pied)", "pied", InheritanceType.RECESSIVE, "Pattern"),
        GeneticGene("Clown", "clown", InheritanceType.RECESSIVE, "Pattern")
    )

    val leopardGeckoGenes = listOf(
        GeneticGene("Tremper Albino", "tremper", InheritanceType.RECESSIVE, "Color"),
        GeneticGene("Eclipse", "eclipse", InheritanceType.RECESSIVE, "Eyes/Color"),
        GeneticGene("Blizzard", "blizzard", InheritanceType.RECESSIVE, "Patternless"),
        GeneticGene("Murphy Patternless", "murphy", InheritanceType.RECESSIVE, "Patternless")
    )

    val crestedGeckoGenes = listOf(
        GeneticGene("Lily White", "lily_white", InheritanceType.CO_DOMINANT, "Color/Structure") // Homozygous is lethal/non-viable!
    )

    fun getGenesForSpecies(species: String): List<GeneticGene> {
        return when (species) {
            "Ball Python" -> ballPythonGenes
            "Leopard Gecko" -> leopardGeckoGenes
            "Crested Gecko" -> crestedGeckoGenes
            else -> emptyList()
        }
    }

    /**
     * breeding calculations for our exotics!
     * We simulate simple Punnett square combinations for selection.
     */
    fun calculateBreeding(
        species: String,
        maleSelection: List<ParentGenotype>,
        femaleSelection: List<ParentGenotype>
    ): List<BreedingOutcome> {
        val genes = getGenesForSpecies(species)
        if (genes.isEmpty()) return emptyList()

        // Match genes to active state
        val maleMap = maleSelection.associate { it.geneKey to it.state }
        val femaleMap = femaleSelection.associate { it.geneKey to it.state }

        // Start combining Punnett squares. Since each gene behaves independently (Mendelian Genetics),
        // we can combine probabilities.
        // We will generate outcomes based on active genes in parents.
        val activeGeneKeys = (maleMap.keys + femaleMap.keys).filter {
            (maleMap[it] ?: ParentGenotype.GeneState.NONE) != ParentGenotype.GeneState.NONE ||
            (femaleMap[it] ?: ParentGenotype.GeneState.NONE) != ParentGenotype.GeneState.NONE
        }.distinct()

        if (activeGeneKeys.isEmpty()) {
            return listOf(
                BreedingOutcome(
                    morphName = "Wild Type (Normal / Classic)",
                    probabilityPercent = 100.0,
                    probabilityFraction = "1/1",
                    genotypes = emptyList()
                )
            )
        }

        // Generate combinations
        // A single gene Punnett square produces alleles:
        // HET is Aa, HOMO is aa/AA, NONE is AA.
        // Let's model each active gene alleles combination.
        // Each parents contributes 0, 1, or 2 alleles.
        // To keep it clean and robust, we can map:
        // NONE = [n, n] (normal)
        // HET  = [a, n] (mutant + normal)
        // HOMO = [a, a] (mutant + mutant)
        val geneOutcomes = mutableMapOf<String, List<Pair<ParentGenotype.GeneState, Double>>>()

        for (key in activeGeneKeys) {
            val maleState = maleMap[key] ?: ParentGenotype.GeneState.NONE
            val femaleState = femaleMap[key] ?: ParentGenotype.GeneState.NONE

            val maleAlleles = when (maleState) {
                ParentGenotype.GeneState.NONE -> listOf('N', 'N')
                ParentGenotype.GeneState.HET -> listOf('M', 'N')
                ParentGenotype.GeneState.HOMO -> listOf('M', 'M')
            }

            val femaleAlleles = when (femaleState) {
                ParentGenotype.GeneState.NONE -> listOf('N', 'N')
                ParentGenotype.GeneState.HET -> listOf('M', 'N')
                ParentGenotype.GeneState.HOMO -> listOf('M', 'M')
            }

            // Cross: 4 combinations
            val cross = mutableListOf<String>()
            for (m in maleAlleles) {
                for (f in femaleAlleles) {
                    val combined = listOf(m, f).sorted().joinToString("") // e.g. "MN", "MM", "NN"
                    cross.add(combined)
                }
            }

            // Map crossed combinations to target states with probabilities
            val stateProbabilities = cross.groupBy { it }.map { (comb, list) ->
                val state = when (comb) {
                    "MM" -> ParentGenotype.GeneState.HOMO
                    "MN" -> ParentGenotype.GeneState.HET
                    else -> ParentGenotype.GeneState.NONE
                }
                state to (list.size / 4.0)
            }.groupBy { it.first }.map { (state, list) ->
                state to list.sumOf { it.second }
            }

            geneOutcomes[key] = stateProbabilities
        }

        // Cartesian product of gene outcomes to find all combined offspring genotypes
        var combinedOutcomes = listOf(Pair(emptyMap<String, ParentGenotype.GeneState>(), 1.0))

        for ((key, outcomes) in geneOutcomes) {
            val nextList = mutableListOf<Pair<Map<String, ParentGenotype.GeneState>, Double>>()
            for (current in combinedOutcomes) {
                for (out in outcomes) {
                    val newMap = current.first + (key to out.first)
                    val newProb = current.second * out.second
                    nextList.add(newMap to newProb)
                }
            }
            combinedOutcomes = nextList
        }

        // Map combined genotypes to BreedingOutcomes
        val results = combinedOutcomes.map { (stateMap, prob) ->
            val morphParts = mutableListOf<String>()
            var isLethal = false
            var lethalMsg: String? = null
            var hasNeuro = false
            var neuroMsg: String? = null

            val actualGenotypes = mutableListOf<ParentGenotype>()

            for (gene in genes) {
                val state = stateMap[gene.key] ?: ParentGenotype.GeneState.NONE
                if (state == ParentGenotype.GeneState.NONE) continue

                actualGenotypes.add(ParentGenotype(gene.key, state))

                // Lethal checks
                if (species == "Crested Gecko" && gene.key == "lily_white" && state == ParentGenotype.GeneState.HOMO) {
                    isLethal = true
                    lethalMsg = "Lethal homozygous combination ('Super Lily White'). Embryo fails to hatch."
                }

                // Neuro checks
                if (species == "Ball Python" && gene.key == "spider" && state != ParentGenotype.GeneState.NONE) {
                    hasNeuro = true
                    neuroMsg = "Spider gene incorporates congenital head wobble neurological syndrome."
                }

                // Label names based on inheritance rules
                when (gene.inheritance) {
                    InheritanceType.DOMINANT -> {
                        morphParts.add(gene.name)
                    }
                    InheritanceType.CO_DOMINANT -> {
                        if (state == ParentGenotype.GeneState.HOMO) {
                            morphParts.add("Super " + gene.name)
                        } else {
                            morphParts.add(gene.name)
                        }
                    }
                    InheritanceType.RECESSIVE -> {
                        if (state == ParentGenotype.GeneState.HOMO) {
                            morphParts.add(gene.name)
                        } else {
                            morphParts.add("100% Het " + gene.name)
                        }
                    }
                    InheritanceType.INCOMPLETE_DOMINANT -> {
                        if (state == ParentGenotype.GeneState.HOMO) {
                            morphParts.add("Super " + gene.name)
                        } else {
                            morphParts.add(gene.name)
                        }
                    }
                }
            }

            val finalMorphName = if (morphParts.isEmpty()) {
                "Wild Type (Normal / Classic)"
            } else {
                morphParts.joinToString(" ")
            }

            // Build human-readable fraction
            val fraction = reduceToFraction(prob)

            BreedingOutcome(
                morphName = finalMorphName,
                probabilityPercent = prob * 100.0,
                probabilityFraction = fraction,
                genotypes = actualGenotypes,
                hasNeurologicalRisk = hasNeuro,
                neurologicalRiskWarning = neuroMsg,
                isNonViableLethal = isLethal,
                lethalWarning = lethalMsg
            )
        }.groupBy { it.morphName }.map { (name, list) ->
            // Collapse identical morphs
            val totalProb = list.sumOf { it.probabilityPercent }
            val first = list.first()
            BreedingOutcome(
                morphName = name,
                probabilityPercent = totalProb,
                probabilityFraction = reduceToFraction(totalProb / 100.0),
                genotypes = first.genotypes,
                hasNeurologicalRisk = first.hasNeurologicalRisk,
                neurologicalRiskWarning = first.neurologicalRiskWarning,
                isNonViableLethal = first.isNonViableLethal,
                lethalWarning = first.lethalWarning
            )
        }.sortedByDescending { it.probabilityPercent }

        return results
    }

    private fun reduceToFraction(probability: Double): String {
        val tolerance = 0.01
        for (den in 1..64) {
            val numDouble = probability * den
            val numRound = Math.round(numDouble)
            if (Math.abs(numDouble - numRound) < tolerance) {
                if (numRound == 0L) continue
                return "$numRound/$den"
            }
        }
        val percent = Math.round(probability * 100.0)
        return "$percent%"
    }
}
