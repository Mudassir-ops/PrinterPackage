package com.example.printertestproject.printing.commands

/**
 * Created by https://goo.gl/UAfmBd on 2/6/2017.
 */
object PrinterCommands {
    const val HT: Byte = 0x9
    const val LF: Byte = 0x0A
    const val CR: Byte = 0x0D
    const val ESC: Byte = 0x1B
    const val DLE: Byte = 0x10
    const val GS: Byte = 0x1D
    const val FS: Byte = 0x1C
    const val STX: Byte = 0x02
    const val US: Byte = 0x1F
    const val CAN: Byte = 0x18
    const val CLR: Byte = 0x0C
    const val EOT: Byte = 0x04

    val INIT: ByteArray = byteArrayOf(27, 64)
    val ESC_FONT_COLOR_DEFAULT: ByteArray = byteArrayOf(0x1B, 'r'.code.toByte(), 0x00)
    val FS_FONT_ALIGN: ByteArray = byteArrayOf(
        0x1C, 0x21, 1, 0x1B,
        0x21, 1
    )
    val ESC_ALIGN_LEFT: ByteArray = byteArrayOf(0x1b, 'a'.code.toByte(), 0x00)
    val ESC_ALIGN_RIGHT: ByteArray = byteArrayOf(0x1b, 'a'.code.toByte(), 0x02)
    val ESC_ALIGN_CENTER: ByteArray = byteArrayOf(0x1b, 'a'.code.toByte(), 0x01)
    val ESC_CANCEL_BOLD: ByteArray = byteArrayOf(0x1B, 0x45, 0)

    /** */
    val ESC_HORIZONTAL_CENTERS: ByteArray = byteArrayOf(0x1B, 0x44, 20, 28, 0)
    val ESC_CANCEL_HORIZONTAL_CENTERS: ByteArray = byteArrayOf(0x1B, 0x44, 0)

    /** */
    val ESC_ENTER: ByteArray = byteArrayOf(0x1B, 0x4A, 0x40)
    val PRINT_TEST: ByteArray = byteArrayOf(0x1D, 0x28, 0x41)
    val ESC_BOLD_ON: ByteArray = byteArrayOf(0x1B, 0x45, 0x01)
    val ESC_BOLD_OFF: ByteArray = byteArrayOf(0x1B, 0x45, 0x00)
    var FEED_LINE: ByteArray = byteArrayOf(10)
    var SELECT_FONT_A: ByteArray = byteArrayOf(20, 33, 0)
    var SET_BAR_CODE_HEIGHT: ByteArray = byteArrayOf(29, 104, 100)
    var PRINT_BAR_CODE_1: ByteArray = byteArrayOf(29, 107, 2)
    var SEND_NULL_BYTE: ByteArray = byteArrayOf(0x00)
    var SELECT_PRINT_SHEET: ByteArray = byteArrayOf(0x1B, 0x63, 0x30, 0x02)
    var FEED_PAPER_AND_CUT: ByteArray = byteArrayOf(0x1D, 0x56, 66, 0x00)
    var CUT_PAPER: ByteArray = byteArrayOf(29, 86, 0)
    var SELECT_CYRILLIC_CHARACTER_CODE_TABLE: ByteArray = byteArrayOf(0x1B, 0x74, 0x11)
    var SELECT_BIT_IMAGE_MODE: ByteArray = byteArrayOf(0x1B, 0x2A, 33, -128, 0)
    var SET_LINE_SPACING_24: ByteArray = byteArrayOf(0x1B, 0x33, 24)
    var SET_LINE_SPACING_30: ByteArray = byteArrayOf(0x1B, 0x33, 30)
    var TRANSMIT_DLE_PRINTER_STATUS: ByteArray = byteArrayOf(0x10, 0x04, 0x01)
    var TRANSMIT_DLE_OFFLINE_PRINTER_STATUS: ByteArray = byteArrayOf(0x10, 0x04, 0x02)
    var TRANSMIT_DLE_ERROR_STATUS: ByteArray = byteArrayOf(0x10, 0x04, 0x03)
    var TRANSMIT_DLE_ROLL_PAPER_SENSOR_STATUS: ByteArray = byteArrayOf(0x10, 0x04, 0x04)

    // Print config "mode"
    val PRINT_MODE_NORMAL_TEXT_SIZE = byteArrayOf(0x1B, 0x21, 0x03) // 0- normal size text
    val PRINT_MODE_BOLD_TEXT_ONLY = byteArrayOf(0x1B, 0x21, 0x08) // 1- only bold text
    val PRINT_MODE_BOLD_WITH_MEDIUM_TEXT_SIZE = byteArrayOf(0x1B, 0x21, 0x20) // 2- bold with medium text
    val PRINT_MODE_BOLD_WITH_LARGE_TEXT_SIZE = byteArrayOf(0x1B, 0x21, 0x10) // 3- bold with large text

    val RESET_TEXT_SIZE = byteArrayOf(0x1B, 0x21, 0x03)
    val RESET_TEXT_ALIGNMENT = byteArrayOf(0x1B, 0x61, 0x00)
}