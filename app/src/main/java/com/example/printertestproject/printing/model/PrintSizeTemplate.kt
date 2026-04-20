package com.example.printertestproject.printing.model

data class PrintSizeTemplate(
    val normalTextWidth: Int,
    val normalTextSize: Int,
    val normalCharactersPerLine: Int,
    val headingWidth: Int,
    val headingSize: Int,
    val headingCharactersPerLine: Int,
    val totalDotsPerLine: Int = 0,
    val rightSectionPosition: Int = 0,
    val halfSectionMaxLengthLeft: Int = 0,
    val halfSectionMaxLength: Int = 0,
    val ticketDataDescSize: Int = 0
)
