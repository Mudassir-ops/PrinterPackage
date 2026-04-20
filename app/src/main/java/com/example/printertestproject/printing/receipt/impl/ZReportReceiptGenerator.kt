package com.example.printertestproject.printing.receipt.impl

import com.example.printertestproject.printing.commands.EscPosBuilder
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.enums.TextAlign
import com.example.printertestproject.printing.receipt.BaseReceiptGenerator
import java.io.OutputStream

/**
 * Z Report receipt generator
 */
class ZReportReceiptGenerator(printerSize: PrinterSize) : BaseReceiptGenerator(printerSize) {
    
    override fun buildContent(outputStream: OutputStream, config: PrinterConfig) {
        val builder = EscPosBuilder()
        
        builder.setFontSize(2, 2)
        builder.setBold(true)
        builder.setAlign(TextAlign.CENTER.value)
        builder.appendLine("Z REPORT")
        builder.lineFeed(2)
        
        builder.setFontSize(1, 1)
        builder.setBold(false)
        builder.setAlign(TextAlign.LEFT.value)

        // Z Report data would come from additional config
        // This is a placeholder structure
        
        builder.lineFeed(2)
        builder.cutPaper()
        
        builder.writeTo(outputStream)
    }
}




