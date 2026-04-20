package com.example.printertestproject.printing.receipt.impl

import com.example.printertestproject.printing.commands.EscPosBuilder
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.enums.TextAlign
import com.example.printertestproject.printing.receipt.BaseReceiptGenerator
import com.example.printertestproject.printing.template.CustomerCopyTemplate
import com.example.printertestproject.printing.template.ReceiptTemplate
import java.io.OutputStream

/**
 * Customer copy receipt generator
 */
class CustomerCopyReceiptGenerator(printerSize: PrinterSize) : BaseReceiptGenerator(printerSize) {
    
    override fun buildContent(outputStream: OutputStream, config: PrinterConfig) {
        val template = CustomerCopyTemplate()
        
        template.printCustomerReceiptHeader(outputStream, config)
        template.printItemsSection(outputStream, config)
        template.printCalculationSection(outputStream, config)
        if (config.paymentMethod=="Card"){
            template.printCardDetails(outputStream, config)
        }
        if (config.appName=="POS"){
            template.printTipSignatureSection(outputStream,config)
        }
        template.printCustomerReceiptFooter(outputStream, config)

        val builder = EscPosBuilder()
        builder.lineFeed(2)
        builder.cutPaper()
        builder.writeTo(outputStream)
    }
}




