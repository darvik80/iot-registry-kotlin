package xyz.crearts.iot.registry.rpc.handler

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import xyz.crearts.iot.registry.rpc.model.JsonRpcRequest

class JsonRpcHandlerTest {
    
    @Test
    fun `test consumer handler`() {
        val result = "testResult"
        val handler = JsonRpcHandlers.consumer { result }
        val request = JsonRpcRequest(1, "test", null)
        val response = handler.execute(request)
        
        assertEquals(1, response.id)
        assertEquals(result, response.result)
        assertEquals(null, response.error)
    }
    
    @Test
    fun `test function handler`() {
        val handler = JsonRpcHandlers.function<String, String> { param -> "Hello, $param!" }
        val request = JsonRpcRequest(1, "test", listOf("World"))
        val response = handler.execute(request)
        
        assertEquals(1, response.id)
        assertEquals("Hello, World!", response.result)
        assertEquals(null, response.error)
    }
    
    @Test
    fun `test producer handler`() {
        var called = false
        val handler = JsonRpcHandlers.producer<String> { param -> 
            called = true
            assertEquals("testParam", param)
        }
        val request = JsonRpcRequest(1, "test", listOf("testParam"))
        val response = handler.execute(request)
        
        assertEquals(1, response.id)
        assertEquals("success", response.result)
        assertEquals(null, response.error)
        assertTrue(called)
    }
    
    @Test
    fun `test handler with invalid params`() {
        val handler = JsonRpcHandlers.consumer { "result" }
        val request = JsonRpcRequest(1, "test", listOf("invalid"))
        val response = handler.execute(request)
        
        assertEquals(1, response.id)
        assertEquals(null, response.result)
        assertNotNull(response.error)
    }
}