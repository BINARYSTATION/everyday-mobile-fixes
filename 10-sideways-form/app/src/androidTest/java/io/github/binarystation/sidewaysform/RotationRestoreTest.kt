package io.github.binarystation.sidewaysform

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.text.AnnotatedString
import org.junit.Rule
import org.junit.Test

/**
 * StateRestorationTester saves the screen's state and rebuilds it, the same thing
 * that happens when the phone is turned and the Activity is created again.
 */
class RotationRestoreTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun onlyTheSaveableBoxKeepsItsText() {
        val tester = StateRestorationTester(rule)
        tester.setContent { FormTheme { AddressScreen() } }

        rule.onNodeWithTag(TAG_BEFORE).performTextInput("Flat 4B")
        rule.onNodeWithTag(TAG_AFTER).performTextInput("Flat 4B")

        tester.emulateSavedInstanceStateRestore()

        rule.onNodeWithTag(TAG_BEFORE).assert(editableTextIs(""))
        rule.onNodeWithTag(TAG_AFTER).assert(editableTextIs("Flat 4B"))
    }

    private fun editableTextIs(text: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(text))
}
