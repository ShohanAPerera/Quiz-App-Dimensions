package com.idea.quizapp.utils

import android.content.Context
import com.idea.quizapp.R

object AnalyticsHelper {

    data class AnalyticsResult(
        val archetypeName: String,
        val archetypeDescription: String,
        val strengths: List<String>,
        val weaknesses: List<String>,
        val spectrumPosition: Float, // -100 (Left) to +100 (Right)
        val spectrumLabel: String,
        val spectrumAnalysis: String,
        val recommendations: List<String>
    )

    fun analyzeResults(category: String, scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        return when (category) {
            "Politics" -> analyzePoliticalResults(scores, totalQuestions)
            "Technology" -> analyzeTechnologyResults(scores, totalQuestions)
            "Economic"-> analyzeEconomicResults(scores, totalQuestions)
            "Religion" -> analyzeReligiousResults(scores, totalQuestions)
            "Physics" -> analyzePhysicsResults(scores, totalQuestions)
            "Law" -> analyzeLawResults(scores, totalQuestions)
            else -> analyzeGenericResults(scores, totalQuestions)
        }
    }

    private fun analyzePhysicsResults(scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        val dominant = scores.maxByOrNull { it.value }?.key ?: "Balanced"
        val percentage = (scores[dominant] ?: 0) * 100 / totalQuestions

        // Archetype Analysis
        val archetype = when (dominant) {
            "Materialist" -> ArchetypeData.PHYSICS_MATERIALIST
            "Idealist" -> ArchetypeData.PHYSICS_IDEALIST
            "Mathematical" -> ArchetypeData.PHYSICS_MATHEMATICAL
            "Simulationist" -> ArchetypeData.PHYSICS_SIMULATIONIST
            "Sceptic" -> ArchetypeData.PHYSICS_SCEPTIC
            else -> ArchetypeData.PHYSICS_BALANCED
        }

        // Spectrum: Physical Reality (Materialist) vs Consciousness/Mind Reality (Idealist)
        val physicalRealityScore = scores.getOrDefault("Materialist", 0) +
                scores.getOrDefault("Simulationist", 0)
        val mindRealityScore = scores.getOrDefault("Idealist", 0) +
                scores.getOrDefault("Mathematical", 0)
        val total = physicalRealityScore + mindRealityScore

        val spectrumPosition = if (total > 0) {
            ((mindRealityScore - physicalRealityScore).toFloat() / total) * 100
        } else 0f

        val spectrumLabel = when {
            spectrumPosition < -33 -> "Physicalist"
            spectrumPosition > 33 -> "Consciousness-First"
            else -> "Balanced"
        }

        val spectrumAnalysis = when (spectrumLabel) {
            "Physicalist" -> "You believe reality is fundamentally physical. Consciousness and mind emerge from material processes."
            "Consciousness-First" -> "You see consciousness or mind as primary to reality, with the physical world being secondary."
            "Balanced" -> "You balance physical and non-physical approaches to understanding reality."
            else -> "Your perspective on reality balances multiple philosophical approaches."
        }

        // Alternative axis: Certainty vs Doubt (for spectrum display)
        val certaintyScore = scores.getOrDefault("Materialist", 0) +
                scores.getOrDefault("Mathematical", 0)
        val doubtScore = scores.getOrDefault("Sceptic", 0) +
                scores.getOrDefault("Idealist", 0) +
                scores.getOrDefault("Simulationist", 0)

        val certaintyVsDoubt = if (certaintyScore + doubtScore > 0) {
            ((certaintyScore - doubtScore).toFloat() / (certaintyScore + doubtScore)) * 100
        } else 0f

        // Recommendations
        val recommendations = when (dominant) {
            "Materialist" -> listOf(
                "Read 'The Character of Physical Law' by Richard Feynman",
                "Study neurophilosophy and consciousness research",
                "Explore reductionist approaches in physics"
            )
            "Idealist" -> listOf(
                "Read 'The Conscious Mind' by David Chalmers",
                "Study philosophy of mind and panpsychism",
                "Explore Eastern philosophical traditions"
            )
            "Mathematical" -> listOf(
                "Read 'Our Mathematical Universe' by Max Tegmark",
                "Study mathematical physics and structural realism",
                "Explore Platonism in mathematics"
            )
            "Simulationist" -> listOf(
                "Read 'Superintelligence' by Nick Bostrom",
                "Study digital physics and computational theories",
                "Explore transhumanist and futurist literature"
            )
            "Sceptic" -> listOf(
                "Read 'The Structure of Scientific Revolutions' by Thomas Kuhn",
                "Study epistemology and philosophy of science",
                "Explore instrumentalist approaches to science"
            )
            else -> listOf(
                "Read 'The Fabric of Reality' by David Deutsch",
                "Study philosophy of physics overview courses",
                "Explore multiple interpretations of quantum mechanics"
            )
        }

        return AnalyticsResult(
            archetypeName = archetype.name,
            archetypeDescription = archetype.description,
            strengths = archetype.strengths,
            weaknesses = archetype.weaknesses,
            spectrumPosition = spectrumPosition,
            spectrumLabel = spectrumLabel,
            spectrumAnalysis = spectrumAnalysis,
            recommendations = recommendations
        )
    }

