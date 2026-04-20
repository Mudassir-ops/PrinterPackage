package com.example.printertestproject.printing.config

object PrinterConstants {

    const val PORT = 9100
    const val zReport = "Z Report"
    const val byAIO = "Powered by AIO"
    const val enjoyYourMeal = "\nEnjoy your meal!"
    const val title = "ITEM                       PRICE    QTY     TOTAL"
    const val partialPayment = "Partial Payment Amount"
    const val remainingBalnce = "Remaining Balance"
    const val printedBy = "Printed By"
    const val printedOn = "Printed On"

    const val salesCategories = "Sales Categories"
    const val revenueCentersTitle = "Revenue Centers"
    const val category = "CATEGORY"
    const val revenueCenter = "REVENUE CENTER"
    const val qty = "QTY"
    const val netSales = "NET SALES"
    const val food = "Food"
    const val liquor = "Liquor"
    const val totalNetSalesTitle = "Total Net Sales"

    const val paymentDetailsTitle = "Payment Details"
    const val cash = "Cash"
    const val creditCard = "Credit Card"
    const val other = "Other"
    const val totalPayments = "Total Payments"
    const val totalPaymentsMinusSales = "Total Payments-Total Sales="

    const val serverTipoutsTitle = "Server Tipouts"
    const val totalCashPayments = "Total Cash Payments"
    const val cashBeforeTipouts = "Cash Before Tipouts"
    const val totalCash = "Total Cash"

    const val totalVoidsTitle = "Total Voids"
    const val voidAmount = "Void Amount"
    const val voidOrderCount = "Void Order Count"
    const val voidItemCount = "Void Item Count"
    const val voidPercentage = "Void Percentage"

    const val labor = "Labor"
    const val totalHours = "Total Hours"
    const val subtotalTitle = "Subtotal"
    const val discountTitle = "Discount"
    const val serviceChargesTitle = "Service Charges"
    const val tipTitle = "Tip"
    const val taxTitle = "Tax"
    const val cashTenderedTitle = "Cash Tendered"
    const val changeDueTitle = "Change Due"
    const val remainingBalnceTitle = "Remaining Balance"
    const val amountPaidTitle = "Amount Paid"
    const val dateTimeTitle = "Date & Time"

    const val depositSummaryTitle = "Deposit Summary"
    const val expectedDeposit = "Expected Deposit"
    const val actualDeposit = "Actual Deposit"
    const val overchargeShortage = "Overcharge/Shortage"

    const val endTitle = "*** END ***"
    const val cardTypeTitle = "Card Type"
    const val cardNumberTitle = "Card Number"
    const val inputMethodTitle = "Input Method"
    const val paymentIDTitle = "Payment ID"
    const val AIDTitle = "AID"
    const val orderIDTitle = "Order ID"
    const val cvmTitle = "CVM"
    const val authCodeTitle = "Auth Code"

    const val dineInTitle = "Dine In"
    const val takeAwayTitle = "Take Away"
    const val deliveryTitle = "Delivery"
    const val thirdPartyTitle = "third-party"

    const val serverCheckoutTitle = "Server Checkout"
    const val serverNameTitle = "Server Name"

    const val clockInTimeTitle = "Clock-In Time"
    const val clockOutTimeTitle = "Clock-Out Time"
    const val totalPaidHoursTitle = "Total Paid Hours"

    const val netSalesPascalTitle = "Net Sales"
    const val grossSalesPascalTitle = "Gross Sales"
    const val creditCardSalesTitle = "Credit Card Sales"
    const val cashSalesTitle = "Cash Collected"
    const val otherSalesTitle = "Other Sales"

    const val creditCardTipsTitle = "Credit Card Tips"
    const val tenderTipsTitle = "Tender Tips"
    const val gratuityTitle = "Gratuity"
    const val restaurantOwesTitle = "Restaurant Owes"
    const val youOwesTitle = "You Owe"
    const val signatureTitle = "Signature:"
    const val customerCopy = "Customer's Copy"
    const val merchentCopy = "Merchant's Copy"

    const val checkoutReportTitle = "Checkout Report"
    const val nameTitle = "Name"
    const val roleTitle = "Role"

    const val employeeSummaryTitle = "Employee Summary"
    const val numberOfShiftsTitle = "Number of Shifts"
    const val shiftTitle = "Shift"
    const val clockInTitle = "Clock In"
    const val clockOutTitle = "Clock Out"

    const val totalHoursWorkedTitle = "Total Hours Worked"
    const val breakHoursTitle = "Break Hours"
    const val guestsServedTitle = "Guests Served"
    const val totalTipsAndGratuityTitle = "Total Tips and Gratuity"

    const val totalSalesTitle = "Total Sales"
    const val discountsPromosTitle = "Discounts & Promos"
    const val voidsTitle = "Voids"
    const val taxesTitle = "Taxes"
    const val refundsTitle = "Refunds"

    const val cashTransactionsTitle = "Cash Transactions"
    const val cardTransactionsTitle = "Card Transactions"
    const val tenderTransactionsTitle = "Tender Transactions"
    const val orderNoTitle = "Order No."
    const val tipsTitle = "Tips"
    const val taxSurchargesTitle = "Tax & SC"

    const val cashReconciliationTitle = "Cash Reconciliation"
    const val taxInclusiveItems = "*All item prices are inclusive of tax"

    const val totalTitle = "Total"
    const val amountPaid = "Amount Paid"

    const val pointsEarned = "Points Earned"
    const val redeemPoint = "Redeemed Points"
    const val currentBalance = "Current Balance"

    const val dealTitle = "Deal:"

    const val someText = "\u0000"

    val newLine = byteArrayOf(13.toByte(), 10.toByte())
    val boldOn = byteArrayOf(27.toByte(), 71.toByte())
    val doubleWideOn = byteArrayOf(27.toByte(), 33.toByte(), 32.toByte())
    val boldAndDoubleWideOff = byteArrayOf(27.toByte(), 72.toByte())
    val compressOn = byteArrayOf(27.toByte(), 33.toByte(), 4.toByte())
    val compressOff = byteArrayOf(27.toByte(), 33.toByte())
    val condensedOn = byteArrayOf(27.toByte(), 15.toByte())
    val condensedOff = byteArrayOf(27.toByte(), 18.toByte())
    val emphasizedOn = byteArrayOf(27.toByte(), 69.toByte())
    val emphasizedOff = byteArrayOf(27.toByte(), 70.toByte())
    val italicOn = byteArrayOf(27.toByte(), 52.toByte())
    val italicOff = byteArrayOf(27.toByte(), 53.toByte())
    val underlineOn = byteArrayOf(27.toByte(), 45.toByte(), 1.toByte())
    val underlineOff = byteArrayOf(27.toByte(), 45.toByte(), 0.toByte())
    val superScriptMode = byteArrayOf(27.toByte(), 83.toByte(), 0.toByte())
    val subScriptMode = byteArrayOf(27.toByte(), 83.toByte(), 1.toByte())
    val scriptModeOff = byteArrayOf(27.toByte(), 84.toByte())

    val resetPrinter = byteArrayOf(27.toByte(), 64.toByte())
    val nextPage = byteArrayOf(12.toByte())
    val resetHeader = byteArrayOf(13.toByte())

    val resetPrinterIntermec = byteArrayOf(27.toByte(), 58.toByte())

    const val spaceAfterText = 0
    const val spaceBothSide = 1
    const val spaceBeforeText = 2

    const val UPDATE_INTERVAL_IN_MILLISECONDS: Long = 500
}
