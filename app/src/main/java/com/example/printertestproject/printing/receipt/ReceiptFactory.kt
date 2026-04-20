package com.example.printertestproject.printing.receipt

import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.receipt.impl.CustomerCopyReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.KDSReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.KitchenCopyReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.OnlineOrderReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.RefundReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.ServerCheckoutReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.StickyReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.TestPrintReceiptGenerator
import com.example.printertestproject.printing.receipt.impl.ZReportReceiptGenerator

/**
 * Factory for creating receipt generators based on receipt type
 */
object ReceiptFactory {
    
    /**
     * Create receipt generator based on receipt type
     */
    fun createGenerator(
        receiptType: ReceiptType,
        printerSize: PrinterSize
    ): ReceiptGenerator {
        return when (receiptType) {
            ReceiptType.CUSTOMER_COPY -> CustomerCopyReceiptGenerator(printerSize)
            ReceiptType.KITCHEN_COPY -> KitchenCopyReceiptGenerator(printerSize)
            ReceiptType.KDS -> KDSReceiptGenerator(printerSize)
            ReceiptType.STICKY -> StickyReceiptGenerator(printerSize)
            ReceiptType.ONLINE_ORDER -> OnlineOrderReceiptGenerator(printerSize)
            ReceiptType.Z_REPORT -> ZReportReceiptGenerator(printerSize)
            ReceiptType.SERVER_CHECKOUT -> ServerCheckoutReceiptGenerator(printerSize)
            ReceiptType.REFUND -> RefundReceiptGenerator(printerSize)
            ReceiptType.TEST_PRINT -> TestPrintReceiptGenerator(printerSize)
        }
    }
    
    /**
     * Create receipt generator from config
     */
    fun createFromConfig(config: PrinterConfig): ReceiptGenerator {
        val receiptType = when (config.receiptType.lowercase()) {
            "customer copy" -> ReceiptType.CUSTOMER_COPY
            "kitchen copy" -> ReceiptType.KITCHEN_COPY
            "kds" -> ReceiptType.KDS
            "sticky" -> ReceiptType.STICKY
            "online order" -> ReceiptType.ONLINE_ORDER
            "z report" -> ReceiptType.Z_REPORT
            "server checkout" -> ReceiptType.SERVER_CHECKOUT
            "refund" -> ReceiptType.REFUND
            "test print" -> ReceiptType.TEST_PRINT
            else -> ReceiptType.CUSTOMER_COPY
        }
        
        val printerSize = PrinterSize.fromTemplate(config.printerSizeTemplate)
        return createGenerator(receiptType, printerSize)
    }
}




