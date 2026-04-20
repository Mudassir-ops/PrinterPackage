package com.example.printertestproject.printing.receipt.impl

import com.example.printertestproject.printing.commands.EscPosBuilder
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.enums.TextAlign
import com.example.printertestproject.printing.receipt.BaseReceiptGenerator
import java.io.OutputStream


class TestPrintReceiptGenerator(printerSize: PrinterSize) : BaseReceiptGenerator(printerSize) {
    
    override fun buildContent(outputStream: OutputStream, config: PrinterConfig) {
        val builder = EscPosBuilder()
        
        builder.setFontSize(2, 2)
        builder.setBold(true)
        builder.setAlign(TextAlign.CENTER.value)
        builder.appendLine("PRINTER TEST")
        builder.lineFeed(2)
        
        builder.setFontSize(1, 1)
        builder.setBold(false)
        builder.setAlign(TextAlign.LEFT.value)
        builder.appendLine("Printer Size: ${printerSize.description}")
        builder.appendLine("Chars per line: ${printerSize.charsPerLine}")
        builder.appendLine("Date: ${"33"}")
        builder.lineFeed(1)
        
        builder.appendLine("-".repeat(charsPerLine))
        builder.lineFeed(1)
        
        // Test different font sizes
        builder.setFontSize(1, 1)
        builder.appendLine("Normal text (1x1)")
        builder.setFontSize(2, 2)
        builder.appendLine("Double text (2x2)")
        builder.setFontSize(1, 1)
        builder.appendLine("Back to normal")
        builder.lineFeed(1)
        
        // Test alignment
        builder.setAlign(TextAlign.LEFT.value)
        builder.appendLine("Left aligned")
        builder.setAlign(TextAlign.CENTER.value)
        builder.appendLine("Center aligned")
        builder.setAlign(TextAlign.RIGHT.value)
        builder.appendLine("Right aligned")
        builder.lineFeed(1)
        
        builder.setAlign(TextAlign.CENTER.value)
        builder.setBold(true)
        builder.appendLine("TEST SUCCESSFUL")
        
        builder.lineFeed(2)
        builder.cutPaper()
        
        builder.writeTo(outputStream)
    }
}