    private fun analyzeLawResults(scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        val dominant = scores.maxByOrNull { it.value }?.key ?: "Balanced"
        val percentage = (scores[dominant] ?: 0) * 100 / totalQuestions

        // Archetype Analysis
        val archetype = when (dominant) {
            "Legal Positivist" -> ArchetypeData.LEGAL_POSITIVIST
            "Natural Law Theorist" -> ArchetypeData.LEGAL_NATURAL_LAW
            "Legal Realist" -> ArchetypeData.LEGAL_REALIST
            "Restorative Justice" -> ArchetypeData.LEGAL_RESTORATIVE
            "Marxist" -> ArchetypeData.LEGAL_MARXIST
            else -> ArchetypeData.LEGAL_BALANCED
        }

        // Spectrum: Formalist (Positivist/Marxist) vs Moralist (Natural/Restorative)
        // Note: Marxist is placed on the formalist side as it's also systematic/critical of current law
        val formalistScore = scores.getOrDefault("Legal Positivist", 0) + scores.getOrDefault("Marxist", 0)
        val moralistScore = scores.getOrDefault("Natural Law Theorist", 0) + scores.getOrDefault("Restorative Justice", 0)
        val total = formalistScore + moralistScore

        val spectrumPosition = if (total > 0) {
            ((moralistScore - formalistScore).toFloat() / total) * 100
        } else 0f

        val spectrumLabel = when {
            spectrumPosition < -33 -> "Formalist"
            spectrumPosition > 33 -> "Moralist"
            else -> "Pragmatist"
        }

        val spectrumAnalysis = when (spectrumLabel) {
            "Formalist" -> "You emphasize legal procedure and systematic analysis over moral considerations."
            "Moralist" -> "You prioritize ethical principles and justice outcomes over strict legal formalism."
            "Pragmatist" -> "You balance legal rules with practical consequences and real-world outcomes."
            else -> "Your legal perspective balances multiple approaches to justice."
        }

        // Alternative spectrum: Individual vs Community focus
        val individualScore = scores.getOrDefault("Legal Positivist", 0) + scores.getOrDefault("Natural Law Theorist", 0)
        val communityScore = scores.getOrDefault("Restorative Justice", 0) + scores.getOrDefault("Marxist", 0)
        val realistScore = scores.getOrDefault("Legal Realist", 0)

        val individualVsCommunity = if (individualScore + communityScore > 0) {
            ((communityScore - individualScore).toFloat() / (individualScore + communityScore)) * 100
        } else 0f

        // Recommendations
        val recommendations = when (dominant) {
            "Legal Positivist" -> listOf(
                "Read 'The Concept of Law' by H.L.A. Hart",
                "Study constitutional law and legal formalism",
                "Explore analytical jurisprudence and legal positivism"
            )
            "Natural Law Theorist" -> listOf(
                "Read works by Thomas Aquinas or John Finnis",
                "Study moral philosophy and ethics in law",
                "Explore human rights law and constitutional principles"
            )
            "Legal Realist" -> listOf(
                "Read works by Oliver Wendell Holmes Jr. or Karl Llewellyn",
                "Study judicial behavior and legal sociology",
                "Explore law and economics approaches"
            )
            "Restorative Justice" -> listOf(
                "Read 'The Little Book of Restorative Justice' by Howard Zehr",
                "Study alternative dispute resolution methods",
                "Explore community justice programs and victim-offender mediation"
            )
            "Marxist" -> listOf(
                "Read 'The Marx-Engels Reader' or works by Evgeny Pashukanis",
                "Study critical legal studies and law & society",
                "Explore post-colonial legal theory and abolitionist perspectives"
            )
            else -> listOf(
                "Read 'Introduction to Jurisprudence' by various authors",
                "Study different schools of legal philosophy",
                "Explore comparative legal systems and their philosophical foundations"
            )
        }

        return AnalyticsResult(
            archetypeName = archetype.name,
            archetypeDescription = archetype.description,
            strengths = archetype.strengths,
            weaknesses = archetype.weaknesses,
            spectrumPosition = spectrumPosition,
            spectrumLabel = spectrumLabel,
            spectrumAnalysis = spectrumAnalysis,
            recommendations = recommendations
        )
    }

