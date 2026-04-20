package com.example.printertestproject.printing.template

import android.annotation.SuppressLint
import android.util.Log
import com.example.printertestproject.printing.commands.PrinterCommands
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.config.PrinterConstants
import com.example.printertestproject.printing.config.PrinterConstants.signatureTitle
import com.example.printertestproject.printing.config.PrinterConstants.spaceAfterText
import com.example.printertestproject.printing.config.PrinterConstants.spaceBeforeText
import com.example.printertestproject.printing.config.PrinterConstants.spaceBothSide
import com.example.printertestproject.printing.config.PrinterSizeTemplate
import com.example.printertestproject.printing.enums.PrinterTextSizeEnums
import com.example.printertestproject.printing.model.OrderItem
import java.io.IOException
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CustomerCopyTemplate {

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
            isBold = true,
            align = TextAlign.CENTER.value,
            isNextLine = true,
            isHeading = false,
            printSizeTemplate = printerSizeTemplate
        )

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(
                restaurantAddress,
                printerSizeTemplate.printTemplate.normalCharactersPerLine
            ),
            isBold = true,
            isNextLine = true,
            isHeading = false,
            align = TextAlign.CENTER.value,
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
            align = TextAlign.CENTER.value,
            isBold = true,
            isNextLine = true,
            isHeading = false,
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
            isBold = true,
            isNextLine = true,
            isHeading = false,
            align = TextAlign.CENTER.value,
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
                isBold = false,
                isNextLine = true,
                isHeading = false,
                align = TextAlign.CENTER.value,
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
                    isBold = false,
                    isNextLine = true,
                    isHeading = false,
                    align = TextAlign.CENTER.value,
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
                isBold = false,
                isNextLine = true,
                isHeading = false,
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
            makeHeadingAndNormalTxt(
                outputStream,
                heading = "Date: ",
                normal = dateTimeText,
                printerSizeTemplate,
                align = TextAlign.LEFT,
                maxLength = printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft
            )

            makeHeadingAndNormalTxt(
                outputStream,
                heading = "Server: ",
                normal = serverName,
                printerSizeTemplate,
                align = TextAlign.RIGHT,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true,
                maxLength = printerSizeTemplate.printTemplate.halfSectionMaxLength
            )
        }
        val tableNumber = data.table?.tableNo ?: ""
        val guestNumber = data.noOfGuests ?: ""
        if (tableNumber.isNotEmpty() || guestNumber.isNotEmpty()) {
            makeHeadingAndNormalTxt(
                outputStream,
                heading = "Table: ",
                normal = tableNumber,
                printerSizeTemplate,
                align = TextAlign.LEFT,
                maxLength = printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft
            )

            makeHeadingAndNormalTxt(
                outputStream,
                heading = "Guests: ",
                normal = guestNumber,
                printerSizeTemplate,
                align = TextAlign.RIGHT,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true,
                maxLength = printerSizeTemplate.printTemplate.halfSectionMaxLength
            )
        }
        loopForPrinting(1, outputStream)
    }

    fun printItemsSection(
        outputStream: OutputStream,
        config: PrinterConfig
    ) {
        val data = config.ticketData
        val printerSizeTemplate = config.printerSizeTemplate

        printingBAR(outputStream)
        printReceiptTitles(
            outputStream,
            printerSizeTemplate,
            "ITEM",
            "PRICE",
            "QTY",
            "TOTAL",
            title2Alignment = PrinterConstants.spaceAfterText
        )
        printingBAR(outputStream)
        data.items.forEach { item ->
            printItemLine(
                outputStream,
                item,
                printerSizeTemplate,
                config.displayItemModifiers,
                config.showNonPricedModifiersOnFOHReceipts,
            )
        }

        printingBAR(outputStream)
    }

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
            title2Alignment = PrinterConstants.spaceAfterText,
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
                            title2Alignment = spaceAfterText
                        )
                    } else {
                        printReceiptTitles(
                            outputStream,
                            printerSizeTemplate,
                            "   ${nameParts[0]}",
                            if (!displayItemModifiers) "" else modifierPrice.formatWithCommaIfNeeded(),
                            formatToTwoDecimals(modifierQuantity),
                            if (!displayItemModifiers) "" else modifierTotalPrice.formatWithCommaIfNeeded(),

                            title2Alignment = PrinterConstants.spaceAfterText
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
                            title2Alignment = PrinterConstants.spaceAfterText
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
                                title2Alignment = PrinterConstants.spaceAfterText
                            )
                        } else {
                            printReceiptTitles(
                                outputStream,
                                printerSizeTemplate,
                                "   ${nameParts[0]}",
                                "",
                                formatToTwoDecimals(modifierQuantity),
                                "",
                                title2Alignment = PrinterConstants.spaceAfterText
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
                                title2Alignment = PrinterConstants.spaceAfterText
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
                "   Loyalty Points ${item.loyaltyPointsApplied}",
                "",
                "",
                "-${loyaltyDiscount.formatWithCommaIfNeeded()}",

                title2Alignment = PrinterConstants.spaceAfterText
            )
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
                "-${dealDiscount.formatWithCommaIfNeeded()}",
                title2Alignment = PrinterConstants.spaceAfterText
            )

            if (nameSecondLine.isNotEmpty()) {
                printReceiptTitles(
                    outputStream,
                    printerSizeTemplate,
                    "   $nameSecondLine",
                    "",
                    "",
                    "",
                    title2Alignment = PrinterConstants.spaceAfterText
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
                    title2Alignment = PrinterConstants.spaceAfterText
                )
            }
        }
    }

    fun printCalculationSection(
        outputStream: OutputStream,
        config: PrinterConfig
    ) {
        val printerSizeTemplate = config.printerSizeTemplate
        val isTaxInclusive = config.isTaxInclusive
        val calculationData = config.ticketData.paymentInfo?.amounts
        val subTotal = calculationData?.subtotal
        //TODO: Entire Check deal
        val serviceCharges = calculationData?.serviceChargeBreakdown ?: emptyMap()
        val tax = calculationData?.tax

        /*** Need to check Subtotal based on taxInclusive and entire Check ***/
        if (!subTotal.isNullOrEmpty()) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.subtotalTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    subTotal.toDouble().formatWithCommaIfNeeded(),
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    PrinterConstants.spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }
        if (serviceCharges.isNotEmpty()) {
            serviceCharges.forEach { (key, value) ->
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        key, printerSizeTemplate.printTemplate.normalCharactersPerLine - 15,
                        spaceAfterText
                    ),
                    characterPosition = 0,
                    printSizeTemplate = printerSizeTemplate
                )

                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        value.formatWithCommaIfNeeded(),
                        printerSizeTemplate.printTemplate.halfSectionMaxLength,
                        spaceBeforeText
                    ),
                    characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                    isNextLine = true,
                    printSizeTemplate = printerSizeTemplate
                )
            }
        }
        if (!isTaxInclusive) {
            if (!tax.isNullOrEmpty()) {
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        PrinterConstants.taxTitle,
                        printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                        spaceAfterText
                    ),
                    printSizeTemplate = printerSizeTemplate,
                    characterPosition = 0
                )

                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        tax.toDouble().formatWithCommaIfNeeded(),
                        printerSizeTemplate.printTemplate.halfSectionMaxLength,
                        spaceBeforeText
                    ),
                    printSizeTemplate = printerSizeTemplate,
                    characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                    isNextLine = true
                )
            }
        }
        printingBAR(outputStream)


        /**** Section for Total, Tip, amount Paid and Remaining Balance ***/
        val total = calculationData?.total
        val tip = calculationData?.tip
        val amountPaid = calculationData?.amountPaid
        val remainingBalance = calculationData?.remainingAmount

        if (total?.isNotEmpty() == true) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.totalTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                isBold = true,
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )

            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    total.toDouble().formatWithCommaIfNeeded(),
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                isBold = true,
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true,
            )
        }
        if (tip?.isNotEmpty() == true) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.tipTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    tip.toDouble().formatWithCommaIfNeeded(),
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }
        if (amountPaid?.isNotEmpty() == true) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.amountPaid,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                isBold = true,
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    amountPaid.toDouble().formatWithCommaIfNeeded(),
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                isBold = true,
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }
        if (remainingBalance?.isNotEmpty() == true) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.remainingBalnceTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                isBold = true,
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    remainingBalance.toDouble().formatWithCommaIfNeeded(),
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                isBold = true,
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }
        loopForPrinting(3, outputStream)

    }

     fun printCardDetails(
        outputStream: OutputStream,
        config: PrinterConfig
    ) {
        val printerSizeTemplate = config.printerSizeTemplate
        val data = config.ticketData.paymentInfo?.card
        val cardType=data?.cardType
        val lastFour=data?.lastFour
        val entryMethod=data?.entryMethod?.name
        val paymentId=data?.transactionId
        val aid=data?.aid
        val cvm=data?.cvm
        val authCode=data?.authCode

        if (!cardType.isNullOrEmpty()){
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.cardTypeTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    cardType,
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }

        if (!lastFour.isNullOrEmpty()){
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.cardNumberTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                characterPosition = 0,
                printSizeTemplate = printerSizeTemplate
            )

            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    ("**** **** **** $lastFour"),
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    PrinterConstants.spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }

        if (!entryMethod.isNullOrEmpty()) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.inputMethodTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    PrinterConstants.spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    entryMethod,
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }

        if (!paymentId.isNullOrEmpty()){
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.paymentIDTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    PrinterConstants.spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    paymentId,
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    PrinterConstants.spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }

        if (!aid.isNullOrEmpty()){
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.AIDTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                   aid,
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }

        if (!cvm.isNullOrEmpty()){
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.cvmTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft,
                    PrinterConstants.spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )

            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    cvm,
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }

        if (!authCode.isNullOrEmpty()){
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    PrinterConstants.authCodeTitle,
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceAfterText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = 0
            )
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(
                    authCode,
                    printerSizeTemplate.printTemplate.halfSectionMaxLength,
                    spaceBeforeText
                ),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = printerSizeTemplate.printTemplate.rightSectionPosition,
                isNextLine = true
            )
        }
        loopForPrinting(1,outputStream)
    }

    fun printTipSignatureSection(
        outputStream: OutputStream,
        config: PrinterConfig
    ) {
        val printerSizeTemplate = config.printerSizeTemplate
        val data=config.ticketData
        printingBAR(outputStream)
        loopForPrinting(2, outputStream)
        //TODO: Need to understand what is happening here
      /*  printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = addSpacing(findTextBasedOnPaymentMethod(data, position), "$${amount.formatWithoutRoundDoubleToTwoDecimalsAndComma()}", printerSizeTemplate.printTemplate.normalCharactersPerLine - 22),
            align = PrinterTextAlignEnums.ALIGN_CENTER.value,
            isBold = true,
            isNextLine = false,
            printSizeTemplate = printerSizeTemplate,
            isHeading = false
        )*/

        loopForPrinting(2, outputStream)
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = addSpacing("+ Tip", "$" + "_______________", printerSizeTemplate.printTemplate.normalCharactersPerLine - 22),
            align = TextAlign.CENTER.value,
            isBold = true,
            isNextLine = false,
            printSizeTemplate = printerSizeTemplate,
            isHeading = false
        )
        loopForPrinting(2, outputStream)
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = addSpacing("= Total", "$" + "_______________", printerSizeTemplate.printTemplate.normalCharactersPerLine - 22),
            align = TextAlign.CENTER.value,
            isBold = true,
            isNextLine = false,
            printSizeTemplate = printerSizeTemplate,
            isHeading = false
        )
        loopForPrinting(2,outputStream)
        resetTextSettings(outputStream)

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(signatureTitle, printerSizeTemplate.printTemplate.halfSectionMaxLengthLeft, spaceAfterText),
            align = TextAlign.CENTER.value,
            isBold = true,
            isNextLine = true,
            printSizeTemplate = printerSizeTemplate,
            isHeading = false
        )
        loopForPrinting(2, outputStream)


        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(
                "X_________________________________________________________",
                printerSizeTemplate.printTemplate.normalCharactersPerLine - 6,
                spaceAfterText
            ),
            characterPosition = 0,
            isBold = true,
            isNextLine = true,
            printSizeTemplate = printerSizeTemplate
        )

        loopForPrinting(3, outputStream)

        //TODO: Need to understand what is happening here
      /*  val isGiftCardPayment = if (data.payment.isNotEmpty()) {
            data.payment[position].paymentMethod == PaymentMethodsEnum.GIFT_CARD.value
        } else {
            false
        }*/
        val isGiftCardPayment=false
        val suggestTipsList=config.suggestedTip
        if (!isGiftCardPayment) {
            val paidAmount=data.paymentInfo?.amounts?.amountPaid?.toDoubleOrNull() ?: 0.0
            if (suggestTipsList?.isNotEmpty() == true){
                val sortedArray= suggestTipsList.sortedBy { it.order }
                val tip1Amount= (sortedArray[0].value?.times(paidAmount))?.div(100)
                val tip2Amount= (sortedArray[1].value?.times(paidAmount))?.div(100)
                val tip3Amount= (sortedArray[2].value?.times(paidAmount))?.div(100)
                val totalWithTip1= tip1Amount?.let { paidAmount + it }.toString().toDouble().formatWithCommaIfNeeded()
                val totalWithTip2= tip2Amount?.let { paidAmount + it }.toString().toDouble().formatWithCommaIfNeeded()
                val totalWithTip3= tip3Amount?.let { paidAmount + it }.toString().toDouble().formatWithCommaIfNeeded()

                Log.d("printTipSignatureSection", "printTipSignatureSection: ${totalWithTip1}")
                Log.d("printTipSignatureSection", "printTipSignatureSection: ${totalWithTip2}")
                Log.d("printTipSignatureSection", "printTipSignatureSection: ${totalWithTip3}")
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        "Suggested Tip  ",
                        15,
                        spaceAfterText
                    ),
                    align = TextAlign.LEFT.value,
                    isBold = true,
                    isNextLine = false,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false
                )

                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        "${sortedArray[0].value}% (${tip1Amount?.formatWithCommaIfNeeded()}) Total = ",
                        printerSizeTemplate.printTemplate.normalCharactersPerLine - (totalWithTip1.length + 16),
                        spaceBeforeText
                    ),
                    align = TextAlign.RIGHT.value,
                    isBold = false,
                    isNextLine = false,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false
                )
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        totalWithTip1,
                        totalWithTip1.length,
                        spaceBeforeText
                    ),
                    align = TextAlign.RIGHT.value,
                    isBold = true,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false,
                    isNextLine = true
                )

                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        "Amounts        ",
                        15,
                        spaceAfterText
                    ),
                    align = TextAlign.LEFT.value,
                    isBold = true,
                    isNextLine = false,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false
                )
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        "${suggestTipsList[1].value}% (${tip2Amount?.formatWithCommaIfNeeded()}) Total = ",
                        printerSizeTemplate.printTemplate.normalCharactersPerLine  - (totalWithTip1.length + 16),
                        spaceBeforeText
                    ),
                    align = TextAlign.RIGHT.value,
                    isBold = false,
                    isNextLine = false,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false
                )

                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        totalWithTip2,
                        totalWithTip2.length,
                        spaceBeforeText
                    ),
                    align = TextAlign.RIGHT.value,
                    isBold = true,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false,
                    isNextLine = true
                )
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        "               ",
                        15,
                        spaceAfterText
                    ),
                    align = TextAlign.LEFT.value,
                    isBold = true,
                    isNextLine = false,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false
                )
                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        "${suggestTipsList[2].value}% (${tip3Amount?.formatWithCommaIfNeeded()}) Total = ",
                        printerSizeTemplate.printTemplate.normalCharactersPerLine - (totalWithTip1.length + 16),
                        spaceBeforeText
                    ),
                    align = TextAlign.RIGHT.value,
                    isBold = false,
                    isNextLine = false,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false
                )

                printAtAbsoluteHorizontalPosition(
                    outputStream = outputStream,
                    text = getAccurateText(
                        totalWithTip3,
                        totalWithTip3.length,
                        spaceBeforeText
                    ),
                    align = TextAlign.RIGHT.value,
                    isBold = true,
                    printSizeTemplate = printerSizeTemplate,
                    isHeading = false,
                    isNextLine = true
                )
                loopForPrinting(2, outputStream)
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
                isBold = false,
                isNextLine = true,
                align = TextAlign.CENTER.value,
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
            isBold = false,
            isNextLine = true,
            align = TextAlign.CENTER.value,
            printSizeTemplate = printerSizeTemplate
        )
        printNewLine(outputStream)
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getMaxChar(
                customerCopy,
                printerSizeTemplate.printTemplate.normalCharactersPerLine
            ),
            isBold = true,
            isNextLine = true,
            align = TextAlign.CENTER.value,
            printSizeTemplate = printerSizeTemplate
        )
    }

    fun makeHeadingAndNormalTxt(
        outputStream: OutputStream,
        heading: String,
        normal: String,
        printerSizeTemplate: PrinterSizeTemplate,
        align: TextAlign,
        isNextLine: Boolean = false,
        characterPosition: Int = 0,
        maxLength: Int = 24
    ) {
        // val maxLength = 28//FOR SMALL KDS
        // val maxLength = 12 // for KDS Medium,

        val firstPartLength = if (align.value == TextAlign.LEFT.value) {
            heading.length
        } else {
            if (normal.length <= (maxLength - heading.length)) {
                maxLength - normal.length
            } else {
                heading.length
            }
        }

        val space = when (align.value) {
            TextAlign.LEFT.value -> spaceAfterText
            TextAlign.RIGHT.value -> spaceBeforeText
            TextAlign.CENTER.value -> spaceBothSide
            else -> spaceBothSide
        }

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(
                heading,
                firstPartLength,
                space
            ),
            characterPosition = characterPosition,
            printSizeTemplate = printerSizeTemplate,
            isBold = true
        )
        val secondPartLength = maxLength - firstPartLength

        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(
                normal,
                secondPartLength,
                space
            ),
            characterPosition = characterPosition + firstPartLength,
            printSizeTemplate = printerSizeTemplate,
            isNextLine = isNextLine
        )
    }

    private fun printingBAR(outputStream: OutputStream, size: Int = 64) {
        printLine(
            outputStream,
            String(CharArray(size)).replace("\u0000", "-"),
            PrinterTextSizeEnums.SIZE_NORMAL.value,
            TextAlign.CENTER.value,
            false
        )
    }

    fun printLine(
        outputStream: OutputStream,
        msg: String,
        size: Int,
        align: Int,
        isBold: Boolean,
        isNextLine: Boolean = true
    ) {
        try {
            printLineSetting(outputStream, size, align)
            if (isBold) {
                outputStream.write(PrinterCommands.ESC_BOLD_ON)
            }
            outputStream.write(msg.toByteArray())
            if (isNextLine) {
                outputStream.write(PrinterCommands.LF.toInt())
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun printLineSetting(
        outputStream: OutputStream,
        size: Int,
        align: Int
    ) {
        // Print config "mode"
        val cc = byteArrayOf(0x1B, 0x21, 0x03) // 0- normal size text
        val bb = byteArrayOf(0x1B, 0x21, 0x08) // 1- only bold text
        val bb2 = byteArrayOf(0x1B, 0x21, 0x20) // 2- bold with medium text
        val bb3 = byteArrayOf(0x1B, 0x21, 0x10) // 3- bold with large text
        try {
            when (size) {
                PrinterTextSizeEnums.SIZE_NORMAL.value -> outputStream.write(cc)
                PrinterTextSizeEnums.SIZE_BOLD.value -> outputStream.write(bb)
                PrinterTextSizeEnums.SIZE_BOLD_MEDIUM.value -> outputStream.write(bb2)
                PrinterTextSizeEnums.SIZE_BOLD_LARGE.value -> outputStream.write(bb3)
                else -> outputStream.write(cc)
            }
            when (align) {
                TextAlign.LEFT.value -> // left align
                    outputStream.write(PrinterCommands.ESC_ALIGN_LEFT)

                TextAlign.CENTER.value -> // center align
                    outputStream.write(PrinterCommands.ESC_ALIGN_CENTER)

                TextAlign.RIGHT.value -> // right align
                    outputStream.write(PrinterCommands.ESC_ALIGN_RIGHT)

                else -> outputStream.write(PrinterCommands.ESC_ALIGN_LEFT)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun printReceiptTitles(
        outputStream: OutputStream,
        printerSizeTemplate: PrinterSizeTemplate,
        title1: String,
        title2: String,
        title3: String,
        title4: String,
        title2Size: Int = 10,
        title3Size: Int = 5,
        title4Size: Int = 10,
        title1Alignment: Int = PrinterConstants.spaceAfterText,
        title2Alignment: Int = PrinterConstants.spaceBothSide,
        title3Alignment: Int = PrinterConstants.spaceBothSide,
        title4Alignment: Int = PrinterConstants.spaceBeforeText,
        isSpecialRequest: Boolean = false

    ) {
        val ticketDataDesSize = printerSizeTemplate.printTemplate.ticketDataDescSize
        var position = 0
        if (isSpecialRequest) {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(title1, ticketDataDesSize, title1Alignment),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = position
            )
        } else {
            printAtAbsoluteHorizontalPosition(
                outputStream = outputStream,
                text = getAccurateText(title1, ticketDataDesSize, title1Alignment),
                printSizeTemplate = printerSizeTemplate,
                characterPosition = position
            )
        }
        position += (ticketDataDesSize + 1)
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(title2, title2Size, title2Alignment),
            printSizeTemplate = printerSizeTemplate,
            characterPosition = position
        )
        position += (title2Size + 1)
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(title3, title3Size, title3Alignment),
            printSizeTemplate = printerSizeTemplate,
            characterPosition = position
        )

        position += (title3Size + 1)
        printAtAbsoluteHorizontalPosition(
            outputStream = outputStream,
            text = getAccurateText(title4, title4Size, title4Alignment),
            printSizeTemplate = printerSizeTemplate,
            characterPosition = position,
            isNextLine = true
        )
    }

    private fun formatPhoneNumber(phoneNumber: String): String {
        if (phoneNumber.length != 12 || !phoneNumber.startsWith("+1")) {
            throw IllegalArgumentException("Invalid phone number format")
        }

        // Extract parts of the number
        val countryCode = phoneNumber.substring(0, 2) // "+1"
        val areaCode = phoneNumber.substring(2, 5) // "212"
        val prefix = phoneNumber.substring(5, 8) // "555"
        val lineNumber = phoneNumber.substring(8) // "2233"

        // Return the formatted phone number
        return "$countryCode ($areaCode) $prefix-$lineNumber"
    }

    fun printNewLine(outputStream: OutputStream) {
        try {
            outputStream.write(PrinterCommands.FEED_LINE)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun getMaxChar(text: String, maxLength: Int): String {
        return if (text.length > maxLength) {
            text.take(maxLength)
        } else {
            text
        }
    }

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

        resetTextSettings(outputStream)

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
            outputStream.write(text.toByteArray())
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
            val commandBytes = byteArrayOf(0x1B.toByte(), 0x24, n1, n2)
            outputStream.write(commandBytes)
            outputStream.write(text.toByteArray())
        }
//        resetTextSettings(outputStream)
        if (isNextLine) {
            printNewLine(outputStream)
        }
    }

    private fun resetTextSettings(outputStream: OutputStream) {
        val resetHeadingSize = byteArrayOf(0x1B, 0x21, 0x03) // 0- normal size text
        val resetTextSize = byteArrayOf(0x1B, 0x21, 0x03)
        val resetTextAlignment = byteArrayOf(0x1B, 0x61, 0x00)

        try {
            outputStream.write(resetHeadingSize)
            outputStream.write(resetTextSize)
            outputStream.write(resetTextAlignment)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun getN1(total: Int): Byte {
        var n1 = total % 256
        if (n1 > 127) {
            n1 -= 256
        }
        return n1.toByte()
    }

    private fun getN2(total: Int): Byte {
        val n2 = total / 256
        return n2.toByte()
    }

    fun loopForPrinting(time: Int, outputStream: OutputStream) {
        for (i in 0 until time) {
            printNewLine(outputStream)
        }
    }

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
                    PrinterConstants.spaceAfterText -> {
                        for (i in 0 until width - text.length) {
                            finalText = finalText.plus(" ")
                        }
                        finalText
                    }

                    PrinterConstants.spaceBothSide -> {
                        for (i in 0 until width - text.length) {
                            finalText = if (i < (width - text.length) / 2) {
                                " $finalText"
                            } else {
                                StringBuilder(finalText).append(" ").toString()
                            }
                        }
                        finalText
                    }

                    PrinterConstants.spaceBeforeText -> {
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
//            logByteCommand(sizeCommand)
            outputStream.write(sizeCommand)
            outputStream.write(getBoldCommand(isBold))

            val alignmentCommand = when (align) {
                TextAlign.LEFT.value -> byteArrayOf(0x1B, 0x61, 0x00) // Left
                TextAlign.CENTER.value -> byteArrayOf(0x1B, 0x61, 0x01) // Center
                TextAlign.RIGHT.value -> byteArrayOf(0x1B, 0x61, 0x02) // Right
                else -> byteArrayOf(0x1B, 0x61, 0x00)
            }
            outputStream.write(alignmentCommand)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun adjustLineSpacing(
        outputStream: OutputStream,
        printSizeTemplate: PrinterSizeTemplate,
        isHeading: Boolean
    ) {
        val lineSpacing = when (printSizeTemplate) {
            PrinterSizeTemplate.SMALL -> if (isHeading) 48 else 32 // Default line spacing (in dots)
            PrinterSizeTemplate.MEDIUM -> if (isHeading) 56 else 32 // Default line spacing (in dots)
            PrinterSizeTemplate.LARGE -> if (isHeading) 56 else 36 // Default line spacing (in dots)
            PrinterSizeTemplate.XLARGE -> if (isHeading) 56 else 40 // Slightly larger line spacing for medium
            PrinterSizeTemplate.XX_LARGE -> if (isHeading) 64 else 56 // Even larger line spacing for large
        }

        try {
            // ESC 3 n sets line spacing to `n` dots
            val lineSpacingCommand = byteArrayOf(0x1B, 0x33, lineSpacing.toByte())
            outputStream.write(lineSpacingCommand)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun calculateDotsFromCharacterPosition(
        characterPosition: Int,
        totalCharactersPerLine: Int,
        totalDotsPerLine: Int
    ): Int {
        val dotsPerCharacter = totalDotsPerLine / totalCharactersPerLine
        return characterPosition * dotsPerCharacter
    }

    private fun getTextSizeCommand(
        widthScale: Int,
        heightScale: Int,
        isHeading: Boolean,
        printerSizeTemplate: PrinterSizeTemplate
    ): ByteArray {
        val size = if (printerSizeTemplate == PrinterSizeTemplate.MEDIUM) {
            if (isHeading) PrinterTextSizeEnums.SIZE_BOLD_LARGE.value else PrinterTextSizeEnums.SIZE_BOLD.value
        } else if (printerSizeTemplate == PrinterSizeTemplate.LARGE) {
            if (isHeading) PrinterTextSizeEnums.SIZE_BOLD_LARGE.value else PrinterTextSizeEnums.SIZE_BOLD_MEDIUM.value
        } else if (printerSizeTemplate == PrinterSizeTemplate.SMALL) {
            PrinterTextSizeEnums.SIZE_BOLD.value
        } else if (printerSizeTemplate == PrinterSizeTemplate.XLARGE) {
            PrinterTextSizeEnums.SIZE_XLARGE.value
        } else {
            if (isHeading) PrinterTextSizeEnums.SIZE_BOLD_LARGE.value else PrinterTextSizeEnums.SIZE_BOLD_MEDIUM.value
        }

        if (printerSizeTemplate == PrinterSizeTemplate.SMALL && !isHeading) {
            val width =
                if (widthScale > 0) (widthScale - 1) shl 4 else 0 // Shift width to the most significant nibble
            val height =
                if (heightScale > 0) (heightScale - 1) else 0 // Keep height in the least significant nibble
            val n = (width or height).toByte() // Combine width and height
            return byteArrayOf(0x1D, 0x21, n)
        } else {
            val cc = byteArrayOf(0x1B, 0x21, 0x03) // 0- normal size text
            val bb = byteArrayOf(0x1B, 0x21, 0x08) // 1- only bold text
            val bb2 = byteArrayOf(0x1B, 0x21, 0x20) // 2- bold with medium text
            val bb3 = byteArrayOf(0x1B, 0x21, 0x10) // 3- bold with large text
            val large = byteArrayOf(0x1B, 0x21, 0x30)
            return try {
                when (size) {
                    PrinterTextSizeEnums.SIZE_NORMAL.value -> (cc)
                    PrinterTextSizeEnums.SIZE_BOLD.value -> (bb)
                    PrinterTextSizeEnums.SIZE_BOLD_MEDIUM.value -> (bb2)
                    PrinterTextSizeEnums.SIZE_BOLD_LARGE.value -> (bb3)
                    PrinterTextSizeEnums.SIZE_XLARGE.value -> (large)
                    else -> (cc)
                }
            } catch (e: Exception) {
                cc
            }
        }
    }

    private fun getBoldCommand(isBold: Boolean): ByteArray {
        // Set bold ON (0x01) or OFF (0x00)
        val boldState = if (isBold) 0x01 else 0x00
        return byteArrayOf(0x1B, 0x45, boldState.toByte())
    }

    @SuppressLint("SimpleDateFormat")
    private fun getDateTime(): Array<String?> {
        val c = Calendar.getInstance()
        val dateTime = arrayOfNulls<String>(2)

        // Format the date (MM/DD/YYYY)
        val df1 = SimpleDateFormat("MM/dd/yyyy")
        dateTime[0] = df1.format(c.time)

        // Format the time (hh:mm AM/PM)
        val df2 = SimpleDateFormat("hh:mm a") // 12-hour format with AM/PM
        dateTime[1] = df2.format(c.time)

        return dateTime
    }

    private fun addSpacing(msg1: String, msg2: String, limit: Int): String {
        val totalLength = msg1.length + msg2.length
        val spacesToAdd = limit - totalLength
        val leftPadding = spacesToAdd / 2
        val rightPadding = spacesToAdd - leftPadding
        return "${
            msg1.padEnd(
                msg1.length + leftPadding,
                ' '
            )
        }${msg2.padStart(msg2.length + rightPadding, ' ')}"
    }

    @SuppressLint("DefaultLocale")
    fun Double.formatWithCommaIfNeeded(): String {
        return if (this >= 1000) {
            String.format("$%,.2f", this)
        } else {
            String.format("$%.2f", this)
        }
    }

    private fun formatToTwoDecimals(value: Double): String {
        return String.format(Locale.US, "%.2f", value)
    }
}



