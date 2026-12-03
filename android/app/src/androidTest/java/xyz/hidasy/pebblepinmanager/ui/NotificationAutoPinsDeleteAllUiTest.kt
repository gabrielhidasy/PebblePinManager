package xyz.hidasy.pebblepinmanager.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import xyz.hidasy.pebblepinmanager.data.SentPinRecord
import xyz.hidasy.pebblepinmanager.domain.EventSource
import xyz.hidasy.pebblepinmanager.ui.theme.PebblePinManagerTheme

class NotificationAutoPinsDeleteAllUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun deleteAllButton_isHiddenWhenNoAutoPinsExist() {
        composeRule.setContent {
            PebblePinManagerTheme {
                renderNotificationSettings(
                    uiState = NotificationSettingsUiState(autoPins = emptyList()),
                )
            }
        }

        composeRule.onNodeWithTag(NotificationSettingsTags.DELETE_ALL_AUTO_PINS_BUTTON)
            .assertDoesNotExist()
    }

    @Test
    fun deleteAllButton_requiresConfirmationBeforeDeletingAllAutoPins() {
        var deleteAllClicks = 0
        val autoPins = listOf(
            SentPinRecord(
                id = "ppm-notif-1",
                title = "Flight LH123",
                startTimeMillis = 1_700_000_000_000L,
                source = EventSource.NOTIFICATION.name,
                sentAtMillis = 1_700_000_002_000L,
            ),
            SentPinRecord(
                id = "ppm-notif-2",
                title = "Package Delivered",
                startTimeMillis = 1_700_000_000_000L,
                source = EventSource.NOTIFICATION.name,
                sentAtMillis = 1_700_000_001_000L,
            ),
        )

        composeRule.setContent {
            PebblePinManagerTheme {
                renderNotificationSettings(
                    uiState = NotificationSettingsUiState(autoPins = autoPins),
                    onDeleteAllAutoPins = { deleteAllClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag(NotificationSettingsTags.DELETE_ALL_AUTO_PINS_BUTTON)
            .assertIsDisplayed()
            .performClick()

        // Confirmation dialog appears with exact pin count
        assertEquals(0, deleteAllClicks)
        composeRule.onNodeWithTag(NotificationSettingsTags.DELETE_ALL_AUTO_PINS_DIALOG)
            .assertIsDisplayed()
        composeRule.onNodeWithText("Delete All Auto-Pins?").assertIsDisplayed()
        composeRule.onNodeWithText("Remove all 2 auto-pins", substring = true).assertIsDisplayed()

        // Cancel dismisses without invoking delete
        composeRule.onNodeWithTag(NotificationSettingsTags.CANCEL_DELETE_ALL_AUTO_PINS_BUTTON)
            .performClick()
        composeRule.onNodeWithTag(NotificationSettingsTags.DELETE_ALL_AUTO_PINS_DIALOG)
            .assertDoesNotExist()
        assertEquals(0, deleteAllClicks)

        // Confirm invokes deleteAll once
        composeRule.onNodeWithTag(NotificationSettingsTags.DELETE_ALL_AUTO_PINS_BUTTON)
            .performClick()
        composeRule.onNodeWithTag(NotificationSettingsTags.CONFIRM_DELETE_ALL_AUTO_PINS_BUTTON)
            .performClick()
        composeRule.onNodeWithTag(NotificationSettingsTags.DELETE_ALL_AUTO_PINS_DIALOG)
            .assertDoesNotExist()
        assertEquals(1, deleteAllClicks)
    }

    @Test
    fun deleteAllButton_isDisabledAndShowsDeletingStateWhileInProgress() {
        val autoPin = SentPinRecord(
            id = "ppm-notif-1",
            title = "Flight LH123",
            startTimeMillis = 1_700_000_000_000L,
            source = EventSource.NOTIFICATION.name,
            sentAtMillis = 1_700_000_001_000L,
        )

        composeRule.setContent {
            PebblePinManagerTheme {
                renderNotificationSettings(
                    uiState = NotificationSettingsUiState(
                        autoPins = listOf(autoPin),
                        isDeletingAllAutoPins = true,
                    ),
                )
            }
        }

        composeRule.onNodeWithTag(NotificationSettingsTags.DELETE_ALL_AUTO_PINS_BUTTON)
            .assertIsDisplayed()
            .assertIsNotEnabled()
        composeRule.onNodeWithText("Deleting...").assertIsDisplayed()
    }

    @androidx.compose.runtime.Composable
    private fun renderNotificationSettings(
        uiState: NotificationSettingsUiState,
        onDeleteAllAutoPins: () -> Unit = {},
    ) {
        NotificationSettingsScreen(
            uiState = uiState,
            onOpenNotificationAccessSettings = {},
            onRefreshStatus = {},
            onAutoPinEnabledChange = {},
            onExtractTimeFromTextChange = {},
            onIgnoreOngoingChange = {},
            onIgnoreGroupSummaryChange = {},
            onDeletePinOnDismissChange = {},
            onTogglePackageAllowed = {},
            onClearAllowedPackages = {},
            onAppSearchQueryChange = {},
            onShowSelectedAppsOnlyChange = {},
            onManualPackageInputChange = {},
            onAddManualPackage = {},
            onKeywordFilterInputChange = {},
            onTitleRegexInputChange = {},
            onDescriptionRegexInputChange = {},
            onTimeRegexInputChange = {},
            onSaveParsingRules = {},
            onDefaultIconSelected = {},
            onDefaultBackgroundColorSelected = {},
            onDeleteAllAutoPins = onDeleteAllAutoPins,
        )
    }
}