    private fun analyzeReligiousResults(scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        val dominant = scores.maxByOrNull { it.value }?.key ?: "Balanced"
        val percentage = (scores[dominant] ?: 0) * 100 / totalQuestions

        // Archetype Analysis
        val archetype = when (dominant) {
            "Theism" -> ArchetypeData.RELIGIOUS_THEIST
            "Atheism" -> ArchetypeData.RELIGIOUS_ATHEIST
            "Agnosticism" -> ArchetypeData.RELIGIOUS_AGNOSTIC
            "Humanism" -> ArchetypeData.RELIGIOUS_HUMANIST
            "Pantheism" -> ArchetypeData.RELIGIOUS_PANTHEIST
            else -> ArchetypeData.RELIGIOUS_BALANCED
        }

        val leftScore = scores.getOrDefault("Theism", 0) + scores.getOrDefault("Pantheism", 0)
        val rightScore = scores.getOrDefault("Atheism", 0) + scores.getOrDefault("Humanism", 0)
        val total = leftScore + rightScore
        val spectrumPosition = if (total > 0) {
            ((rightScore - leftScore).toFloat() / total) * 100
        } else 0f

        val spectrumLabel = when {
            spectrumPosition < -33 -> "Theism"
            spectrumPosition > 33 -> "Atheism"
            else -> "Agnosticism"
        }

        val spectrumAnalysis = when (spectrumLabel) {
            "Theism" -> "You lean toward believing purpose and meaning come from a divine source or higher power."
            "Atheism" -> "You lean toward believing purpose is created by humans rather than given by a deity."
            "Agnosticism" -> "You are uncertain about the source of ultimate purpose and meaning."
            else -> "Your perspective on ultimate purpose is balanced between different worldviews."
        }

        // Government Intervention vs Market Freedom Spectrum
        val interventionScore = scores.getOrDefault("Theism", 0) + scores.getOrDefault("Pantheism", 0)
        val marketScore = scores.getOrDefault("Atheism", 0) + scores.getOrDefault("Humanism", 0)
        val minimalistScore = scores.getOrDefault("Agnosticism", 0)

        val interventionVsMarket = if (interventionScore + marketScore > 0) {
            ((marketScore - interventionScore).toFloat() / (interventionScore + marketScore)) * 100
        } else 0f

        // Recommendations
        val recommendations = when (dominant) {
            "Theism" -> listOf(
                "Read 'Mere Christianity' by C.S. Lewis",
                "Study comparative religion and theology",
                "Explore different religious traditions and their views on divine purpose"
            )
            "Atheism" -> listOf(
                "Read 'The God Delusion' by Richard Dawkins",
                "Study secular humanism and scientific materialism",
                "Explore existential philosophy and creating meaning without God"
            )
            "Agnosticism" -> listOf(
                "Read 'Why I Am Not a Christian' by Bertrand Russell",
                "Study epistemology and philosophy of religion",
                "Explore traditions that embrace uncertainty and open questioning"
            )
            "Humanism" -> listOf(
                "Read 'Humanist Manifesto' by various authors",
                "Study secular ethics and human rights philosophy",
                "Explore movements focused on human progress and well-being"
            )
            "Pantheism" -> listOf(
                "Read works by Baruch Spinoza or Albert Einstein's views on religion",
                "Study nature-based spirituality and ecological consciousness",
                "Explore traditions that see the divine in the natural world"
            )
            else -> listOf(
                "Read 'The Varieties of Religious Experience' by William James",
                "Study different philosophical approaches to meaning and purpose",
                "Explore multiple perspectives on ultimate questions"
            )
        }

        return AnalyticsResult(
            archetypeName = archetype.name,
            archetypeDescription = archetype.description,
            strengths = archetype.strengths,
            weaknesses = archetype.weaknesses,
            spectrumPosition = spectrumPosition,
            spectrumLabel = spectrumLabel,
            spectrumAnalysis = spectrumAnalysis,
            recommendations = recommendations
        )
    }

