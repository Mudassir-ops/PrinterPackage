package com.example.printertestproject.printing.enums

import com.example.printertestproject.printing.config.PrinterSizeTemplate

enum class PrinterSize(val charsPerLine: Int, val description: String) {
    SIZE_1X1(48, "Normal (1x1)"),
    SIZE_2X2(24, "Double (2x2)"),
    SIZE_3X3(12, "Triple (3x3)");
    
    companion object {
        fun fromTemplate(template: PrinterSizeTemplate): PrinterSize {
            val charsPerLine = template.printTemplate.normalCharactersPerLine
            
            return when {
                charsPerLine >= 48 -> SIZE_1X1
                charsPerLine >= 24 -> SIZE_2X2
                else -> SIZE_3X3
            }
        }
    }
}
