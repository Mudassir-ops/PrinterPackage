package com.example.printertestproject.printing.model

import java.time.LocalDateTime


data class TicketData(
    val ticketId: String,
    val orderNumber: String,
    val ticketNumber: String? = null,
    val items: List<OrderItem>,
    val specialInstructions: String? = null,
    val orderType: OrderType = OrderType.DINE_IN,
    val orderSource: String? = null,

    val estimatedPickupTime: LocalDateTime? = null,
    val notes: String? = null,
    val status: String? = null,
    val ticketPaymentStatus: String? = null,
    val noOfGuests: String? = null,
    val ticketItems: List<TicketItem> = emptyList(),
    val paymentInfo: PaymentUtilObject? = null,
    val restaurant: Restaurant? = null,
    val restaurantCustomer: Customer? = null,
    val customer: Customer? = null,
    val employee: Employee? = null,
    val table: Table? = null,
    val deal: Deal? = null,
)




data class TicketItem(
    val quantity: String,
    val price: String,
    val specialRequest: String? = null,
    val isLoyaltyApplied: Boolean? = null,
    val loyaltyPointsApplied: Int? = null,
    val deal: Deal? = null,
)

data class OrderItem(
    val itemName: String,
    val quantity: String,
    val price: String,
    val modifiers: List<ItemModifier> = emptyList(),
    val specialInstructions: String? = null,

    val isSplited: Boolean? = null,
    val isLoyaltyApplied: Boolean? = null,
    val loyaltyPointsApplied: Int? = null,
    val paymentInfo: PaymentInfo? = null,
    val isDealGetItem: Boolean? = null,
    val deal: Deal? = null,
)

/**
 * Item modifier data - comprehensive modifier representation
 */
data class ItemModifier(
    val modifierName: String,
    val name: String? = null,
    val price: String,
    val isRequired: Boolean = false,
    val multiplierModifierQuantity: Double = 1.0,
) {
    fun getPriceAsDouble(): Double {
        return price.toDoubleOrNull() ?: 0.0
    }
}

/**
 * Custom item - manually added items
 */
data class CustomItem(
    val id: String? = null,
    val itemName: String,
    val quantity: Int? = null,
    val price: String? = null,
    val unitPrice: String? = null,
    val status: String? = null,
    val isSplited: Boolean? = null,
    val description: String? = null
)

/**
 * Payment information
 */
data class PaymentInfo(
    val actualPrice: Double? = null,
    val tipAmount: Double? = null,
    val totalBill: Double? = null,
    val totalTax: Double? = null,
    val discount: Double? = null,
    val entireDealDiscount: Double? = null,
    val redeemedPoints: Int? = null,
    val pointsEarned: Double? = null,
    val serviceChargeBreakdown: Map<String, Double>? = null,
    val discountInfo: DiscountInfo? = null,
    val itemLevelDealDiscount: Double? = null
)

/**
 * Discount information
 */
data class DiscountInfo(
    val type: String? = null,
    val value: Double? = null,
    val posName: String? = null
)

/**
 * Restaurant information
 */
data class Restaurant(
    val name: String,
    val address: String? = null
)

/**
 * Customer information
 */
data class Customer(
    val fullName: String? = null,
    val phoneNumber: String? = null,
    val email: String? = null,
    val address: String? = null
)

/**
 * Employee information
 */
data class Employee(
    val firstName: String? = null,
    val role: String? = null
)

data class Table(
    val id: String? = null,
    val tableNo: String? = null,
    val status: String? = null
)

data class Deal(
    val name: String,
    val description: String? = null,
    val discountAmount: Double? = null,
    val discountPercentage: Double? = null
)


enum class OrderType(val displayName: String, val value: String) {
    DINE_IN("Dine In", "dine-in"),
    TAKE_OUT("Take Out", "take-away"),
    DELIVERY("Delivery", "delivery"),
    DRIVE_THROUGH("Drive Through", "drive-through"),
    ONLINE("Online Order", "online"),
    PHONE("Phone Order", "phone");
    

    override fun toString(): String = value
    
    companion object {
        /**
         * Convert string to OrderType
         */
        fun fromString(value: String?): OrderType {
            return when (value?.lowercase()) {
                "dine-in", "dine_in", "dine in" -> DINE_IN
                "take-out", "take_out", "takeaway", "take-away", "take away" -> TAKE_OUT
                "delivery" -> DELIVERY
                "drive-through", "drive_through", "drive through" -> DRIVE_THROUGH
                "online" -> ONLINE
                "phone" -> PHONE
                else -> DINE_IN
            }
        }
    }
}