    private fun analyzeEconomicResults(scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        val dominant = scores.maxByOrNull { it.value }?.key ?: "Balanced"
        val percentage = (scores[dominant] ?: 0) * 100 / totalQuestions

        // Archetype Analysis
        val archetype = when (dominant) {
            "Capitalism" -> ArchetypeData.ECONOMIC_CAPITALIST
            "Socialism" -> ArchetypeData.ECONOMIC_SOCIALIST
            "Keynesian" -> ArchetypeData.ECONOMIC_KEYNESIAN
            "Free-Market" -> ArchetypeData.ECONOMIC_FREE_MARKET
            "Minimalism" -> ArchetypeData.ECONOMIC_MINIMALIST
            else -> ArchetypeData.ECONOMIC_BALANCED
        }

        // Spectrum Analysis - Economic Left vs Right
        // Capitalism and Free-Market are right-leaning, Socialism and Keynesian are left-leaning
        val leftScore = scores.getOrDefault("Socialism", 0) + scores.getOrDefault("Keynesian", 0)
        val rightScore = scores.getOrDefault("Capitalism", 0) + scores.getOrDefault("Free-Market", 0)
        val total = leftScore + rightScore
        val spectrumPosition = if (total > 0) {
            ((rightScore - leftScore).toFloat() / total) * 100
        } else 0f

        val spectrumLabel = when {
            spectrumPosition < -33 -> "Left Economic"
            spectrumPosition > 33 -> "Right Economic"
            else -> "Mixed Economic"
        }

        val spectrumAnalysis = when (spectrumLabel) {
            "Left Economic" -> "You lean towards economic intervention and social welfare policies."
            "Right Economic" -> "You lean towards free markets and limited government intervention."
            else -> "You have a balanced perspective on economic intervention vs. free markets."
        }

        // Government Intervention vs Market Freedom Spectrum
        val interventionScore = scores.getOrDefault("Socialism", 0) + scores.getOrDefault("Keynesian", 0)
        val marketScore = scores.getOrDefault("Capitalism", 0) + scores.getOrDefault("Free-Market", 0)
        val minimalistScore = scores.getOrDefault("Minimalism", 0)

        val interventionVsMarket = if (interventionScore + marketScore > 0) {
            ((marketScore - interventionScore).toFloat() / (interventionScore + marketScore)) * 100
        } else 0f

        // Recommendations
        val recommendations = when (dominant) {
            "Capitalism" -> listOf(
                "Read 'The Wealth of Nations' by Adam Smith",
                "Study free market principles and entrepreneurship",
                "Explore Austrian School economics"
            )
            "Socialism" -> listOf(
                "Read 'Capital in the Twenty-First Century' by Thomas Piketty",
                "Study economic equality and worker cooperatives",
                "Explore social democracy and welfare states"
            )
            "Keynesian" -> listOf(
                "Read 'The General Theory of Employment, Interest and Money' by Keynes",
                "Study fiscal policy and economic stimulus",
                "Explore modern monetary theory"
            )
            "Free-Market" -> listOf(
                "Read 'Capitalism and Freedom' by Milton Friedman",
                "Study deregulation and market efficiency",
                "Explore libertarian economic theory"
            )
            "Minimalism" -> listOf(
                "Read 'The Simple Life' or minimal economic footprint literature",
                "Study degrowth economics and sustainability",
                "Explore voluntary simplicity movements"
            )
            else -> listOf(
                "Read 'Economics in One Lesson' by Henry Hazlitt",
                "Study comparative economic systems",
                "Explore multiple economic perspectives"
            )
        }

        return AnalyticsResult(
            archetypeName = archetype.name,
            archetypeDescription = archetype.description,
            strengths = archetype.strengths,
            weaknesses = archetype.weaknesses,
            spectrumPosition = spectrumPosition,
            spectrumLabel = spectrumLabel,
            spectrumAnalysis = spectrumAnalysis,
            recommendations = recommendations
        )
    }

