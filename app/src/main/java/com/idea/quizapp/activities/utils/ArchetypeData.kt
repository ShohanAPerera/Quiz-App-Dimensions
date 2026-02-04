package com.idea.quizapp.utils

data class Archetype(
    val name: String,
    val description: String,
    val strengths: List<String>,
    val weaknesses: List<String>
)

object ArchetypeData {
    val POLITICAL_LIBERAL = Archetype(
        name = "Progressive Thinker",
        description = "You value social justice, equality, and measured government intervention for public welfare.",
        strengths = listOf("Empathetic", "Forward-thinking", "Socially conscious"),
        weaknesses = listOf("May overlook tradition", "Can be overly idealistic")
    )

    val POLITICAL_CONSERVATIVE = Archetype(
        name = "Traditional Guardian",
        description = "You prioritize stability, tradition, and individual responsibility.",
        strengths = listOf("Practical", "Disciplined", "Value-driven"),
        weaknesses = listOf("Resistant to change", "Can be inflexible")
    )

    val POLITICAL_LIBERTARIAN = Archetype(
        name = "Freedom Champion",
        description = "You prioritize individual liberty, minimal government, and free markets.",
        strengths = listOf("Independent", "Self-reliant", "Logical"),
        weaknesses = listOf("Can overlook social needs", "May undervalue community")
    )

    val POLITICAL_SOCIALIST = Archetype(
        name = "Equality Advocate",
        description = "You believe in collective ownership, wealth redistribution, and social equality.",
        strengths = listOf("Community-focused", "Compassionate", "Egalitarian"),
        weaknesses = listOf("May stifle innovation", "Can overlook incentives")
    )

    val POLITICAL_ANARCHIST = Archetype(
        name = "Radical Individualist",
        description = "You reject hierarchical authority and believe in self-governance.",
        strengths = listOf("Independent", "Critical thinker", "Anti-authoritarian"),
        weaknesses = listOf("May be impractical", "Can lack structure")
    )

    val POLITICAL_BALANCED = Archetype(
        name = "Balanced Thinker",
        description = "You have a balanced perspective drawing from multiple ideologies.",
        strengths = listOf("Open-minded", "Adaptable", "Nuanced"),
        weaknesses = listOf("Can be indecisive", "May lack strong convictions")
    )

    val TECHNOLOGY_TRANSHUMANIST = Archetype(
    name = "Transhumanist",
    description = "You embrace radical human enhancement through technology, viewing it as humanity's evolutionary destiny.",
    strengths = listOf("Visionary", "Optimistic", "Forward-thinking", "Embraces change"),
    weaknesses = listOf("Can be unrealistic", "Overlooks ethical concerns", "May dismiss tradition")
    )

    val TECHNOLOGY_LUDDITE = Archetype(
        name = "Luddite",
        description = "You're skeptical of technology's benefits and believe it often causes more harm than good.",
        strengths = listOf("Cautious", "Values human connection", "Critical thinker", "Preserves tradition"),
        weaknesses = listOf("Resistant to progress", "Can be nostalgic", "May overlook benefits")
    )

    val TECHNOLOGY_SCIENTIST = Archetype(
        name = "Scientist",
        description = "You rely on empirical evidence, data, and rational analysis to evaluate technology.",
        strengths = listOf("Rational", "Evidence-based", "Analytical", "Objective"),
        weaknesses = listOf("Can be reductionist", "May ignore values", "Overlooks social context")
    )

    val TECHNOLOGY_POSTMODERNIST = Archetype(
        name = "Postmodernist",
        description = "You question technology's objectivity, viewing it as a social construct that reflects power dynamics.",
        strengths = listOf("Critical thinker", "Context-aware", "Questions assumptions", "Socially conscious"),
        weaknesses = listOf("Can be overly skeptical", "May reject progress", "Relativistic")
    )

    val TECHNOLOGY_ENVIRONMENTALIST = Archetype(
        name = "Environmentalist",
        description = "You evaluate technology through its ecological impact and sustainability, prioritizing the planet's health.",
        strengths = listOf("Holistic thinking", "Sustainable focus", "Future-oriented", "Ethical"),
        weaknesses = listOf("Can be anti-growth", "May ignore human needs", "Overly restrictive")
    )

    val TECHNOLOGY_BALANCED = Archetype(
        name = "Balanced Technologist",
        description = "You have a nuanced perspective on technology, weighing both its promises and perils.",
        strengths = listOf("Balanced", "Pragmatic", "Open-minded", "Adaptable"),
        weaknesses = listOf("Can be indecisive", "Lacks strong convictions", "May compromise too much")
    )

