package xyz.crearts.iot.registry.rpc.dispatcher

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import xyz.crearts.iot.registry.rpc.handler.JsonRpcHandlers
import xyz.crearts.iot.registry.rpc.model.JsonRpcRequest
import xyz.crearts.iot.registry.rpc.model.JsonRpcResponse

class JsonRpcDispatcherTest {
    
    private lateinit var dispatcher: JsonRpcDispatcher
    
    @BeforeEach
    fun setup() {
        dispatcher = JsonRpcDispatcher()
    }
    
    @Test
    fun `test dispatch with registered method`() {
        val handler = JsonRpcHandlers.consumer { "testResult" }
        dispatcher.register("testMethod", handler)
        
        val request = JsonRpcRequest(1, "testMethod", null)
        val response = dispatcher.dispatch(request)
        
        assertEquals(1, response.id)
        assertEquals("testResult", response.result)
        assertEquals(null, response.error)
    }
    
    @Test
    fun `test dispatch with unregistered method`() {
        val request = JsonRpcRequest(1, "unknownMethod", null)
        val response = dispatcher.dispatch(request)
        
        assertEquals(1, response.id)
        assertEquals(null, response.result)
        assertNotNull(response.error)
    }
    
    @Test
    fun `test dispatch with blank method`() {
        val request = JsonRpcRequest(1, "", null)
        val response = dispatcher.dispatch(request)
        
        assertEquals(1, response.id)
        assertEquals(null, response.result)
        assertNotNull(response.error)
    }
    
    @Test
    fun `test register method`() {
        val handler = JsonRpcHandlers.consumer { "testResult" }
        dispatcher.register("testMethod", handler)
        
        val methods = dispatcher.methods()
        assertEquals(1, methods.size)
        assertTrue("testMethod" in methods)
    }
}