    private fun analyzePoliticalResults(scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        val dominant = scores.maxByOrNull { it.value }?.key ?: "Balanced"
        val percentage = (scores[dominant] ?: 0) * 100 / totalQuestions

        // Archetype Analysis
        val archetype = when (dominant) {
            "Liberal" -> ArchetypeData.POLITICAL_LIBERAL
            "Conservative" -> ArchetypeData.POLITICAL_CONSERVATIVE
            "Libertarian" -> ArchetypeData.POLITICAL_LIBERTARIAN
            "Socialist" -> ArchetypeData.POLITICAL_SOCIALIST
            "Anarchist" -> ArchetypeData.POLITICAL_ANARCHIST
            else -> ArchetypeData.POLITICAL_BALANCED
        }

        // Spectrum Analysis
        val leftScore = scores.getOrDefault("Liberal", 0) + scores.getOrDefault("Socialist", 0)
        val rightScore = scores.getOrDefault("Conservative", 0) + scores.getOrDefault("Libertarian", 0)
        val total = leftScore + rightScore
        val spectrumPosition = if (total > 0) {
            ((rightScore - leftScore).toFloat() / total) * 100
        } else 0f

        val spectrumLabel = when {
            spectrumPosition < -33 -> "Interventionist"
            spectrumPosition > 33 -> "Free-Market"
            else -> "Mixed Economy"
        }

        val spectrumAnalysis = when (spectrumLabel) {
            "Left" -> "You lean towards progressive and egalitarian values."
            "Right" -> "You lean towards conservative and traditional values."
            else -> "You have a balanced perspective between left and right."
        }

        // Recommendations
        val recommendations = when (dominant) {
            "Liberal" -> listOf("Read 'A Theory of Justice' by John Rawls", "Explore Social Justice topics")
            "Conservative" -> listOf("Read 'Reflections on the Revolution in France' by Burke", "Study Traditional Values")
            "Libertarian" -> listOf("Read 'The Road to Serfdom' by Hayek", "Explore Free Market Economics")
            "Socialist" -> listOf("Read 'The Communist Manifesto' by Marx", "Study Economic Equality")
            "Anarchist" -> listOf("Read 'Anarchy' by Malatesta", "Explore Anti-Authoritarianism")
            else -> listOf("Read 'Political Ideologies: An Introduction'", "Explore Multiple Perspectives")
        }

        return AnalyticsResult(
            archetypeName = archetype.name,
            archetypeDescription = archetype.description,
            strengths = archetype.strengths,
            weaknesses = archetype.weaknesses,
            spectrumPosition = spectrumPosition,
            spectrumLabel = spectrumLabel,
            spectrumAnalysis = spectrumAnalysis,
            recommendations = recommendations
        )
    }

