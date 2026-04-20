package com.example.printertestproject.printing.commands

import java.io.OutputStream

/**
 * ESC/POS command utilities for thermal printers
 * Provides all standard ESC/POS commands for formatting and printing
 */
object EscPosCommands {
    
    // Alignment Commands
    const val ALIGN_LEFT = 0
    const val ALIGN_CENTER = 1
    const val ALIGN_RIGHT = 2
    
    // Text Size
    const val SIZE_1X1 = 0x00
    const val SIZE_2X2 = 0x11
    const val SIZE_3X3 = 0x22
    
    // Line Feed
    fun lineFeed(n: Int = 1): ByteArray {
        return byteArrayOf(0x1B, 0x64, n.toByte())
    }
    
    // Alignment
    fun setAlign(align: Int): ByteArray {
        return byteArrayOf(0x1B, 0x61, align.toByte())
    }
    
    // Bold
    fun bold(on: Boolean): ByteArray {
        return byteArrayOf(0x1B, 0x45, if (on) 1 else 0)
    }
    
    // Font Size
    fun fontSize(width: Int, height: Int): ByteArray {
        val n = ((width - 1) shl 4) or (height - 1)
        return byteArrayOf(0x1D, 0x21, n.toByte())
    }
    
    // Cut Paper
    fun cutPaper(): ByteArray {
        return byteArrayOf(0x1D, 0x56, 66, 0)
    }
    
    // Initialize Printer
    fun initialize(): ByteArray {
        return byteArrayOf(0x1B, 0x40)
    }
    
    // Print and Feed
    fun printAndFeed(lines: Int = 1): ByteArray {
        return byteArrayOf(0x1B, 0x64, lines.toByte())
    }
    
    // Underline
    fun underline(on: Boolean): ByteArray {
        return byteArrayOf(0x1B, 0x2D, if (on) 1 else 0)
    }
    
    // Reverse Color
    fun reverseColor(on: Boolean): ByteArray {
        return byteArrayOf(0x1D, 0x42, if (on) 1 else 0)
    }
    
    // QR Code
    fun printQRCode(qrCode: String): ByteArray {
        val qrData = qrCode.toByteArray(Charsets.UTF_8)
        return byteArrayOf(
            27, 90, 0, 2, 6,
            (qrData.size % 256).toByte(),
            (qrData.size / 256).toByte()
        ) + qrData
    }
    
    // Barcode
    fun printBarcode(data: String): ByteArray {
        val barcodeData = data.toByteArray(Charsets.UTF_8)
        return byteArrayOf(29, 107, 67, 13) + barcodeData
    }
}

/**
 * Helper class for building ESC/POS command sequences
 */
class EscPosBuilder {
    private val commands = mutableListOf<Byte>()
    
    fun append(bytes: ByteArray): EscPosBuilder {
        commands.addAll(bytes.toList())
        return this
    }
    
    fun appendText(text: String, encoding: String = "UTF-8"): EscPosBuilder {
        commands.addAll(text.toByteArray(Charsets.UTF_8).toList())
        return this
    }
    
    fun appendLine(text: String = ""): EscPosBuilder {
        if (text.isNotEmpty()) {
            commands.addAll(text.toByteArray(Charsets.UTF_8).toList())
        }
        commands.addAll(EscPosCommands.lineFeed(1).toList())
        return this
    }
    
    fun setAlign(align: Int): EscPosBuilder {
        return append(EscPosCommands.setAlign(align))
    }
    
    fun setBold(on: Boolean): EscPosBuilder {
        return append(EscPosCommands.bold(on))
    }
    
    fun setFontSize(width: Int, height: Int): EscPosBuilder {
        return append(EscPosCommands.fontSize(width, height))
    }
    
    fun lineFeed(n: Int = 1): EscPosBuilder {
        return append(EscPosCommands.lineFeed(n))
    }
    
    fun cutPaper(): EscPosBuilder {
        return append(EscPosCommands.cutPaper())
    }
    
    fun initialize(): EscPosBuilder {
        return append(EscPosCommands.initialize())
    }
    
    fun build(): ByteArray {
        return ByteArray(commands.size) { commands[it] }
    }
    
    fun writeTo(outputStream: OutputStream) {
        outputStream.write(build())
        outputStream.flush()
    }
}




