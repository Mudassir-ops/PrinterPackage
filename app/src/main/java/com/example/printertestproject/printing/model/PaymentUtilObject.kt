package com.example.printertestproject.printing.model


data class PaymentUtilObject(
    val amounts: Amounts,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val card: CardDetails? = null,
    val isPartialPayment: Boolean = false,
)

data class Amounts(
    val discountAmount: String,
    val subtotal: String,
    val tax: String,
    val discount: String?=null,
    val tip: String?=null,
    val total: String,
    val remainingAmount: String?=null,
    val amountPaid: String?=null,
    val currency: String = "USD",
    val serviceChargeBreakdown: Map<String, Double>? = null

)

enum class PaymentMethod {
    CASH,
    CARD,
    WALLET,
    GIFT_CARD,
    SPLIT
}

enum class PaymentStatus {
    INITIATED,
    AUTHORIZED,
    CAPTURED,
    PARTIALLY_PAID,
    FAILED,
    VOIDED,
}

data class CardDetails(
    val cardType: String?=null,
    val lastFour: String,
    val entryMethod: EntryMode,
    val cvm: String? = null,
    val aid: String?=null,
    val authCode: String?=null,
    val transactionId: String?=null
)

enum class EntryMode {
    CHIP, TAP, SWIPE, MANUAL
}






