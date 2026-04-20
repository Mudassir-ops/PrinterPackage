package com.example.printertestproject.printing.network

import android.util.Log
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException

class SocketConnection {
    
    companion object {
        private const val TAG = "SocketConnection"
        private const val DEFAULT_CONNECT_TIMEOUT_MS = 5000L
        private const val MAX_RETRY_ATTEMPTS = 3

    }

    data class SocketConfig(
        val connectTimeoutMs: Long = DEFAULT_CONNECT_TIMEOUT_MS,
        val maxRetryAttempts: Int = MAX_RETRY_ATTEMPTS,
        val keepAlive: Boolean = true
    )
    
    /**
     * Establish socket connection with retry mechanism
     * 
     * @param address Printer IP address
     * @param port Printer port
     * @param config Socket configuration
     * @return Result<Socket> with either success or failure
     */
    suspend fun connect(
        address: String,
        port: Int,
        config: SocketConfig = SocketConfig()
    ): Result<Socket> {
        return try {
            Log.d(TAG, "Attempting to connect to $address:$port")
            
            var lastException: Exception? = null
            
            repeat(config.maxRetryAttempts) { attempt ->
                try {
                    val socket = createSocket(address, port, config)
                    return Result.success(socket)
                } catch (e: Exception) {
                    lastException = e
                    Log.w(TAG, "Connection attempt ${attempt + 1} failed: ${e.message}")
                    
                    if (attempt < config.maxRetryAttempts - 1) {
                        val delayMs = (attempt + 1) * 1000L
                        Log.d(TAG, "Retrying in ${delayMs}ms...")
                        kotlinx.coroutines.delay(delayMs)
                    }
                }
            }
            
            Result.failure(
                Exception("Failed to connect after ${config.maxRetryAttempts} attempts", lastException)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during connection", e)
            Result.failure(e)
        }
    }
    
    /**
     * Create and configure socket
     */
    private fun createSocket(address: String, port: Int, config: SocketConfig): Socket {
        val socket = Socket()
        
        try {
            socket.keepAlive = config.keepAlive

            val socketAddress = InetSocketAddress(address, port)
            
            socket.connect(socketAddress, config.connectTimeoutMs.toInt())
            
            if (!socket.isConnected || socket.isClosed) {
                throw SocketTimeoutException("Socket connection failed")
            }
            
            Log.d(TAG, "Socket created and connected successfully")
            return socket
            
        } catch (e: Exception) {
            try {
                socket.close()
            } catch (closeException: Exception) {
                Log.w(TAG, "Error closing socket after connection failure", closeException)
            }
            throw e
        }
    }

    fun closeSocket(socket: Socket?) {
        socket?.let {
            try {
                if (!it.isClosed) {
                    it.close()
                    Log.d(TAG, "Socket closed successfully")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error closing socket", e)
            }
        }
    }
    
    /** Validate IP address format **/
    fun isValidIpAddress(address: String): Boolean {
        return try {
            val parts = address.split(".")
            if (parts.size != 4) return false
            
            parts.all { part ->
                val num = part.toInt()
                num in 0..255
            }
        } catch (e: Exception) {
            false
        }
    }
    
    /** Validate port number **/
    fun isValidPort(port: Int): Boolean {
        return port in 1..65535
    }
    
    /**
     * Test socket connectivity
     */
    suspend fun testConnection(address: String, port: Int): Boolean {
        return connect(address, port).fold(
            onSuccess = { socket ->
                Log.i(TAG, "Connection test successful for $address:$port")
                closeSocket(socket)
                true
            },
            onFailure = { exception ->
                Log.w(TAG, "Connection test failed for $address:$port", exception)
                false
            }
        )
    }
}
