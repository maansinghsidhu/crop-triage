package com.northfield.croptriage

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class CropTriageUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun symptomTriageAndIpmLogFlowWorksEndToEnd() {
        composeRule.onNodeWithTag("canvas_leaf_atlas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("zone_new_upper").performScrollTo().performClick()
        composeRule.onNodeWithTag("pattern_BLOSSOM_ROT").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Calcium", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("diagnosis_title")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("Calcium", substring = true)

        composeRule.onNodeWithTag("btn_open_ipm_mixer").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_save_ipm_log").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_save_ipm_log").performClick()

        composeRule.onNodeWithTag("nav_beds").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("lazy_beds").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("card_beds_empty").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("lazy_beds").performScrollToNode(hasTestTag("card_treatment_log"))
        composeRule.onNodeWithTag("card_treatment_log").assertIsDisplayed()
    }

    @Test
    fun proPreviewUnlocksOfflineAiPhotoTriage() {
        composeRule.onNodeWithTag("btn_top_settings").performClick()
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Pro").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("nav_macro").performClick()
        composeRule.onNodeWithTag("btn_sample_blight").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("card_ai_report").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("card_ai_report").performScrollTo().assertIsDisplayed()
    }
}
