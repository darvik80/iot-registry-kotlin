package xyz.crearts.iot.registry.rpc.dispatcher

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import xyz.crearts.iot.registry.rpc.handler.JsonRpcHandler
import xyz.crearts.iot.registry.rpc.model.JsonRpcRequest
import xyz.crearts.iot.registry.rpc.model.JsonRpcResponse
import xyz.crearts.iot.registry.rpc.model.JsonRpcError

@Component
class JsonRpcDispatcher(private val handlers: MutableMap<String, JsonRpcHandler> = mutableMapOf()) {
    companion object {
        private val log = LoggerFactory.getLogger(JsonRpcDispatcher::class.java)
    }

    fun dispatch(request: JsonRpcRequest): JsonRpcResponse = when {
        request.method.isBlank() ->
            JsonRpcResponse(request.id, null, JsonRpcError.invalidRequest("Invalid request: method is required"))

        !handlers.containsKey(request.method) ->
            JsonRpcResponse(request.id, null, JsonRpcError.methodNotFound("Method not found"))

        else -> try {
            handlers[request.method]!!.execute(request)
        } catch (e: Exception) {
            JsonRpcResponse(request.id, null, JsonRpcError.internalError(e.message ?: "Internal error"))
        }
    }

    @Synchronized
    fun register(method: String, handler: JsonRpcHandler) {
        log.info("Registering method: $method")
        handlers[method] = handler
    }

    fun methods(): Collection<String> = handlers.keys
}