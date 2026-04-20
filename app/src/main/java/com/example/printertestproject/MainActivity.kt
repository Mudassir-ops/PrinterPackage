package com.example.printertestproject

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.printertestproject.printing.PrinterService
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.config.PrinterSizeTemplate
import com.example.printertestproject.printing.config.SuggestedTip
import com.example.printertestproject.printing.model.Amounts
import com.example.printertestproject.printing.model.CardDetails
import com.example.printertestproject.printing.model.Customer
import com.example.printertestproject.printing.model.Employee
import com.example.printertestproject.printing.model.EntryMode
import com.example.printertestproject.printing.model.ItemModifier
import com.example.printertestproject.printing.model.OrderItem
import com.example.printertestproject.printing.model.OrderType
import com.example.printertestproject.printing.model.PaymentMethod
import com.example.printertestproject.printing.model.PaymentStatus
import com.example.printertestproject.printing.model.PaymentUtilObject
import com.example.printertestproject.printing.model.Restaurant
import com.example.printertestproject.printing.model.Table
import com.example.printertestproject.printing.model.TicketData
import kotlinx.coroutines.launch
import java.math.BigDecimal

class MainActivity : AppCompatActivity() {
    
    private lateinit var printerService: PrinterService
    private lateinit var printButton: Button
    private lateinit var testConnectionButton: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initializeViews()
        initializePrinterService()
        setupClickListeners()
    }
    
    private fun initializeViews() {
        printButton = findViewById(R.id.printButton)
        testConnectionButton = findViewById(R.id.testConnectionButton)
    }
    
    private fun initializePrinterService() {
        printerService = PrinterService()
    }
    
    private fun setupClickListeners() {
        printButton.setOnClickListener {
            printReceipt()
        }
    }
    
    private fun printReceipt() {
        lifecycleScope.launch {
            try {
                val config = createSamplePrinterConfig()
                val result = printerService.print(config)
                
                when (result) {
                    is PrinterService.PrintResult.Success -> {
                        showToast("Receipt printed successfully!")
                    }
                    is PrinterService.PrintResult.Failure -> {
                        showToast("Print failed: ${result.error}")
                    }
                }
            } catch (e: Exception) {
                showToast("Error: ${e.message}")
            }
        }
    }

    private fun createSamplePrinterConfig(): PrinterConfig {
        // Sample order items
        val items = listOf(
            OrderItem(
                itemName = "French Fries With Chicken Burger",
                quantity = "1",
                price = "4.99"
            ),
            OrderItem(
                itemName = "Burger",
                quantity = "1",
                price = "8.99",
                modifiers = listOf(
                    ItemModifier(
                        modifierName = "Extra Cheese",
                        price = "1.50"
                    )
                )
            ),
            OrderItem(
                itemName = "Chicken",
                quantity = "1",
                price = "1",
                modifiers = listOf(
                    ItemModifier(
                        modifierName = "Extra Mayo",
                        price = "2.50"
                    )
                ),
                loyaltyPointsApplied = 1000,
                isLoyaltyApplied = true,
                specialInstructions = "Please add some extra ketchup"
            )
        )
        val restaurant= Restaurant(name = "Zeejah Cafe", address = "268 E Campbell Ave")
        val customer= Customer(fullName = "Abubakar Sattar", phoneNumber = "+12125552233")
        val employee= Employee(firstName = "Faizan")
        val table= Table(tableNo = "ground")
        val paymentUtil = PaymentUtilObject(
            amounts = Amounts(
                subtotal = "50.00",
                tax = "5.00",
                discountAmount = "0.00",
                discount = null,
                tip = "5.00",
                total = "60.00",
                remainingAmount = null,
                amountPaid = "65.00",
                currency = "USD",
                serviceChargeBreakdown = mapOf(
                    "Service Fee" to 2.50,
                    "Auto gratuity" to 5.50
                )
            ),
            method = PaymentMethod.CARD,
            status = PaymentStatus.CAPTURED,
            card = CardDetails(
                cardType = "VISA",
                lastFour = "4242",
                entryMethod = EntryMode.TAP,
                cvm = "Signature",
                aid = "A0000000031010",
                authCode = "123456",
                transactionId = "PAY_987654321"
            ),
            isPartialPayment = false
        )

        val ticketData = TicketData(
            ticketId = "TKT-${System.currentTimeMillis()}",
            orderNumber = "314",
            items = items,
            noOfGuests = "10",
            restaurant = restaurant,
            orderType = OrderType.DINE_IN,
            customer = customer,
            orderSource = "POS",
            employee = employee,
            table = table,
            specialInstructions = "Please bring extra napkins",
            paymentInfo = paymentUtil
        )

        val suggestedTips= listOf(SuggestedTip(18,1),
            SuggestedTip(30,3),
            SuggestedTip(25,2)
        )


        return PrinterConfig(
            // Printer Information
            address = "10.32.6.118",
            port = 9100,
            
            // Receipt Type
            receiptType = "customer copy",
            
            // Receipt Source
            appName = "POS",
            
            // Template Configuration
            printerSizeTemplate = PrinterSizeTemplate.MEDIUM,
            displayItemModifiers = true,
            displayNotesSpecialRequest = true,
            showNonPricedModifiersOnFOHReceipts = false,
            showFooterTextOnCustomerCopy = true,
            customerCopyFooterText = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book.",
            
            // Business Logic
            isTaxInclusive = false,
            isQuickServe = false,
            printCopies = 1,

            paymentMethod = "Card",
            suggestedTip = suggestedTips,
            
            // Data
            ticketData = ticketData
        )
    }
    
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}