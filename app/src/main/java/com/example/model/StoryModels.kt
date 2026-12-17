package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class ProposalChoice(val storageKey: String) {
    NONE("none"),
    YES("yes"),
    NO("no"),
    MORE_TIME("more_time");

    companion object {
        fun fromStorageKey(value: String?): ProposalChoice =
            entries.firstOrNull { it.storageKey == value } ?: NONE
    }
}

enum class SceneComposition {
    AWAKENING,
    CONNECTION,
    CURIOSITY,
    GARDEN_VINES,
    SPOTLIGHT_BLOOM,
    HORIZON_STARS,
    FLORAL_ARCH,
    QUIET_HONESTY,
    PROPOSAL_GARDEN,
    ENDING_BLOOM,
}

data class StoryScene(
    val sceneNumber: Int,
    @StringRes val eyebrowRes: Int?,
    @StringRes val headlineRes: Int,
    val bodyResList: List<Int>,
    @StringRes val revealNameRes: Int? = null,
    @StringRes val revealSubtitleRes: Int? = null,
    @StringRes val primaryButtonRes: Int? = null,
    val composition: SceneComposition,
)

data class TouchBurst(
    val id: Long,
    val x: Float,
    val y: Float,
    val createdAtMillis: Long,
    val seed: Int,
)

object StoryCatalog {
    val scenes: List<StoryScene> = listOf(
        StoryScene(
            sceneNumber = 1,
            eyebrowRes = null,
            headlineRes = R.string.scene1_headline,
            bodyResList = listOf(R.string.scene1_body),
            revealNameRes = R.string.scene1_reveal_name,
            revealSubtitleRes = R.string.scene1_reveal_subtitle,
            primaryButtonRes = R.string.scene1_button,
            composition = SceneComposition.AWAKENING,
        ),
        StoryScene(
            sceneNumber = 2,
            eyebrowRes = R.string.scene2_eyebrow,
            headlineRes = R.string.scene2_headline,
            bodyResList = listOf(
                R.string.scene2_body_1,
                R.string.scene2_body_2,
                R.string.scene2_body_3,
            ),
            primaryButtonRes = R.string.scene2_button,
            composition = SceneComposition.CONNECTION,
        ),
        StoryScene(
            sceneNumber = 3,
            eyebrowRes = R.string.scene3_eyebrow,
            headlineRes = R.string.scene3_headline,
            bodyResList = listOf(
                R.string.scene3_body_1,
                R.string.scene3_body_2,
                R.string.scene3_body_3,
            ),
            primaryButtonRes = R.string.scene3_button,
            composition = SceneComposition.CURIOSITY,
        ),
        StoryScene(
            sceneNumber = 4,
            eyebrowRes = R.string.scene4_eyebrow,
            headlineRes = R.string.scene4_headline,
            bodyResList = listOf(
                R.string.scene4_body_1,
                R.string.scene4_body_2,
                R.string.scene4_body_3,
            ),
            primaryButtonRes = R.string.scene4_button,
            composition = SceneComposition.GARDEN_VINES,
        ),
        StoryScene(
            sceneNumber = 5,
            eyebrowRes = R.string.scene5_eyebrow,
            headlineRes = R.string.scene5_headline,
            bodyResList = listOf(
                R.string.scene5_body_1,
                R.string.scene5_body_2,
                R.string.scene5_body_3,
            ),
            primaryButtonRes = R.string.scene5_button,
            composition = SceneComposition.SPOTLIGHT_BLOOM,
        ),
        StoryScene(
            sceneNumber = 6,
            eyebrowRes = R.string.scene6_eyebrow,
            headlineRes = R.string.scene6_headline,
            bodyResList = listOf(
                R.string.scene6_body_1,
                R.string.scene6_body_2,
                R.string.scene6_body_3,
            ),
            primaryButtonRes = R.string.scene6_button,
            composition = SceneComposition.HORIZON_STARS,
        ),
        StoryScene(
            sceneNumber = 7,
            eyebrowRes = R.string.scene7_eyebrow,
            headlineRes = R.string.scene7_headline,
            bodyResList = listOf(
                R.string.scene7_body_1,
                R.string.scene7_body_2,
                R.string.scene7_body_3,
                R.string.scene7_body_4,
            ),
            primaryButtonRes = R.string.scene7_button,
            composition = SceneComposition.FLORAL_ARCH,
        ),
        StoryScene(
            sceneNumber = 8,
            eyebrowRes = R.string.scene8_eyebrow,
            headlineRes = R.string.scene8_headline,
            bodyResList = listOf(
                R.string.scene8_body_1,
                R.string.scene8_body_2,
                R.string.scene8_body_3,
                R.string.scene8_body_4,
            ),
            primaryButtonRes = R.string.scene8_button,
            composition = SceneComposition.QUIET_HONESTY,
        ),
        StoryScene(
            sceneNumber = 9,
            eyebrowRes = R.string.scene9_eyebrow,
            headlineRes = R.string.scene9_headline,
            bodyResList = listOf(
                R.string.scene9_body_1,
                R.string.scene9_body_2,
                R.string.scene9_body_3,
                R.string.scene9_body_4,
            ),
            composition = SceneComposition.PROPOSAL_GARDEN,
        ),
        StoryScene(
            sceneNumber = 10,
            eyebrowRes = null,
            headlineRes = R.string.ending_yes_title,
            bodyResList = emptyList(),
            composition = SceneComposition.ENDING_BLOOM,
        ),
    )
}
