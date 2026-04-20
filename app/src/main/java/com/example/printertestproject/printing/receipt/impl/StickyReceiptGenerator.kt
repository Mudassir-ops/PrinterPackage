package com.example.printertestproject.printing.receipt.impl

import com.example.printertestproject.printing.commands.EscPosBuilder
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.enums.TextAlign
import com.example.printertestproject.printing.receipt.BaseReceiptGenerator
import java.io.OutputStream


class StickyReceiptGenerator(printerSize: PrinterSize) : BaseReceiptGenerator(printerSize) {
    
    override fun buildContent(outputStream: OutputStream, config: PrinterConfig) {
        val builder = EscPosBuilder()
        
        // Guest name and item count (if available)
        builder.setFontSize(2, 2)
        builder.setBold(true)
        builder.setAlign(TextAlign.LEFT.value)

        
        // Separator
        builder.appendLine("-".repeat(charsPerLine))
        builder.lineFeed(1)
        
        // Items with modifiers
        config.ticketData.items.forEach { item ->
            builder.setFontSize(2, 2)
            builder.setBold(false)
            builder.appendLine("${item.quantity}x ${item.itemName}")
            
            // Modifiers in two columns
            if (config.displayItemModifiers && item.modifiers.isNotEmpty()) {
                builder.setFontSize(1, 1)
                val leftModifiers = item.modifiers.filterIndexed { index, _ -> index % 2 == 0 }
                val rightModifiers = item.modifiers.filterIndexed { index, _ -> index % 2 == 1 }
                
                val maxSize = maxOf(leftModifiers.size, rightModifiers.size)
                for (i in 0 until maxSize) {
                    val left = leftModifiers.getOrNull(i)?.modifierName ?: ""
                    val right = rightModifiers.getOrNull(i)?.modifierName ?: ""
                    builder.appendLine(formatTwoColumns(left, right))
                }
            }
            
            // Special request
            item.specialInstructions?.let {
                builder.appendLine("Special Request: $it")
            }
            
            builder.lineFeed(1)
            builder.appendLine("-".repeat(charsPerLine))
            builder.lineFeed(1)
        }
        
        // Footer
        builder.setFontSize(1, 1)
        builder.setBold(true)
        builder.appendLine("Order #: ${config.ticketData.orderNumber}")
        builder.appendLine("Type: ${config.ticketData.orderType}")
        builder.appendLine("Time: 09:00")
        
        builder.lineFeed(2)
        builder.cutPaper()
        
        builder.writeTo(outputStream)
    }
    
    private fun formatTwoColumns(left: String, right: String): String {
        val separator = " | "
        val columnWidth = (charsPerLine - separator.length) / 2
        val leftText = left.take(columnWidth).padEnd(columnWidth)
        val rightText = right.take(columnWidth).padStart(columnWidth)
        return leftText + separator + rightText
    }
}




