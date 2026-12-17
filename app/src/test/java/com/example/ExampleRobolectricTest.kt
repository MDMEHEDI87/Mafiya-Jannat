package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.model.ProposalChoice
import com.example.model.StoryCatalog
import com.example.ui.scenes.SceneContentRouter
import com.example.ui.theme.JasminePromiseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app name matches confirmed launcher title`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("A Possibility", context.getString(R.string.app_name))
    }

    @Test
    fun `story catalog contains ten distinct scenes with valid resources`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(10, StoryCatalog.scenes.size)
        val compositions = StoryCatalog.scenes.map { it.composition }.toSet()
        assertEquals(10, compositions.size)

        StoryCatalog.scenes.forEach { scene ->
            assertTrue(context.getString(scene.headlineRes).isNotBlank())
            scene.bodyResList.forEach { bodyRes ->
                assertTrue(context.getString(bodyRes).isNotBlank())
            }
        }
    }

    @Test
    fun `scene 9 displays all three equal choice buttons and routes to ending`() {
        var chosen: ProposalChoice = ProposalChoice.NONE
        val scene9 = StoryCatalog.scenes.first { it.sceneNumber == 9 }

        composeRule.setContent {
            JasminePromiseTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SceneContentRouter(
                        scene = scene9,
                        selectedChoice = ProposalChoice.NONE,
                        hapticsEnabled = false,
                        reducedMotion = true,
                        onAdvance = {},
                        onSelectChoice = { chosen = it },
                        onShareReply = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("choice_yes_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("choice_no_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("choice_more_time_button").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("choice_more_time_button").performClick()
        assertEquals(ProposalChoice.MORE_TIME, chosen)
    }

    @Test
    fun `scene 10 ending B displays respectful honesty without retry prompt`() {
        val scene10 = StoryCatalog.scenes.first { it.sceneNumber == 10 }

        composeRule.setContent {
            JasminePromiseTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SceneContentRouter(
                        scene = scene10,
                        selectedChoice = ProposalChoice.NO,
                        hapticsEnabled = false,
                        reducedMotion = true,
                        onAdvance = {},
                        onSelectChoice = {},
                        onShareReply = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("THANK YOU FOR YOUR HONESTY").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mehedi Hasan").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("share_reply_button").performScrollTo().assertIsDisplayed()
    }
}