    private fun analyzeTechnologyResults(scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        val dominant = scores.maxByOrNull { it.value }?.key ?: "Balanced"
        val percentage = (scores[dominant] ?: 0) * 100 / totalQuestions

        // Archetype Analysis
        val archetype = when (dominant) {
            "Transhumanist" -> ArchetypeData.TECHNOLOGY_TRANSHUMANIST
            "Luddite" -> ArchetypeData.TECHNOLOGY_LUDDITE
            "Scientist" -> ArchetypeData.TECHNOLOGY_SCIENTIST
            "Postmodernist" -> ArchetypeData.TECHNOLOGY_POSTMODERNIST
            "Environmentalist" -> ArchetypeData.TECHNOLOGY_ENVIRONMENTALIST
            else -> ArchetypeData.TECHNOLOGY_BALANCED
        }

        // Technology Spectrum Analysis
        // Left = Tech-Skeptic (Luddite, Environmentalist), Right = Tech-Enthusiast (Transhumanist, Scientist)
        val leftScore = scores.getOrDefault("Luddite", 0) + scores.getOrDefault("Environmentalist", 0)
        val rightScore = scores.getOrDefault("Transhumanist", 0) + scores.getOrDefault("Scientist", 0)
        val total = leftScore + rightScore
        val spectrumPosition = if (total > 0) {
            ((rightScore - leftScore).toFloat() / total) * 100
        } else 0f

        val spectrumLabel = when {
            spectrumPosition < -33 -> "Tech-Skeptic"
            spectrumPosition > 33 -> "Tech-Enthusiast"
            else -> "Tech-Moderate"
        }

        val spectrumAnalysis = when (spectrumLabel) {
            "Tech-Skeptic" -> "You're cautious about technology's impact on society and nature."
            "Tech-Enthusiast" -> "You're optimistic about technology's potential for human progress."
            else -> "You have a balanced perspective on technological advancement."
        }

        // Recommendations
        val recommendations = when (dominant) {
            "Transhumanist" -> listOf(
                "Read 'The Singularity is Near' by Ray Kurzweil",
                "Explore biohacking and human enhancement ethics"
            )
            "Luddite" -> listOf(
                "Read 'Technopoly' by Neil Postman",
                "Study traditional skills and low-tech living"
            )
            "Scientist" -> listOf(
                "Read 'The Structure of Scientific Revolutions' by Thomas Kuhn",
                "Explore evidence-based technology assessment"
            )
            "Postmodernist" -> listOf(
                "Read 'Simulacra and Simulation' by Jean Baudrillard",
                "Study critical theory and technology's social construction"
            )
            "Environmentalist" -> listOf(
                "Read 'The Uninhabitable Earth' by David Wallace-Wells",
                "Explore sustainable technology and circular economy"
            )
            else -> listOf(
                "Read 'The Second Machine Age' by Erik Brynjolfsson",
                "Explore diverse perspectives on technology's impact"
            )
        }

        return AnalyticsResult(
            archetypeName = archetype.name,
            archetypeDescription = archetype.description,
            strengths = archetype.strengths,
            weaknesses = archetype.weaknesses,
            spectrumPosition = spectrumPosition,
            spectrumLabel = spectrumLabel,
            spectrumAnalysis = spectrumAnalysis,
            recommendations = recommendations
        )
    }

    private fun analyzeGenericResults(scores: Map<String, Int>, totalQuestions: Int): AnalyticsResult {
        val dominant = scores.maxByOrNull { it.value }?.key ?: "Balanced"

        return AnalyticsResult(
            archetypeName = "Balanced Thinker",
            archetypeDescription = "You have a well-rounded perspective on this topic.",
            strengths = listOf("Open-minded", "Adaptable"),
            weaknesses = listOf("May lack strong convictions"),
            spectrumPosition = 0f,
            spectrumLabel = "Centrist",
            spectrumAnalysis = "You have a balanced view on this topic.",
            recommendations = listOf("Explore different perspectives", "Read introductory materials")
        )
    }
}