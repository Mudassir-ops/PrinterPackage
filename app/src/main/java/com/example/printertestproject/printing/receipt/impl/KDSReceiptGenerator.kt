package com.example.printertestproject.printing.receipt.impl

import com.example.printertestproject.printing.commands.EscPosBuilder
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.enums.TextAlign
import com.example.printertestproject.printing.receipt.BaseReceiptGenerator
import java.io.OutputStream

open class KDSReceiptGenerator(printerSize: PrinterSize) : BaseReceiptGenerator(printerSize) {
    
    override fun buildContent(outputStream: OutputStream, config: PrinterConfig) {
        val builder = EscPosBuilder()

        // Order Information
        builder.setFontSize(1, 1)
        builder.setBold(false)
        builder.setAlign(TextAlign.LEFT.value)
        builder.appendLine("Order #: ${config.ticketData.orderNumber}")
        builder.appendLine("Type: ${config.ticketData.orderType}")
        builder.lineFeed(1)
        
        // Separator
        builder.appendLine("-".repeat(charsPerLine))
        builder.lineFeed(1)
        
        // Items
        config.ticketData.items.forEach { item ->
            builder.setFontSize(2, 2)
            builder.setBold(true)
            builder.appendLine("${item.quantity}x ${item.itemName}")
            
            // Modifiers
            if (config.displayItemModifiers && item.modifiers.isNotEmpty()) {
                builder.setFontSize(1, 1)
                builder.setBold(false)
                item.modifiers.forEach { modifier ->
                    builder.appendLine("  + ${modifier.modifierName}")
                }
            }
            
            // Special instructions
            item.specialInstructions?.let {
                builder.appendLine("  Note: $it")
            }
            
            builder.lineFeed(1)
        }
        
        // Footer
        builder.setFontSize(1, 1)
        builder.setBold(true)
        builder.appendLine("-".repeat(charsPerLine))
        builder.appendLine("Time: 1223434")
        
        builder.lineFeed(2)
        builder.cutPaper()
        
        builder.writeTo(outputStream)
    }
}




