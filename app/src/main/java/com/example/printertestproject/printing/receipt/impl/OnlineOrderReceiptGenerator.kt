package com.example.printertestproject.printing.receipt.impl

import com.example.printertestproject.printing.commands.EscPosBuilder
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.enums.TextAlign
import com.example.printertestproject.printing.receipt.BaseReceiptGenerator
import java.io.OutputStream

/**
 * Online order receipt generator
 */
class OnlineOrderReceiptGenerator(printerSize: PrinterSize) : BaseReceiptGenerator(printerSize) {
    
    override fun buildContent(outputStream: OutputStream, config: PrinterConfig) {
        val builder = EscPosBuilder()
        
        // Restaurant header
        builder.setFontSize(2, 2)
        builder.setBold(true)
        builder.setAlign(TextAlign.CENTER.value)
        builder.lineFeed(2)
        
        // Order header
        builder.setFontSize(1, 1)
        builder.setBold(false)
        builder.setAlign(TextAlign.LEFT.value)
        builder.appendLine("Order #: ${config.ticketData.orderNumber}")
        builder.appendLine("Type: ${config.ticketData.orderType}")
        
        builder.lineFeed(1)
        builder.appendLine("-".repeat(charsPerLine))
        builder.lineFeed(1)
        
        // Items
        builder.appendLine("ITEM                    QTY    PRICE")
        builder.appendLine("-".repeat(charsPerLine))
        
        config.ticketData.items.forEach { item ->
            builder.appendLine(item.itemName)
            builder.appendLine("  ${item.quantity}x  ${item.price}")
            
            if (config.displayItemModifiers && item.modifiers.isNotEmpty()) {
                item.modifiers.forEach { modifier ->
                    builder.appendLine("  + ${modifier.modifierName}")
                }
            }
            
            builder.lineFeed(1)
        }
        
        // Payment summary
        builder.appendLine("-".repeat(charsPerLine))
        // Footer
        if (config.showFooterTextOnCustomerCopy) {
            builder.lineFeed(2)
            builder.setAlign(TextAlign.CENTER.value)
            builder.appendLine(config.customerCopyFooterText)
        }
        
        builder.lineFeed(2)
        builder.cutPaper()
        
        builder.writeTo(outputStream)
    }
}




