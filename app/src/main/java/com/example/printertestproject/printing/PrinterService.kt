package com.example.printertestproject.printing

import android.util.Log
import com.example.printertestproject.printing.config.PrinterConfig
import com.example.printertestproject.printing.enums.PrinterSize
import com.example.printertestproject.printing.network.SocketConnection
import com.example.printertestproject.printing.receipt.ReceiptFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.Socket


class PrinterService {
    
    companion object {
        private const val TAG = "PrinterService"
    }
    
    private val socketConnection = SocketConnection()

    /**
     * Print result sealed class
     */
    sealed class PrintResult {
        object Success : PrintResult()
        data class Failure(val error: String, val exception: Throwable? = null) : PrintResult()
    }

    /**
     * Main print method - the single entry point for printing
     *
     * @param config Complete printer configuration
     * @return PrintResult indicating success or failure
     */
    suspend fun print(config: PrinterConfig): PrintResult {
        return withContext(Dispatchers.IO) {
            try {
                Log.i(TAG, "Starting print job for order: ${config.ticketData.orderNumber}")
                val validationResult = validateConfig(config)
                if (validationResult != null) {
                    return@withContext PrintResult.Failure(validationResult)
                }

                // Create receipt generator based on config
                val receiptGenerator = ReceiptFactory.createFromConfig(config)
                val printerSize = PrinterSize.fromTemplate(config.printerSizeTemplate)
                
                Log.d(TAG, "Receipt generator created: ${config.receiptType}")
                
                // Print multiple copies if specified
                repeat(config.printCopies) { copyNumber ->
                    if (config.printCopies > 1) {
                        Log.d(TAG, "Printing copy ${copyNumber + 1} of ${config.printCopies}")
                    }
                    
                    val printResult = printToPrinter(config, receiptGenerator)
                    if (printResult is PrintResult.Failure) {
                        return@withContext printResult
                    }
                }
                
                Log.i(TAG, "Print job completed successfully for order: ${config.ticketData.orderNumber}")
                PrintResult.Success
                
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error during printing", e)
                PrintResult.Failure(
                    error = "Unexpected printing error: ${e.message}",
                    exception = e
                )
            }
        }
    }
    
    /**
     * Print receipt to printer via socket connection
     */
    private suspend fun printToPrinter(
        config: PrinterConfig,
        receiptGenerator: com.example.printertestproject.printing.receipt.ReceiptGenerator
    ): PrintResult {
        var socket: Socket? = null
        
        return try {
            val connectionResult = socketConnection.connect(config.address, config.port)
            
            connectionResult.fold(
                onSuccess = { connectedSocket ->
                    socket = connectedSocket
                    Log.d(TAG, "Socket connection established")

                    val outputStream = socket.getOutputStream()
                    
                    // Generate and write receipt using the receipt generator
                    val success = receiptGenerator.generate(outputStream, config)
                    
                    if (success) {
                        Log.d(TAG, "Print data sent successfully")
                        PrintResult.Success
                    } else {
                        Log.e(TAG, "Failed to generate receipt")
                        PrintResult.Failure(
                            error = "Failed to generate receipt content",
                            exception = null
                        )
                    }
                },
                onFailure = { exception ->
                    Log.e(TAG, "Socket connection failed: ${exception.message}")
                    PrintResult.Failure(
                        error = "Connection failed: ${exception.message}",
                        exception = exception
                    )
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error during printing", e)
            PrintResult.Failure(
                error = "Printing failed: ${e.message}",
                exception = e
            )
        } finally {
            socketConnection.closeSocket(socket)
        }
    }

    /**
     * Test printer connectivity using PrinterConfig
     */
    suspend fun testConnection(config: PrinterConfig): Boolean {
        return testConnection(config.address, config.port)
    }
    
    /**
     * Test printer connectivity using address and port
     */
    suspend fun testConnection(address: String, port: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Testing connection to $address:$port")
                socketConnection.testConnection(address, port)
            } catch (e: Exception) {
                Log.e(TAG, "Connection test failed", e)
                false
            }
        }
    }

    /**
     * Get printer status (basic connectivity check)
     */
    suspend fun getPrinterStatus(config: PrinterConfig): String {
        return withContext(Dispatchers.IO) {
            try {
                val isConnected = socketConnection.testConnection(config.address, config.port)
                if (isConnected) {
                    "Printer is online and ready"
                } else {
                    "Printer is offline or unreachable"
                }
            } catch (e: Exception) {
                "Error checking printer status: ${e.message}"
            }
        }
    }

    /**
     * Validate printer configuration
     */
    private fun validateConfig(config: PrinterConfig): String? {
        // Validate IP address
        if (!socketConnection.isValidIpAddress(config.address)) {
            return "Invalid printer IP address: ${config.address}"
        }
        
        // Validate port
        if (!socketConnection.isValidPort(config.port)) {
            return "Invalid printer port: ${config.port}"
        }
        
        // Validate ticket data
        if (config.ticketData.items.isEmpty()) {
            return "Ticket data must contain at least one item"
        }
        
       /* // Validate payment amount
        try {
            val totalAmount = config.paymentUtilObject.totalAmount.toDoubleOrNull()
            if (totalAmount == null || totalAmount <= 0.0) {
                return "Total amount must be greater than zero"
            }
        } catch (e: Exception) {
            return "Invalid total amount format: ${config.paymentUtilObject.totalAmount}"
        }*/

        return null
    }
}
