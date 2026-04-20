package com.example.printertestproject.printing.config

import com.example.printertestproject.printing.model.PrintSizeTemplate
import com.example.printertestproject.printing.model.TicketData

data class PrinterConfig(
    val address: String,
    val port: Int=9100,

    // Receipt Type
    val receiptType: String,
    
    // Receipt Source
    val appName: String,
    
    // Template Configuration
    val printerSizeTemplate: PrinterSizeTemplate,
    val displayItemModifiers: Boolean = true,
    val displayNotesSpecialRequest: Boolean = true,
    val showNonPricedModifiersOnFOHReceipts: Boolean = false,
    val showFooterTextOnCustomerCopy: Boolean = true,
    val customerCopyFooterText: String = "",
    val suggestedTip: List<SuggestedTip>?=emptyList(),

    // Business Logic
    val isTaxInclusive: Boolean = false,
    val isQuickServe: Boolean = false,
    val printCopies: Int = 1,

    // Payment
    val paymentMethod: String,

    // Data
    val ticketData: TicketData,

)
data class SuggestedTip(
    val value: Int?,
    val order: Int?=null
)
enum class PrinterSizeTemplate(val printTemplate: PrintSizeTemplate) {
    SMALL(
        PrintSizeTemplate(
            normalTextWidth = 1,
            normalTextSize = 1,
            normalCharactersPerLine = 64,
            headingWidth = 2,
            headingSize = 2,
            headingCharactersPerLine = 32,
            totalDotsPerLine = 600,
            rightSectionPosition = 36,
            halfSectionMaxLengthLeft = 28,
            halfSectionMaxLength = 28,
            ticketDataDescSize = 36
        )
    ),
    MEDIUM(
        PrintSizeTemplate(
            normalTextWidth = 0,
            normalTextSize = 0,
            normalCharactersPerLine = 48,
            headingWidth = 0,
            headingSize = 0,
            headingCharactersPerLine = 23,
            totalDotsPerLine = 610,
            rightSectionPosition = 26,
            halfSectionMaxLengthLeft = 25,
            halfSectionMaxLength = 22,
            ticketDataDescSize = 20
        )
    ),
    LARGE(
        PrintSizeTemplate(
            normalTextWidth = 0,
            normalTextSize = 0,
            normalCharactersPerLine = 24,
            headingWidth = 0,
            headingSize = 0,
            headingCharactersPerLine = 0,
            totalDotsPerLine = 590,
            halfSectionMaxLengthLeft = 24,
            halfSectionMaxLength = 24         )
    ),
    XLARGE(
        PrintSizeTemplate(
            normalTextWidth = 1,
            normalTextSize = 2,
            normalCharactersPerLine = 64,
            headingWidth = 3,
            headingSize = 3,
            headingCharactersPerLine = 21,
            totalDotsPerLine = 600
        )
    ),
    XX_LARGE(
        PrintSizeTemplate(
            normalTextWidth = 2,
            normalTextSize = 3,
            normalCharactersPerLine = 32,
            headingWidth = 4,
            headingSize = 4,
            headingCharactersPerLine = 16,
            totalDotsPerLine = 600
        )
    )
}

/**
 * Space alignment enum for text positioning
 */
enum class SpaceAlignment(val value: Int) {
    SPACE_AFTER_TEXT(0),
    SPACE_BOTH_SIDE(1),
    SPACE_BEFORE_TEXT(2),
}



