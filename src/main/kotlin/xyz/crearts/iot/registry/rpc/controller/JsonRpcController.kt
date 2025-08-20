package xyz.crearts.iot.registry.rpc.controller

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import xyz.crearts.iot.registry.rpc.dispatcher.JsonRpcDispatcher
import xyz.crearts.iot.registry.rpc.model.JsonRpcRequest
import xyz.crearts.iot.registry.rpc.model.JsonRpcResponse
import xyz.crearts.iot.registry.rpc.model.JsonRpcError

@RestController
class JsonRpcController(private val dispatcher: JsonRpcDispatcher, private val objectMapper: ObjectMapper) {
    @PostMapping("/rpc", consumes = [MediaType.APPLICATION_JSON_VALUE], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun rpc(@RequestBody bodyRaw: String): JsonNode {
        try {
            val body = objectMapper.readTree(bodyRaw)
            if (body.isArray) {
                val responses = objectMapper.createArrayNode()
                for (request in body) {
                    responses.add(
                        dispatcher.dispatch(objectMapper.treeToValue(request, JsonRpcRequest::class.java)).let {
                            objectMapper.valueToTree<JsonNode>(it)
                        })
                }
                return responses
            } else if (body.isObject) {
                val request = objectMapper.treeToValue(body, JsonRpcRequest::class.java)
                val response = dispatcher.dispatch(request)
                return objectMapper.valueToTree<JsonNode>(response)
            } else {
                return objectMapper.valueToTree(
                    JsonRpcResponse(
                        null, null, JsonRpcError.parseError("Invalid request")
                    )
                )
            }
        } catch (e: Exception) {
            return objectMapper.valueToTree(
                JsonRpcResponse(
                    null, null, JsonRpcError.parseError(e.message ?: "Internal error")
                )
            )
        }
    }
}