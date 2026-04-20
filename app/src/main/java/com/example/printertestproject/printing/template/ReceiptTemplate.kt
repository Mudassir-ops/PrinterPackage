package com.example.printertestproject.printing.template

import android.util.Log
import android.widget.Space
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.config.PrinterSizeTemplate
import com.example.printertestproject.printing.config.SpaceAlignment
import com.example.printertestproject.printing.model.OrderItem
import java.io.OutputStream
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class TextStyle(
    val align: TextAlign = TextAlign.LEFT,
    val isBold: Boolean = false,
    val isNextLine: Boolean = false,
    val isHeading: Boolean = false,
    val textSize: TextSize = TextSize.NORMAL,
    val characterPosition: Int = -1,
    val size: Int = -1,
    val width: Int = -1
) {
    companion object {
        // Predefined style combinations

        // Left aligned styles
        val LEFT_NORMAL =
            TextStyle(align = TextAlign.LEFT, isBold = false, isNextLine = false, isHeading = false)
        val LEFT_BOLD =
            TextStyle(align = TextAlign.LEFT, isBold = true, isNextLine = false, isHeading = false)
        val LEFT_NORMAL_NEXT_LINE =
            TextStyle(align = TextAlign.LEFT, isBold = false, isNextLine = true, isHeading = false)
        val LEFT_BOLD_NEXT_LINE =
            TextStyle(align = TextAlign.LEFT, isBold = true, isNextLine = true, isHeading = false)
        val LEFT_HEADING =
            TextStyle(align = TextAlign.LEFT, isBold = false, isNextLine = false, isHeading = true)
        val LEFT_BOLD_HEADING =
            TextStyle(align = TextAlign.LEFT, isBold = true, isNextLine = false, isHeading = true)
        val LEFT_HEADING_NEXT_LINE =
            TextStyle(align = TextAlign.LEFT, isBold = false, isNextLine = true, isHeading = true)
        val LEFT_BOLD_HEADING_NEXT_LINE =
            TextStyle(align = TextAlign.LEFT, isBold = true, isNextLine = true, isHeading = true)

        // Center aligned styles
        val CENTER_NORMAL = TextStyle(
            align = TextAlign.CENTER,
            isBold = false,
            isNextLine = false,
            isHeading = false
        )
        val CENTER_BOLD = TextStyle(
            align = TextAlign.CENTER,
            isBold = true,
            isNextLine = false,
            isHeading = false
        )
        val CENTER_NORMAL_NEXT_LINE = TextStyle(
            align = TextAlign.CENTER,
            isBold = false,
            isNextLine = true,
            isHeading = false
        )
        val CENTER_BOLD_NEXT_LINE =
            TextStyle(align = TextAlign.CENTER, isBold = true, isNextLine = true, isHeading = false)
        val CENTER_HEADING = TextStyle(
            align = TextAlign.CENTER,
            isBold = false,
            isNextLine = false,
            isHeading = true
        )
        val CENTER_BOLD_HEADING =
            TextStyle(align = TextAlign.CENTER, isBold = true, isNextLine = false, isHeading = true)
        val CENTER_HEADING_NEXT_LINE =
            TextStyle(align = TextAlign.CENTER, isBold = false, isNextLine = true, isHeading = true)
        val CENTER_BOLD_HEADING_NEXT_LINE =
            TextStyle(align = TextAlign.CENTER, isBold = true, isNextLine = true, isHeading = true)

        // Right aligned styles
        val RIGHT_NORMAL = TextStyle(
            align = TextAlign.RIGHT,
            isBold = false,
            isNextLine = false,
            isHeading = false
        )
        val RIGHT_BOLD =
            TextStyle(align = TextAlign.RIGHT, isBold = true, isNextLine = false, isHeading = false)
        val RIGHT_NORMAL_NEXT_LINE =
            TextStyle(align = TextAlign.RIGHT, isBold = false, isNextLine = true, isHeading = false)
        val RIGHT_BOLD_NEXT_LINE =
            TextStyle(align = TextAlign.RIGHT, isBold = true, isNextLine = true, isHeading = false)
        val RIGHT_HEADING =
            TextStyle(align = TextAlign.RIGHT, isBold = false, isNextLine = false, isHeading = true)
        val RIGHT_BOLD_HEADING =
            TextStyle(align = TextAlign.RIGHT, isBold = true, isNextLine = false, isHeading = true)
        val RIGHT_HEADING_NEXT_LINE =
            TextStyle(align = TextAlign.RIGHT, isBold = false, isNextLine = true, isHeading = true)
        val RIGHT_BOLD_HEADING_NEXT_LINE =
            TextStyle(align = TextAlign.RIGHT, isBold = true, isNextLine = true, isHeading = true)

        // Helper function to create custom style
        fun custom(
            align: TextAlign = TextAlign.LEFT,
            isBold: Boolean = false,
            isNextLine: Boolean = false,
            isHeading: Boolean = false,
            textSize: TextSize = TextSize.MEDIUM,
            characterPosition: Int = -1
        ) = TextStyle(align, isBold, isNextLine, isHeading, textSize, characterPosition)
    }
}

/**
 * Text alignment enumeration
 */
enum class TextAlign(val value: Int) {
    LEFT(0),
    CENTER(1),
    RIGHT(2)
}

enum class TextSize {
    NORMAL,
    MEDIUM,
    LARGE,
    XLARGE
}

class ReceiptTemplate {