    val ECONOMIC_CAPITALIST = Archetype(
        name = "Capitalist",
        description = "Believes in private ownership, free markets, and profit motive.",
        strengths = listOf("Promotes innovation", "Efficient resource allocation", "Economic growth"),
        weaknesses = listOf("Income inequality", "Market failures", "Short-term focus")
    )

    val ECONOMIC_SOCIALIST = Archetype(
        name = "Socialist",
        description = "Advocates for public ownership, economic equality, and social welfare.",
        strengths = listOf("Reduces inequality", "Social safety nets", "Collective decision-making"),
        weaknesses = listOf("Reduced incentives", "Bureaucracy", "Less innovation")
    )

    val ECONOMIC_KEYNESIAN = Archetype(
        name = "Keynesian",
        description = "Supports government intervention to manage economic cycles.",
        strengths = listOf("Stabilizes economy", "Reduces unemployment", "Manages recessions"),
        weaknesses = listOf("Government debt", "Crowding out", "Political manipulation")
    )

    val ECONOMIC_FREE_MARKET = Archetype(
        name = "Free-Market Advocate",
        description = "Believes markets should operate with minimal government interference.",
        strengths = listOf("Consumer choice", "Competition", "Adaptability"),
        weaknesses = listOf("Externalities", "Monopolies", "Information asymmetry")
    )

    val ECONOMIC_MINIMALIST = Archetype(
        name = "Economic Minimalist",
        description = "Prefers simple living, reduced consumption, and sustainability.",
        strengths = listOf("Sustainability", "Reduced stress", "Environmental benefits"),
        weaknesses = listOf("Limited growth", "Practical challenges", "Economic impact")
    )

    val ECONOMIC_BALANCED = Archetype(
        name = "Economically Balanced",
        description = "Takes a pragmatic approach combining different economic ideas.",
        strengths = listOf("Flexibility", "Practical solutions", "Adaptability"),
        weaknesses = listOf("Inconsistency", "Lack of strong principles", "Compromises")
    )

    val RELIGIOUS_THEIST = Archetype(
        name = "Faithful Seeker",
        description = "Finds ultimate meaning through relationship with the divine.",
        strengths = listOf("Transcendent purpose", "Community connection", "Moral certainty"),
        weaknesses = listOf("Potential for fundamentalism", "May conflict with science", "Can be exclusive")
    )

    val RELIGIOUS_ATHEIST = Archetype(
        name = "Rational Materialist",
        description = "Creates meaning through human reason, science, and earthly experience.",
        strengths = listOf("Logical consistency", "Scientific mindset", "Freedom from dogma"),
        weaknesses = listOf("Existential anxiety", "Can be perceived as nihilistic", "Lacks spiritual consolation")
    )

    val RELIGIOUS_AGNOSTIC = Archetype(
        name = "Honest Doubter",
        description = "Acknowledges the limits of human knowledge about ultimate questions.",
        strengths = listOf("Intellectual honesty", "Skeptical thinking", "Adaptability"),
        weaknesses = listOf("Spiritual confusion", "Inconsistent worldview", "Decision paralysis")
    )

    val RELIGIOUS_HUMANIST = Archetype(
        name = "Earthly Idealist",
        description = "Derives meaning from human achievement, ethics, and social progress.",
        strengths = listOf("Focus on present world", "Empathy and compassion", "Progressive action"),
        weaknesses = listOf("Over-reliance on human ability", "Can be utopian", "Neglects spiritual dimensions")
    )

    val RELIGIOUS_PANTHEIST = Archetype(
        name = "Nature Mystic",
        description = "Experiences the sacred in the interconnected web of all existence.",
        strengths = listOf("Ecological awareness", "Sense of unity", "Aesthetic appreciation"),
        weaknesses = listOf("Abstract concepts", "Limited practical guidance", "Can be passive")
    )
    val RELIGIOUS_BALANCED = Archetype(
        name = "The Integrator",
        description = "Blends elements from multiple religious and philosophical perspectives.",
        strengths = listOf("Open-mindedness", "Nuanced understanding", "Ability to bridge differences"),
        weaknesses = listOf("Potential inconsistency", "Difficulty taking strong stands", "Identity confusion")
    )

    val PHYSICS_MATERIALIST = Archetype(
        name = "The Grounded Physicist",
        description = "You believe reality is fundamentally physical. Consciousness, meaning, and phenomena emerge from matter, energy, and their interactions in spacetime.",
        strengths = listOf("Empirically rigorous", "Parsimonious", "Aligns with mainstream science"),
        weaknesses = listOf("May struggle with 'hard problem' of consciousness", "Can be reductively dismissive of subjective experience")
    )

