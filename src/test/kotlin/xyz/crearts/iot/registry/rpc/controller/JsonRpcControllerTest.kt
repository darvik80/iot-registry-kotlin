package xyz.crearts.iot.registry.rpc.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ArrayNode
import com.fasterxml.jackson.databind.node.ObjectNode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import xyz.crearts.iot.registry.rpc.dispatcher.JsonRpcDispatcher
import xyz.crearts.iot.registry.rpc.handler.JsonRpcHandlers
import xyz.crearts.iot.registry.rpc.model.JsonRpcError
import xyz.crearts.iot.registry.rpc.model.JsonRpcResponse

class JsonRpcControllerTest {

    private lateinit var controller: JsonRpcController
    private lateinit var dispatcher: JsonRpcDispatcher
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        dispatcher = JsonRpcDispatcher()
        objectMapper = ObjectMapper()
        controller = JsonRpcController(dispatcher, objectMapper)

        // 注册一个测试方法
        val testHandler = JsonRpcHandlers.function<String, String> { param ->
            "Hello, $param!"
        }
        dispatcher.register("testMethod", testHandler)
    }

    @Test
    fun `test rpc with single request`() {
        val requestJson = """{"jsonrpc":"2.0","id":1,"method":"testMethod","params":["World"]}"""

        val result = controller.rpc(requestJson)
        assertTrue(result is ObjectNode)

        val resultObject = result as ObjectNode
        assertEquals("2.0", resultObject.get("jsonrpc").asText())
        assertEquals(1, resultObject.get("id").asInt())
        assertEquals("Hello, World!", resultObject.get("result").asText())
    }

    @Test
    fun `test rpc with batch request`() {
        val requestJson = """[{"jsonrpc":"2.0","id":1,"method":"testMethod","params":["World1"]},{"jsonrpc":"2.0","id":2,"method":"testMethod","params":["World2"]}]"""

        val result = controller.rpc(requestJson)
        assertTrue(result is ArrayNode)

        val resultArray = result as ArrayNode
        assertEquals(2, resultArray.size())

        val firstResponse = resultArray[0] as ObjectNode
        assertEquals("2.0", firstResponse.get("jsonrpc").asText())
        assertEquals(1, firstResponse.get("id").asInt())
        assertEquals("Hello, World1!", firstResponse.get("result").asText())

        val secondResponse = resultArray[1] as ObjectNode
        assertEquals("2.0", secondResponse.get("jsonrpc").asText())
        assertEquals(2, secondResponse.get("id").asInt())
        assertEquals("Hello, World2!", secondResponse.get("result").asText())
    }

    @Test
    fun `test rpc with invalid request`() {
        val requestJson = """{"invalid":"request"}"""

        val result = controller.rpc(requestJson)
        assertTrue(result is ObjectNode)

        val resultObject = result as ObjectNode
        assertEquals("2.0", resultObject.get("jsonrpc").asText())
        assertEquals(-32700, resultObject.get("error").get("code").asInt())
    }
}