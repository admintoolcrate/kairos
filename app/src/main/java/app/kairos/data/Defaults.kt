package app.kairos.data

/**
 * Built-in wording. Plain, calm, and free of medical claims or promises.
 *
 * Kairos never tells someone what they are experiencing ("this is a panic attack")
 * or that they are safe: it can't know either. The built-in cards are plain, second-person
 * prompts about breathing, noticing and waiting: no affirmations, nothing to believe.
 * People can replace them with their own words, which may say whatever they choose.
 */
object Defaults {
    val reassuranceCards = listOf(
        "Breathe out slowly. Longer out than in.",
        "You don't have to do anything right now.",
        "Feel your feet on the floor.",
        "Let your shoulders drop.",
        "Name one thing you can see. Then another.",
        "You can call someone. You don't have to explain.",
    )

    val distractions = listOf(
        "Walk around the room",
        "Splash cold water on your face",
        "Text a friend",
        "Name five blue things you can see",
        "Make a cup of tea",
        "Write down what you're feeling",
        "Step outside for some air",
        "Put on a song you love",
    )

    /** Shown one at a time during an urge countdown. */
    val urgeMessages = listOf(
        "Notice where you feel it. Breathe out slowly.",
        "You don't have to act on this. You only have to wait.",
        "This feeling is strong. You don't have to do anything with it.",
        "Notice the urge. You don't have to obey it.",
        "One minute at a time is enough.",
        "Waiting is enough. You're doing it right now.",
        "Let it be here. You can keep waiting.",
    )

    const val disclaimer =
        "Kairos is a self-help tool. It isn't medical care, and it can't diagnose or treat anything. " +
            "If you have chest pain, trouble breathing, or think you may be in danger, " +
            "call your local emergency number now."
}
