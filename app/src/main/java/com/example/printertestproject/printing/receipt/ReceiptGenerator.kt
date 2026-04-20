package com.example.printertestproject.printing.receipt

import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import java.io.OutputStream

interface ReceiptGenerator {

    fun generate(outputStream: OutputStream, config: PrinterConfig): Boolean
}

abstract class BaseReceiptGenerator(
    protected val printerSize: PrinterSize
) : ReceiptGenerator {

    protected val charsPerLine: Int = printerSize.charsPerLine

    protected abstract fun buildContent(outputStream: OutputStream, config: PrinterConfig)
    
    override fun generate(outputStream: OutputStream, config: PrinterConfig): Boolean {
        return try {
            buildContent(outputStream, config)
            true
        } catch (e: Exception) {
            false
        }
    }
}
