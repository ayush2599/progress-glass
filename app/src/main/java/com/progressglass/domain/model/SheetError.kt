package com.progressglass.domain.model

/** Errors which are safe to surface in concise, non-technical UI copy. */
sealed class SheetError(val userMessage: String) : Exception(userMessage) {
    data object InvalidUrl : SheetError("Enter a valid Google Sheet URL.")
    data object Unavailable : SheetError("Could not access this Google Sheet.")
    data object StatusColumnsMissing : SheetError("STATUS must contain key and value columns.")
    data object CurrentLevelMissing : SheetError("Could not find current_level in STATUS.")
    data object CurrentLevelInvalid : SheetError("current_level must be an integer between 1 and 7.")
    data class MessagesColumnMissing(val column: String) : SheetError("MESSAGES is missing the \"$column\" column.")
    data class InvalidMessage(val reason: String) : SheetError("MESSAGES contains an invalid message: $reason")
    data object DuplicateMessageIds : SheetError("MESSAGES contains duplicate IDs.")
    data object NoEnabledMessages : SheetError("No enabled messages were found.")
    data object InvalidCsv : SheetError("The sheet data could not be read.")
}
