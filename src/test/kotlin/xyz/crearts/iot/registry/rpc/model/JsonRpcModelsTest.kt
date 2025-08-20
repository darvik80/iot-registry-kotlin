package xyz.crearts.iot.registry.rpc.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class JsonRpcModelsTest {
    
    @Test
    fun `test JsonRpcRequest jsonrpc version`() {
        val request = JsonRpcRequest(1, "testMethod", listOf("param1", "param2"))
        assertEquals("2.0", request.jsonrpc)
    }
    
    @Test
    fun `test JsonRpcRequest properties`() {
        val id = 1
        val method = "testMethod"
        val params = listOf("param1", "param2")
        val request = JsonRpcRequest(id, method, params)
        
        assertEquals(id, request.id)
        assertEquals(method, request.method)
        assertEquals(params, request.params)
    }
    
    @Test
    fun `test JsonRpcRequest with null params`() {
        val request = JsonRpcRequest(1, "testMethod", null)
        assertEquals(1, request.id)
        assertEquals("testMethod", request.method)
        assertEquals(null, request.params)
    }
    
    @Test
    fun `test JsonRpcResponse jsonrpc version`() {
        val response = JsonRpcResponse(1, "result", null)
        assertEquals("2.0", response.jsonrpc)
    }
    
    @Test
    fun `test JsonRpcResponse with result`() {
        val id = 1
        val result = "testResult"
        val response = JsonRpcResponse(id, result, null)
        
        assertEquals(id, response.id)
        assertEquals(result, response.result)
        assertEquals(null, response.error)
    }
    
    @Test
    fun `test JsonRpcResponse with error`() {
        val id = 1
        val error = JsonRpcError.methodNotFound("Method not found")
        val response = JsonRpcResponse(id, null, error)
        
        assertEquals(id, response.id)
        assertEquals(null, response.result)
        assertEquals(error, response.error)
    }
    
    @Test
    fun `test JsonRpcError predefined errors`() {
        val parseError = JsonRpcError.parseError("Parse error")
        assertEquals(-32700, parseError.code)
        assertEquals("Parse error", parseError.message)
        
        val invalidRequest = JsonRpcError.invalidRequest("Invalid request")
        assertEquals(-32600, invalidRequest.code)
        assertEquals("Invalid request", invalidRequest.message)
        
        val methodNotFound = JsonRpcError.methodNotFound("Method not found")
        assertEquals(-32601, methodNotFound.code)
        assertEquals("Method not found", methodNotFound.message)
        
        val invalidParams = JsonRpcError.invalidParams("Invalid params")
        assertEquals(-32602, invalidParams.code)
        assertEquals("Invalid params", invalidParams.message)
        
        val internalError = JsonRpcError.internalError("Internal error")
        assertEquals(-32603, internalError.code)
        assertEquals("Internal error", internalError.message)
    }
}