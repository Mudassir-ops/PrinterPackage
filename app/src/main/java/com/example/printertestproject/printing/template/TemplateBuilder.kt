package com.example.printertestproject.printing.template

import com.example.printertestproject.printing.commands.EscPosBuilder
import com.example.printertestproject.printing.commands.EscPosCommands
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.enums.TextAlign
import java.io.OutputStream

abstract class TemplateBuilder(
    protected val printerSize: PrinterSize
) {
    
    protected val charsPerLine: Int = printerSize.charsPerLine
    
    /**
     * Build and write receipt to output stream
     */
    abstract fun build(outputStream: OutputStream)
    
    /**
     * Generate separator line
     */
    protected fun generateSeparator(char: String = "-"): String {
        return char.repeat(charsPerLine)
    }
    
    /**
     * Center text within line width
     */
    protected fun centerText(text: String): String {
        if (text.length >= charsPerLine) {
            return text.substring(0, charsPerLine)
        }
        val padding = (charsPerLine - text.length) / 2
        return " ".repeat(padding) + text
    }
    
    /**
     * Left align text with padding
     */
    protected fun leftAlignText(text: String, width: Int = charsPerLine): String {
        return text.take(width).padEnd(width)
    }
    
    /**
     * Right align text with padding
     */
    protected fun rightAlignText(text: String, width: Int = charsPerLine): String {
        return text.take(width).padStart(width)
    }
    
    /**
     * Split text into chunks that fit within line width
     */
    protected fun chunkText(text: String, maxLength: Int = charsPerLine): List<String> {
        val chunks = mutableListOf<String>()
        var start = 0
        while (start < text.length) {
            val end = minOf(start + maxLength, text.length)
            chunks.add(text.substring(start, end))
            start = end
        }
        return chunks
    }
    
    /**
     * Format two columns with separator
     */
    protected fun formatTwoColumns(
        left: String,
        right: String,
        separator: String = " | ",
        leftWidth: Int = charsPerLine / 2,
        rightWidth: Int = charsPerLine / 2
    ): String {
        val leftText = left.take(leftWidth).padEnd(leftWidth)
        val rightText = right.take(rightWidth).padStart(rightWidth)
        return leftText + separator + rightText
    }
    
    /**
     * Write text with alignment
     */
    protected fun writeText(
        builder: EscPosBuilder,
        text: String,
        align: TextAlign = TextAlign.LEFT,
        bold: Boolean = false,
        fontSize: Pair<Int, Int>? = null
    ) {
        builder.setAlign(align.value)
        builder.setBold(bold)
        fontSize?.let { (width, height) ->
            builder.setFontSize(width, height)
        }
        builder.appendLine(text)
    }
    
    /**
     * Write separator line
     */
    protected fun writeSeparator(builder: EscPosBuilder, char: String = "-") {
        builder.setAlign(TextAlign.LEFT.value)
        builder.setBold(false)
        builder.appendLine(generateSeparator(char))
    }
}