    companion object {
        private const val LINE_WIDTH = 32
        private const val SEPARATOR_CHAR = "-"
        private const val DOUBLE_SEPARATOR_CHAR = "="
        private val CURRENCY_FORMAT = DecimalFormat("#,##0.00")

        // ESC/POS Command Constants
        private const val ESC = 0x1B.toByte()
        private const val GS = 0x1D.toByte()

        // Text Size Commands
        private val TEXT_NORMAL = byteArrayOf(0x1B, 0x21, 0x00)
        private val TEXT_BOLD = byteArrayOf(0x1B, 0x21, 0x08)
        private val TEXT_BOLD_MEDIUM = byteArrayOf(0x1B, 0x21, 0x20)
        private val TEXT_BOLD_LARGE = byteArrayOf(0x1B, 0x21, 0x10)
        private val TEXT_XLARGE = byteArrayOf(0x1B, 0x21, 0x30)

        // Alignment Commands
        private val ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
        private val ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
        private val ALIGN_RIGHT = byteArrayOf(0x1B, 0x61, 0x02)

        // Bold Command
        private val BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
        private val BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)

        // Line Feed
        private val LINE_FEED = byteArrayOf(0x0A)
    }

    /*** Print the header section of customer receipt ***/
    fun printCustomerReceiptHeader(
        outputStream: OutputStream,
        config: PrinterConfig
    ) {
        val data = config.ticketData
        val printerSizeTemplate = config.printerSizeTemplate

        /*** Restaurant Info includes restaurant name, address ***/
        val restaurantName = data.restaurant?.name ?: ""
        val restaurantAddress = data.restaurant?.address ?: ""
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(
                restaurantName,
                printerSizeTemplate.printTemplate.normalCharactersPerLine
            ),
            style = TextStyle.CENTER_BOLD_NEXT_LINE,
            printSizeTemplate = printerSizeTemplate
        )

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(
                restaurantAddress,
                printerSizeTemplate.printTemplate.normalCharactersPerLine
            ),
            style = TextStyle.CENTER_BOLD_NEXT_LINE,
            printSizeTemplate = printerSizeTemplate
        )
        printNewLine(outputStream)

        /*** Ticket includes order number, source and type ***/
        val orderSource = data.orderSource
        val capitalizedString = orderSource?.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val orderText = "Order # ${data.ticketNumber ?: data.orderNumber} ($capitalizedString)"
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(orderText, printerSizeTemplate.printTemplate.normalCharactersPerLine),
            style = TextStyle.CENTER_BOLD_NEXT_LINE,
            printSizeTemplate = printerSizeTemplate
        )

        val orderType = when (data.orderType.value) {
            "dine-in" -> "Dine In"
            "take-away" -> "Pickup"
            "delivery" -> "Delivery"
            "third-party" -> "Third Party"
            else -> "Dine In"
        }

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(orderType, printerSizeTemplate.printTemplate.normalCharactersPerLine),
            style = TextStyle.CENTER_BOLD_NEXT_LINE,
            printSizeTemplate = printerSizeTemplate
        )
        printNewLine(outputStream)

        /*** Customer Section includes name, phone number and address ***/
        val customerName = data.customer?.fullName
        var formattedPhoneNumber = ""
        val phoneNumber = data.customer?.phoneNumber
        val address = data.customer?.address
        if (!customerName.isNullOrEmpty()) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getMaxChar(
                    customerName,
                    printerSizeTemplate.printTemplate.normalCharactersPerLine
                ),
                style = TextStyle.CENTER_NORMAL_NEXT_LINE,
                printSizeTemplate = printerSizeTemplate
            )
        }
        if (!phoneNumber.isNullOrEmpty()) {
            formattedPhoneNumber = formatPhoneNumber(phoneNumber)
            if (formattedPhoneNumber.isNotEmpty()) {
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getMaxChar(
                        formattedPhoneNumber,
                        printerSizeTemplate.printTemplate.normalCharactersPerLine
                    ),
                    style = TextStyle.CENTER_NORMAL_NEXT_LINE,
                    printSizeTemplate = printerSizeTemplate
                )
            }
        }

        if (!address.isNullOrEmpty() && orderType.lowercase() == "delivery") {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getMaxChar(
                    formattedPhoneNumber,
                    printerSizeTemplate.printTemplate.normalCharactersPerLine
                ),
                style = TextStyle.CENTER_NORMAL_NEXT_LINE,
                printSizeTemplate = printerSizeTemplate
            )
        }
        printNewLine(outputStream)

        /**** Date section along with server name, guest count and Table Info ***/
        val dateTime = getDateTime()
        val date = dateTime.getOrNull(0) ?: ""
        val time = dateTime.getOrNull(1) ?: ""
        val dateTimeText = if (date.isNotEmpty() && time.isNotEmpty()) "$date $time" else ""

        val serverName = data.employee?.firstName ?: ""
        if (dateTimeText.isNotEmpty() || serverName.isNotEmpty()) {
            printBoldAndNormalTextOnSameLine(
                outputStream = outputStream,
                leftHeading = "Date",
                leftNormal = ": $dateTimeText",
                rightHeading = if (serverName.isNotEmpty()) "Server" else null,
                rightNormal = if (serverName.isNotEmpty()) ": $serverName" else null,
                printSizeTemplate = printerSizeTemplate
            )
            printNewLine(outputStream)
        }

        val tableNumber = data.table?.tableNo ?: ""
        val guestNumber = data.noOfGuests ?: ""

        if (tableNumber.isNotEmpty() || guestNumber.isNotEmpty()) {
            printBoldAndNormalTextOnSameLine(
                outputStream = outputStream,
                leftHeading = if (tableNumber.isNotEmpty()) "Table: " else null,
                leftNormal = tableNumber,
                rightHeading = if (guestNumber.isNotEmpty()) "Guest: " else null,
                rightNormal = guestNumber.takeIf { it.isNotEmpty() },
                printSizeTemplate = printerSizeTemplate
            )
            printNewLine(outputStream)
        }
        loopForPrinting(1, outputStream)
    }

    fun printItemsSection(
        outputStream: OutputStream,
        config: PrinterConfig
    ) {
        val data = config.ticketData
        val printerSizeTemplate = config.printerSizeTemplate

        printingBAR(outputStream, printerSizeTemplate)
        printReceiptTitles(
            outputStream,
            printerSizeTemplate,
            "ITEM",
            "PRICE",
            "QTY",
            "TOTAL",
            title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
        )
        printingBAR(outputStream, printerSizeTemplate)
        data.items.forEach { item ->
            printItemLine(
                outputStream,
                item,
                printerSizeTemplate,
                config.displayItemModifiers,
                config.showNonPricedModifiersOnFOHReceipts,
            )
        }

        printingBAR(outputStream, printerSizeTemplate)
    }

    /**
     * Print a single item line with modifiers, deals, loyalty, and special requests
     */
    private fun printItemLine(
        outputStream: OutputStream,
        item: OrderItem,
        printerSizeTemplate: PrinterSizeTemplate,
        displayItemModifiers: Boolean,
        showNonPricedModifiers: Boolean,
    ) {
        val ticketDataDescSize = printerSizeTemplate.printTemplate.ticketDataDescSize

        val itemPrice = item.price.toDoubleOrNull() ?: 0.0
        val quantity = item.quantity.toDoubleOrNull() ?: 0.0
        val baseTotalPrice = itemPrice * quantity

        var totalPrice = baseTotalPrice
        item.modifiers.forEach { modifier ->
            val modifierPrice = modifier.price.toDoubleOrNull() ?: 0.0
            if (modifierPrice > 0) {
                val modifierTotal = if (item.isSplited == true) {
                    modifierPrice
                } else {
                    modifierPrice * quantity * modifier.multiplierModifierQuantity
                }
                totalPrice += modifierTotal
            }
        }

        val itemName = if (item.itemName.length < ticketDataDescSize) {
            item.itemName
        } else {
            "${item.itemName.take(ticketDataDescSize - 3)}..."
        }

        printReceiptTitles(
            outputStream,
            printerSizeTemplate,
            itemName,
            if (displayItemModifiers) itemPrice.formatWithCommaIfNeeded() else totalPrice.formatWithCommaIfNeeded(),
            formatToTwoDecimals(quantity),
            totalPrice.formatWithCommaIfNeeded(),
            title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT,
        )

        if (item.modifiers.isNotEmpty()) {
            val hasMoreThanOneQuantity = item.modifiers.any {
                it.multiplierModifierQuantity * quantity > 1
            }

            item.modifiers.forEach { modifier ->
                val modifierPrice = modifier.price.toDoubleOrNull() ?: 0.0
                val modifierQuantity = modifier.multiplierModifierQuantity * quantity
                val modifierTotalPrice = modifierQuantity * modifierPrice

                val chunkSize = ticketDataDescSize - 3
                val nameParts = modifier.modifierName.chunked(chunkSize)

                if (modifierPrice > 0.0) {
                    if (!hasMoreThanOneQuantity && modifierQuantity == 1.0) {
                        printReceiptTitles(
                            outputStream,
                            printerSizeTemplate,
                            "   ${nameParts[0]}",
                            if (!displayItemModifiers) "" else modifierPrice.formatWithCommaIfNeeded(),
                            "",
                            if (!displayItemModifiers) "" else modifierTotalPrice.formatWithCommaIfNeeded(),
                            title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                        )
                    } else {
                        printReceiptTitles(
                            outputStream,
                            printerSizeTemplate,
                            "   ${nameParts[0]}",
                            if (!displayItemModifiers) "" else modifierPrice.formatWithCommaIfNeeded(),
                            formatToTwoDecimals(modifierQuantity),
                            if (!displayItemModifiers) "" else modifierTotalPrice.formatWithCommaIfNeeded(),

                            title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                        )
                    }

                    // Print remaining name parts
                    for (i in 1 until nameParts.size) {
                        printReceiptTitles(
                            outputStream,
                            printerSizeTemplate,
                            "   ${nameParts[i]}",
                            "",
                            "",
                            "",
                            title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                        )
                    }
                } else {
                    if (showNonPricedModifiers) {
                        if (modifier.multiplierModifierQuantity == 1.0) {
                            printReceiptTitles(
                                outputStream,
                                printerSizeTemplate,
                                "   ${nameParts[0]}",
                                "",
                                "",
                                "",
                                title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                            )
                        } else {
                            printReceiptTitles(
                                outputStream,
                                printerSizeTemplate,
                                "   ${nameParts[0]}",
                                "",
                                formatToTwoDecimals(modifierQuantity),
                                "",
                                title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                            )
                        }

                        // Print remaining name parts
                        for (i in 1 until nameParts.size) {
                            printReceiptTitles(
                                outputStream,
                                printerSizeTemplate,
                                "   ${nameParts[i]}",
                                "",
                                "",
                                "",
                                title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                            )
                        }
                    }
                }
            }
        }

        if (item.isLoyaltyApplied == true && item.loyaltyPointsApplied != null) {
            val loyaltyDiscount = item.price.toDoubleOrNull() ?: 0.0

            printReceiptTitles(
                outputStream,
                printerSizeTemplate,
                "Loyalty Points ${item.loyaltyPointsApplied}",
                "",
                "",
                loyaltyDiscount.formatWithCommaIfNeeded(),

                title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
            )
         /*   printAtAbsoluteHorizontalPositionTest(
                outputStream = outputStream,
                text = getAccurateText(
                    "   Loyalty Points ${item.loyaltyPointsApplied}",
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    SpaceAlignment.SPACE_AFTER_TEXT.value
                ),
                style = TextStyle.custom(
                    characterPosition = 0
                ),
                printSizeTemplate = printerSizeTemplate
            )
            printAtAbsoluteHorizontalPositionTest(
                outputStream = outputStream,
                text = getAccurateText(
                    "-${formatWithComma(loyaltyDiscount)}",
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    SpaceAlignment.SPACE_BEFORE_TEXT.value,
                ),
                style = TextStyle.custom(
                    align = TextAlign.RIGHT,
                    characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                    isNextLine = true
                ),
                printSizeTemplate = printerSizeTemplate
            )*/
        }

        item.deal?.let { deal ->
            val dealDiscount = item.paymentInfo?.itemLevelDealDiscount ?: 0.0
            val dealTitle = "Deal: ${deal.name}"
            val chunkSize = 17
            val nameFirstLine = dealTitle.take(chunkSize)
            val nameSecondLine = dealTitle.drop(chunkSize)

            printReceiptTitles(
                outputStream,
                printerSizeTemplate,
                "   $nameFirstLine",
                "",
                "",
                "-${formatWithComma(dealDiscount)}",
                title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
            )

            if (nameSecondLine.isNotEmpty()) {
                printReceiptTitles(
                    outputStream,
                    printerSizeTemplate,
                    "   $nameSecondLine",
                    "",
                    "",
                    "",
                    title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                )
            }
        }

        if (item.specialInstructions != null && item.specialInstructions.isNotEmpty()) {
            val chunkSize = 15
            val nameParts = item.specialInstructions.chunked(chunkSize)

            nameParts.forEach { part ->
                printReceiptTitles(
                    outputStream,
                    printerSizeTemplate,
                    "   $part",
                    "",
                    "",
                    "",
                    title2Alignment = SpaceAlignment.SPACE_AFTER_TEXT
                )
            }
        }
    }

    fun printCustomerReceiptFooter(
        outputStream: OutputStream,
        config: PrinterConfig
    ) {
        val printerSizeTemplate = config.printerSizeTemplate

        if (config.showFooterTextOnCustomerCopy && config.customerCopyFooterText.isNotEmpty()) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = config.customerCopyFooterText,
                style = TextStyle.CENTER_NORMAL_NEXT_LINE,
                printSizeTemplate = printerSizeTemplate
            )
            printNewLine(outputStream)
        }

        val footerText = "Enjoy your meal! \nPowered by AIO"
        val customerCopy = "Customer's Copy"
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(
                footerText,
                printerSizeTemplate.printTemplate.normalCharactersPerLine
            ),
            style = TextStyle.CENTER_NORMAL_NEXT_LINE,
            printSizeTemplate = printerSizeTemplate
        )
        printNewLine(outputStream)
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(
                customerCopy,
                printerSizeTemplate.printTemplate.normalCharactersPerLine
            ),
            style = TextStyle.CENTER_BOLD_NEXT_LINE,
            printSizeTemplate = printerSizeTemplate
        )
    }

    /*  private fun printAtAbsoluteHorizontalPosition(
          outputStream: OutputStream,
          text: String,
          size: Int = -1,
          width: Int = -1,
          align: Int = -1,
          isBold: Boolean = false,
          isNextLine: Boolean = false,
          characterPosition: Int = -1,
          printSizeTemplate: PrinterSizeTemplate = PrinterSizeTemplate.SMALL,
          isHeading: Boolean = false
      ) {
          val template = printSizeTemplate.printTemplate

          val textWidth =
              if (isHeading) template.headingWidth else template.normalTextWidth
          val textSize =
              if (isHeading) template.headingSize else template.normalTextSize
          val charactersPerLine =
              if (isHeading) template.headingCharactersPerLine else template.normalCharactersPerLine
          val totalDotsPerLine = template.totalDotsPerLine

          resetTextSettings(outputStream)

          // EXACT same condition as Function 1
          if (((textSize != -1 && textWidth != -1) || align != -1) && characterPosition == -1) {

              setSunmiLineSetting(
                  outputStream,
                  textSize,
                  align,
                  textWidth,
                  isBold,
                  isHeading,
                  printSizeTemplate
              )

              adjustLineSpacing(outputStream, printSizeTemplate, isHeading)
              outputStream.write(text.toByteArray(Charsets.UTF_8))

          } else {

              val dots = calculateDotsFromCharacterPosition(
                  characterPosition,
                  charactersPerLine,
                  totalDotsPerLine
              )

              val n1 = getN1(dots)
              val n2 = getN2(dots)

              setSunmiLineSetting(
                  outputStream,
                  textSize,
                  align,
                  textWidth,
                  isBold,
                  isHeading,
                  printSizeTemplate
              )

              adjustLineSpacing(outputStream, printSizeTemplate, isHeading)

              outputStream.write(byteArrayOf(0x1B.toByte(), 0x24, n1, n2))
              outputStream.write(text.toByteArray(Charsets.UTF_8))
          }

          if (isNextLine) {
              printNewLine(outputStream)
          }
      }
  */
    private fun printAtAbsoluteHorizontalPosition(
        outputStream: OutputStream,
        text: String,
        size: Int = -1,
        width: Int = -1,
        align: Int = -1,
        isBold: Boolean = false,
        isNextLine: Boolean = false,
        characterPosition: Int = -1,
        printSizeTemplate: PrinterSizeTemplate = PrinterSizeTemplate.SMALL,
        isHeading: Boolean = false
    ) {
        val textWidth =
            if (isHeading) printSizeTemplate.printTemplate.headingWidth else printSizeTemplate.printTemplate.normalTextWidth
        val textSize =
            if (isHeading) printSizeTemplate.printTemplate.headingSize else printSizeTemplate.printTemplate.normalTextSize
        val charactersPerLine =
            if (isHeading) printSizeTemplate.printTemplate.headingCharactersPerLine else printSizeTemplate.printTemplate.normalCharactersPerLine
        val totalDotsPerLine = printSizeTemplate.printTemplate.totalDotsPerLine

        val finalSize = if (size != -1) size else textSize
        val finalWidth = if (width != -1) width else textWidth

        resetTextSettings(outputStream)

        if (((finalSize != -1 && finalWidth != -1) || align != -1) && characterPosition == -1) {
            setSunmiLineSetting(
                outputStream,
                finalSize,
                align,
                finalWidth,
                isBold,
                isHeading,
                printSizeTemplate
            )
            adjustLineSpacing(outputStream, printSizeTemplate, isHeading)
            outputStream.write(text.toByteArray(Charsets.UTF_8))
        } else {
            val dots = calculateDotsFromCharacterPosition(
                characterPosition,
                charactersPerLine,
                totalDotsPerLine
            )
            val n1 = getN1(dots)
            val n2 = getN2(dots)

            setSunmiLineSetting(
                outputStream,
                finalSize,
                align,
                finalWidth,
                isBold,
                isHeading,
                printSizeTemplate
            )
            adjustLineSpacing(outputStream, printSizeTemplate, isHeading)
            val commandBytes = byteArrayOf(0x1B.toByte(), 0x24, n1, n2)
            outputStream.write(commandBytes)
            outputStream.write(text.toByteArray(Charsets.UTF_8))
        }

        if (isNextLine) {
            printNewLine(outputStream)
        }
    }

    /**
     * Print text at absolute horizontal position using TextStyle
     * Preferred method for new code
     */
    private fun printAtAbsoluteHorizontalPosition(
        outputStream: OutputStream,
        text: String,
        style: TextStyle,
        printSizeTemplate: PrinterSizeTemplate
    ) {
        Log.d("ReceiptTemplate", "printAtAbsoluteHorizontalPosition: ${style.size}")
        val sizeValue = if (style.size != -1) {
            style.size
        } else {
            when (style.textSize) {
                TextSize.NORMAL -> -1
                TextSize.MEDIUM -> 2
                TextSize.LARGE -> 3
                TextSize.XLARGE -> 4
            }
        }

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = text,
            size = sizeValue,
            width = style.width,
            align = style.align.value,
            isBold = style.isBold,
            isNextLine = style.isNextLine,
            characterPosition = style.characterPosition,
            printSizeTemplate = printSizeTemplate,
            isHeading = style.isHeading
        )
    }

    private fun printAtAbsoluteHorizontalPositionTest(
        outputStream: OutputStream,
        text: String,
        style: TextStyle,
        printSizeTemplate: PrinterSizeTemplate = PrinterSizeTemplate.SMALL,
        isHeading: Boolean = false
    ) {
        val textWidth = if (isHeading) printSizeTemplate.printTemplate.headingWidth else printSizeTemplate.printTemplate.normalTextWidth
        val textSize = if (isHeading) printSizeTemplate.printTemplate.headingSize else printSizeTemplate.printTemplate.normalTextSize
        val charactersPerLine = if (isHeading) printSizeTemplate.printTemplate.headingCharactersPerLine else printSizeTemplate.printTemplate.normalCharactersPerLine
        val totalDotsPerLine = printSizeTemplate.printTemplate.totalDotsPerLine

        resetTextSettings(outputStream)

        if (((textSize != -1 && textWidth != -1) || style.align.value != -1) && style.characterPosition == -1) {
            setSunmiLineSetting(outputStream, textSize, style.align.value, textWidth, style.isBold, isHeading, printSizeTemplate)
            adjustLineSpacing(outputStream, printSizeTemplate, isHeading)
            outputStream.write(text.toByteArray())
        } else {
            val dots = calculateDotsFromCharacterPosition(
                style.characterPosition,
                charactersPerLine,
                totalDotsPerLine
            )
            val n1 = getN1(dots)
            val n2 = getN2(dots)

            setSunmiLineSetting(outputStream, textSize, style.align.value, textWidth, style.isBold, isHeading, printSizeTemplate)
            adjustLineSpacing(outputStream, printSizeTemplate, isHeading)
            val commandBytes = byteArrayOf(0x1B.toByte(), 0x24, n1, n2)
            outputStream.write(commandBytes)
            outputStream.write(text.toByteArray())
        }
        if (style.isNextLine) {
            printNewLine(outputStream)
        }
    }




    /**
     * Set Sunmi line settings (similar to setSunmiLineSetting)
     */
    private fun setSunmiLineSetting(
        outputStream: OutputStream,
        size: Int,
        align: Int,
        width: Int = size,
        isBold: Boolean,
        isHeading: Boolean,
        printerSizeTemplate: PrinterSizeTemplate
    ) {
        try {
            val sizeCommand = getTextSizeCommand(width, size, isHeading, printerSizeTemplate)
            outputStream.write(sizeCommand)
            outputStream.write(if (isBold) BOLD_ON else BOLD_OFF)

            val alignmentCommand = when (align) {
                0 -> ALIGN_LEFT
                1 -> ALIGN_CENTER
                2 -> ALIGN_RIGHT
                else -> ALIGN_LEFT
            }
            outputStream.write(alignmentCommand)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Get text size command (similar to getTextSizeCommand)
     */
    private fun getTextSizeCommand(
        widthScale: Int,
        heightScale: Int,
        isHeading: Boolean,
        printerSizeTemplate: PrinterSizeTemplate
    ): ByteArray {
        val size = when (printerSizeTemplate) {
            PrinterSizeTemplate.MEDIUM -> {
                if (isHeading) 0x30 else 0x08 // SIZE_BOLD_LARGE or SIZE_BOLD
            }

            PrinterSizeTemplate.LARGE -> {
                if (isHeading) 0x30 else 0x20 // SIZE_BOLD_LARGE or SIZE_BOLD_MEDIUM
            }

            PrinterSizeTemplate.SMALL -> {
                0x08 // SIZE_BOLD
            }

            PrinterSizeTemplate.XLARGE -> {
                0x30 // SIZE_XLARGE
            }

            else -> {
                if (isHeading) 0x30 else 0x20 // SIZE_BOLD_LARGE or SIZE_BOLD_MEDIUM
            }
        }

        return if (printerSizeTemplate == PrinterSizeTemplate.SMALL && !isHeading) {
            val width = if (widthScale > 0) (widthScale - 1) shl 4 else 0
            val height = if (heightScale > 0) (heightScale - 1) else 0
            val n = (width or height).toByte()
            byteArrayOf(0x1D, 0x21, n)
        } else {
            when (size) {
                0x00 -> TEXT_NORMAL
                0x08 -> TEXT_BOLD
                0x20 -> TEXT_BOLD_MEDIUM
                0x10 -> TEXT_BOLD_LARGE
                0x30 -> TEXT_XLARGE
                else -> TEXT_NORMAL
            }
        }
    }

    /**
     * Adjust line spacing (similar to adjustLineSpacing)
     */
    private fun adjustLineSpacing(
        outputStream: OutputStream,
        printSizeTemplate: PrinterSizeTemplate,
        isHeading: Boolean
    ) {
        val lineSpacing = when (printSizeTemplate) {
            PrinterSizeTemplate.SMALL -> if (isHeading) 48 else 32
            PrinterSizeTemplate.MEDIUM -> if (isHeading) 56 else 32
            PrinterSizeTemplate.LARGE -> if (isHeading) 56 else 36
            PrinterSizeTemplate.XLARGE -> if (isHeading) 56 else 40
            PrinterSizeTemplate.XX_LARGE -> if (isHeading) 64 else 56
        }

        try {
            val lineSpacingCommand = byteArrayOf(0x1B, 0x33, lineSpacing.toByte())
            outputStream.write(lineSpacingCommand)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Reset text settings
     */
    private fun resetTextSettings(outputStream: OutputStream) {
        try {
            outputStream.write(TEXT_NORMAL)
            outputStream.write(BOLD_OFF)
            outputStream.write(ALIGN_LEFT)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Calculate dots from character position
     */
    private fun calculateDotsFromCharacterPosition(
        characterPosition: Int,
        charactersPerLine: Int,
        totalDotsPerLine: Int
    ): Int {
        if (characterPosition <= 0 || charactersPerLine <= 0) return 0
        return (characterPosition * totalDotsPerLine) / charactersPerLine
    }

    /**
     * Get N1 byte from dots
     */
    private fun getN1(dots: Int): Byte {
        return (dots and 0xFF).toByte()
    }

    /**
     * Get N2 byte from dots
     */
    private fun getN2(dots: Int): Byte {
        return ((dots shr 8) and 0xFF).toByte()
    }

    /**
     * Print new line
     */
    private fun printNewLine(outputStream: OutputStream) {
        outputStream.write(LINE_FEED)
    }

    /**
     * Print bold heading and normal text on the same line
     * Left part (heading + normal) aligned to left, right part (heading + normal) aligned to right
     * Prevents text overlap by limiting left text length and truncating right text if needed
     */
    private fun printBoldAndNormalTextOnSameLine(
        outputStream: OutputStream,
        leftHeading: String?,
        leftNormal: String,
        rightHeading: String?,
        rightNormal: String?,
        printSizeTemplate: PrinterSizeTemplate
    ) {
        resetTextSettings(outputStream)

        val textWidth = printSizeTemplate.printTemplate.normalTextWidth
        val textSize = printSizeTemplate.printTemplate.normalTextSize
        val charactersPerLine = printSizeTemplate.printTemplate.normalCharactersPerLine
        val totalDotsPerLine = printSizeTemplate.printTemplate.totalDotsPerLine
        val halfSectionMaxLengthLeft = printSizeTemplate.printTemplate.halfSectionMaxLengthLeft
        val rightSectionPosition = printSizeTemplate.printTemplate.rightSectionPosition

        val sizeCommand = getTextSizeCommand(textWidth, textSize, false, printSizeTemplate)
        outputStream.write(sizeCommand)
        outputStream.write(ALIGN_LEFT)
        adjustLineSpacing(outputStream, printSizeTemplate, false)

        val leftHeadingLength = leftHeading?.length ?: 0
        val maxLeftNormalLength = if (halfSectionMaxLengthLeft > 0) {
            halfSectionMaxLengthLeft - leftHeadingLength
        } else {
            (charactersPerLine / 2) - leftHeadingLength
        }

        val truncatedLeftNormal =
            if (maxLeftNormalLength > 0 && leftNormal.length > maxLeftNormalLength) {
                leftNormal.take(maxLeftNormalLength)
            } else {
                leftNormal
            }

        // Print left heading in bold (if provided)
        if (leftHeading != null) {
            outputStream.write(BOLD_ON)
            outputStream.write(leftHeading.toByteArray(Charsets.UTF_8))
            outputStream.write(BOLD_OFF)
        }

        // Print left normal text (not bold)
        outputStream.write(truncatedLeftNormal.toByteArray(Charsets.UTF_8))

        if (rightHeading != null && rightNormal != null) {
            val rightStartCharPosition=if (rightSectionPosition > 0) {
                rightSectionPosition
            }else {
                charactersPerLine/2
            }
            val rightHeadingLength = rightHeading.length
            val maxRightNormalLength=charactersPerLine - rightStartCharPosition- rightHeadingLength

            val truncatedRightNormal =
                if (maxRightNormalLength > 0 && rightNormal.length > maxRightNormalLength) {
                    rightNormal.take(maxRightNormalLength)
                } else {
                    rightNormal
                }

            val dots = calculateDotsFromCharacterPosition(
                rightStartCharPosition,
                charactersPerLine,
                totalDotsPerLine
            )
            val n1 = getN1(dots)
            val n2 = getN2(dots)

            val commandBytes = byteArrayOf(0x1B.toByte(), 0x24, n1, n2)
            outputStream.write(commandBytes)

            outputStream.write(BOLD_ON)
            outputStream.write(rightHeading.toByteArray(Charsets.UTF_8))

            outputStream.write(BOLD_OFF)
            outputStream.write(truncatedRightNormal.toByteArray(Charsets.UTF_8))
        }
    }

    /**
     * Get max characters (truncate text to max length)
     */
    private fun getMaxChar(text: String, maxLength: Int): String {
        return if (text.length > maxLength) {
            text.take(maxLength)
        } else {
            text
        }
    }

    /**
     * Get accurate text with spacing
     */
    /*  private fun getAccurateText(text: String, maxLength: Int, spaceType: Int): String {
          val trimmed = text.take(maxLength)
          return when (spaceType) {
              0 -> trimmed // spaceAfterText
              1 -> trimmed // spaceBeforeText
              2 -> trimmed // spaceBothSide
              else -> trimmed
          }
      }*/

    private fun getAccurateText(text: String, width: Int, position: Int): String {
        return when {
            text.length == width -> {
                text
            }

            text.length >= width -> {
                text.substring(0, width)
            }

            else -> {
                var finalText = text
                when (position) {
                    SpaceAlignment.SPACE_AFTER_TEXT.value -> {
                        for (i in 0 until width - text.length) {
                            finalText = finalText.plus(" ")
                        }
                        finalText
                    }

                    SpaceAlignment.SPACE_BOTH_SIDE.value -> {
                        for (i in 0 until width - text.length) {
                            finalText = if (i < (width - text.length) / 2) {
                                " $finalText"
                            } else {
                                StringBuilder(finalText).append(" ").toString()
                            }
                        }
                        finalText
                    }

                    SpaceAlignment.SPACE_BEFORE_TEXT.value -> {
                        for (i in 0 until width - text.length) {
                            finalText = " $finalText"
                        }
                        finalText
                    }

                    else -> finalText
                }
            }
        }
    }


    /* private fun getAccurateText(
         text: String,
         width: Int,
         alignment: SpaceAlignment
     ): String {
         val trimmed = text.take(width)
         val padding = width - trimmed.length

         if (padding <= 0) return trimmed

         return when (alignment) {
             SpaceAlignment.SPACE_AFTER_TEXT ->
                 trimmed + " ".repeat(padding)

             SpaceAlignment.SPACE_BEFORE_TEXT ->
                 " ".repeat(padding) + trimmed

             SpaceAlignment.SPACE_BOTH_SIDE -> {
                 val left = padding / 2
                 val right = padding - left
                 " ".repeat(left) + trimmed + " ".repeat(right)
             }
         }
     }*/


    /**
     * Format number to two decimals without rounding
     */
    private fun formatToTwoDecimals(value: Double): String {
        return String.format(Locale.US, "%.2f", value)
    }

    fun Double.formatWithCommaIfNeeded(): String {
        return if (this >= 1000) {
            String.format("$%,.2f", this)
        } else {
            String.format("$%.2f", this)
        }
    }
    /**
     * Format number with comma if needed
     */
    private fun formatWithComma(value: Double): String {
        return CURRENCY_FORMAT.format(value)
    }

    /**
     * Format string number with comma
     */
    private fun formatStringWithComma(value: String): String {
        val doubleValue = value.toDoubleOrNull() ?: 0.0
        return formatWithComma(doubleValue)
    }

    /**
     * Format phone number (US format)
     */
    private fun formatPhoneNumber(phone: String): String {
        if (phone.length != 12 || !phone.startsWith("+1")) {
            throw IllegalArgumentException("Invalid phone number format")
        }
        val countryCode = phone.substring(0, 2)
        val areaCode = phone.substring(2, 5)
        val prefix = phone.substring(5, 8)
        val lineNumber = phone.substring(8)
        return "$countryCode ($areaCode) $prefix-$lineNumber"
    }

    /**
     * Format AIO Cafe number (Pakistan format)
     */
    private fun formatAIOCafeNumber(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.length == 10 && digits.startsWith("0") -> {
                "0${digits.substring(1, 4)}-${digits.substring(4, 7)}-${digits.substring(7)}"
            }

            digits.length == 11 && digits.startsWith("92") -> {
                "0${digits.substring(2, 5)}-${digits.substring(5, 8)}-${digits.substring(8)}"
            }

            else -> phone
        }
    }

    /**
     * Get date and time array
     */
    private fun getDateTime(): Array<String?> {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return arrayOf(
            dateFormat.format(calendar.time),
            timeFormat.format(calendar.time)
        )
    }

    /**
     * Generate items section
     */
    private fun generateItemsSection(config: PrinterConfig): String {
        val items = StringBuilder()

        items.appendLine("ITEMS")
        items.appendLine(generateSeparator(SEPARATOR_CHAR))

        config.ticketData.items.forEach { item ->
            items.appendLine("${item.quantity}x ${item.itemName}")

            // Modifiers if enabled and available
            if (config.displayItemModifiers && item.modifiers.isNotEmpty()) {
                item.modifiers.forEach { modifier ->
                    val modifierText = if (modifier.price > "0") {
                        "   + ${modifier.modifierName}"
                    } else {
                        "   + ${modifier.modifierName}"
                    }
                    items.appendLine(modifierText)
                }
            }

            // Special instructions
            item.specialInstructions?.let {
                items.appendLine("   Note: $it")
            }

            // Item total
            items.appendLine()
        }

        return items.toString()
    }

    /**
     * Generate payment section
     */
    private fun generatePaymentSection(config: PrinterConfig): String {
        val payment = StringBuilder()

        payment.appendLine("PAYMENT SUMMARY")
        payment.appendLine(generateSeparator(SEPARATOR_CHAR))
        return payment.toString()
    }

    /**
     * Generate receipt footer
     */
    private fun generateFooter(config: PrinterConfig): String {
        val footer = StringBuilder()

        footer.appendLine(generateSeparator(DOUBLE_SEPARATOR_CHAR))

        // Special notes if available
        config.ticketData.notes?.let {
            footer.appendLine("Notes: $it")
            footer.appendLine()
        }

        // Special instructions if available
        config.ticketData.specialInstructions?.let {
            footer.appendLine("Special Instructions:")
            footer.appendLine(it)
            footer.appendLine()
        }

        // Customer copy footer text
        if (config.showFooterTextOnCustomerCopy) {
            footer.appendLine(centerText(config.customerCopyFooterText))
        }

        footer.appendLine()
        footer.appendLine(centerText("Thank you for your business!"))

        return footer.toString()
    }

    /**
     * Center text within line width
     */
    private fun centerText(text: String): String {
        if (text.length >= LINE_WIDTH) {
            return text.substring(0, LINE_WIDTH)
        }

        val padding = (LINE_WIDTH - text.length) / 2
        return " ".repeat(padding) + text
    }

    /**
     * Generate separator line
     */
    private fun generateSeparator(char: String): String {
        return char.repeat(LINE_WIDTH)
    }

    /**
     * Get receipt width based on printer template
     */
    private fun getReceiptWidth(template: PrinterSizeTemplate): Int {
        return when (template) {
            PrinterSizeTemplate.SMALL -> 32
            PrinterSizeTemplate.MEDIUM -> 48
            PrinterSizeTemplate.LARGE -> 64
            PrinterSizeTemplate.XX_LARGE -> 32
            PrinterSizeTemplate.XLARGE -> 80
        }
    }

    fun loopForPrinting(time: Int, outputStream: OutputStream) {
        for (i in 0 until time) {
            printNewLine(outputStream)
        }
    }

    /**
     * Print a separator bar (line of dashes) centered
     */
    fun printingBAR(
        outputStream: OutputStream,
        printerSizeTemplate: PrinterSizeTemplate,
        size: Int? = null
    ) {
        val charactersPerLine = printerSizeTemplate.printTemplate.normalCharactersPerLine
        val barSize = size ?: charactersPerLine
        val separatorText = "-".repeat(barSize)

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = separatorText,
            style = TextStyle.CENTER_NORMAL_NEXT_LINE,
            printSizeTemplate = printerSizeTemplate
        )
    }

    /**
     * Print receipt titles at specific positions (ITEM, PRICE, QTY, TOTAL)
     */
    fun printReceiptTitles(
        outputStream: OutputStream,
        printerSizeTemplate: PrinterSizeTemplate,
        title1: String,
        title2: String,
        title3: String,
        title4: String,
        title2Size: Int = 10,
        title3Size: Int = 5,
        title4Size: Int = 10,
        title1Alignment: SpaceAlignment = SpaceAlignment.SPACE_AFTER_TEXT,
        title2Alignment: SpaceAlignment = SpaceAlignment.SPACE_BOTH_SIDE,
        title3Alignment: SpaceAlignment = SpaceAlignment.SPACE_BOTH_SIDE,
        title4Alignment: SpaceAlignment = SpaceAlignment.SPACE_BEFORE_TEXT,
    ) {
        Log.d("printReceiptTitles", "printReceiptTitles: ${printerSizeTemplate.printTemplate}")
        val ticketDataDesSize = printerSizeTemplate.printTemplate.ticketDataDescSize
        Log.d(
            "printReceiptTitles",
            "printReceiptTitles: ${printerSizeTemplate.printTemplate.ticketDataDescSize}"
        )
        var position = 0
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(title1, ticketDataDesSize, title1Alignment.value),
            style = TextStyle.custom(
                characterPosition = position,
                isBold = false,
            ),
            printSizeTemplate = printerSizeTemplate
        )

        position += (ticketDataDesSize)

        // Print title2
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(title2, title2Size, title2Alignment.value),
            style = TextStyle.custom(
                characterPosition = position,
                isBold = false
            ),
            printSizeTemplate = printerSizeTemplate
        )

        position += (title2Size)

        // Print title3
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(title3, title3Size, title3Alignment.value),
            style = TextStyle.custom(
                characterPosition = position,
                align = TextAlign.CENTER,
                isBold = false
            ),
            printSizeTemplate = printerSizeTemplate
        )

        position += (title3Size)

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(title4, title4Size, title4Alignment.value),
            style = TextStyle.custom(
                characterPosition = position,
                isBold = false,
                align = TextAlign.RIGHT,
                isNextLine = true
            ),
            printSizeTemplate = printerSizeTemplate
        )
    }

}