    val PHYSICS_IDEALIST = Archetype(
        name = "The Conscious Observer",
        description = "You see consciousness as the foundation of reality. The physical world is a manifestation or projection of mind, perception, or collective experience.",
        strengths = listOf("Accounts for first-person experience", "Philosophically deep", "Unifies perception and reality"),
        weaknesses = listOf("Difficult to test empirically", "Can verge on solipsism", "Clashes with physical causation")
    )

    val PHYSICS_MATHEMATICAL = Archetype(
        name = "The Structural Realist",
        description = "You believe reality is abstract mathematical structure. Physical objects and laws are shadows of deeper, purely formal relationships.",
        strengths = listOf("Elegant", "Explains 'unreasonable effectiveness' of math", "Moves beyond naive realism"),
        weaknesses = listOf("Highly abstract", "Raises question of where math 'exists'", "Disconnected from sensory experience")
    )

    val PHYSICS_SIMULATIONIST = Archetype(
        name = "The Codebreaker",
        description = "You suspect reality is fundamentally informational and computational, akin to a simulation or digital process.",
        strengths = listOf("Fits digital age intuition", "Makes testable predictions", "Explains fine-tuning"),
        weaknesses = listOf("Infinite regress problem", "Often conflates metaphor with ontology")
    )

    val PHYSICS_SCEPTIC = Archetype(
        name = "The Pragmatic Modeler",
        description = "You hold that we cannot access ultimate reality—only build useful predictive models. Truth is less important than instrumental success.",
        strengths = listOf("Intellectually humble", "Avoids metaphysical traps", "Focuses on practical knowledge"),
        weaknesses = listOf("May lead to relativism", "Can feel unsatisfying", "Undermines claims of objective truth")
    )

    val PHYSICS_BALANCED = Archetype(
        name = "The Eclectic Philosopher",
        description = "You draw from multiple perspectives on reality, recognizing that different approaches reveal different aspects of truth.",
        strengths = listOf("Flexible", "Nuanced", "Integrative thinking"),
        weaknesses = listOf("May lack clear principles", "Can be indecisive")
    )

    val LEGAL_POSITIVIST = Archetype(
        name = "The Formalist",
        description = "You believe law is defined by what is formally enacted and recognized by legitimate authority. Legal validity comes from proper sources and procedures, not from moral content.",
        strengths = listOf("Clear and predictable", "Respects democratic process", "Separates law from personal morality"),
        weaknesses = listOf("Can justify clearly unjust laws", "May seem amoral or rigid", "Overlooks systemic injustice")
    )

    val LEGAL_NATURAL_LAW = Archetype(
        name = "The Moralist",
        description = "You believe true law must align with universal moral principles and human dignity. An unjust law is not truly law and carries no moral obligation to obey.",
        strengths = listOf("Morally grounded", "Provides higher standards", "Protects human rights inherently"),
        weaknesses = listOf("Moral principles can be subjective", "Can undermine legal certainty", "May encourage civil disobedience")
    )

    val LEGAL_REALIST = Archetype(
        name = "The Pragmatist",
        description = "You focus on what judges and officials actually do, not abstract legal rules. Law is a tool for achieving social goals and resolving disputes practically.",
        strengths = listOf("Practical and outcome-focused", "Adaptable to real-world contexts", "Recognizes judicial discretion"),
        weaknesses = listOf("Unpredictable outcomes", "Can undermine rule of law", "May prioritize efficiency over justice")
    )

    val LEGAL_RESTORATIVE = Archetype(
        name = "The Healer",
        description = "You see law's primary purpose as repairing harm, restoring relationships, and healing communities rather than merely punishing offenders.",
        strengths = listOf("Focuses on healing and restoration", "Empowers victims and communities", "Addresses root causes of conflict"),
        weaknesses = listOf("May not deter future wrongdoing", "Resource intensive", "Difficult to scale in complex cases")
    )

    val LEGAL_MARXIST = Archetype(
        name = "The Critic",
        description = "You view law as an instrument of the ruling class to maintain economic power and social control. True justice requires dismantling oppressive systems.",
        strengths = listOf("Exposes hidden power structures", "Systemic analysis of injustice", "Focuses on material conditions"),
        weaknesses = listOf("Can be overly cynical", "Offers few practical reforms", "Undermines legal legitimacy entirely")
    )

    val LEGAL_BALANCED = Archetype(
        name = "The Eclectic Jurist",
        description = "You draw wisdom from multiple legal traditions, recognizing that different situations call for different approaches to justice.",
        strengths = listOf("Flexible and nuanced", "Integrative thinking", "Adaptable to context"),
        weaknesses = listOf("May lack clear principles", "Can appear indecisive", "Risk of internal contradiction")
    )


}