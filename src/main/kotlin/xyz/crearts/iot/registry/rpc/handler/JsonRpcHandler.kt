package xyz.crearts.iot.registry.rpc.handler

import xyz.crearts.iot.registry.rpc.model.JsonRpcRequest
import xyz.crearts.iot.registry.rpc.model.JsonRpcResponse
import xyz.crearts.iot.registry.rpc.model.JsonRpcError

interface JsonRpcHandler {
    fun execute(request: JsonRpcRequest): JsonRpcResponse
}

// Упрощенная реализация обработчиков через фабричные методы
object JsonRpcHandlers {
    // Consumer: метод без параметров, с возвращаемым значением
    fun <R : Any> consumer(func: () -> R): JsonRpcHandler = createHandler() {
        require(it.params.isNullOrEmpty()) { "Invalid params" }
        func()
    }

    // Function: метод с параметрами и возвращаемым значением
    fun <R : Any, Arg : Any> function(func: (Arg) -> R): JsonRpcHandler = createHandler() {
        func(it.params?.firstOrNull() as Arg? ?: throw IllegalArgumentException("Invalid params"))
    }

    // Producer: метод с параметрами, без возвращаемого значения (void/Unit)
    fun <Arg : Any> producer(func: (Arg) -> Unit): JsonRpcHandler = createHandler() {
        it.params?.firstOrNull()?.let { arg ->
            func(arg as Arg)
            "success"
        } ?: throw IllegalArgumentException("Invalid params")
    }

    // Фабричный метод для создания обработчиков
    private inline fun createHandler(crossinline block: (JsonRpcRequest) -> Any?): JsonRpcHandler =
        object : JsonRpcHandler {
            override fun execute(request: JsonRpcRequest): JsonRpcResponse = handleRequest(request) { block(request) }
        }

    // Унифицированный обработчик запросов с обработкой ошибок
    private inline fun handleRequest(request: JsonRpcRequest, block: () -> Any?): JsonRpcResponse = try {
        JsonRpcResponse(request.id, block(), null)
    } catch (e: IllegalArgumentException) {
        JsonRpcResponse(request.id, null, JsonRpcError.invalidParams(e.message ?: "Invalid params"))
    } catch (e: Exception) {
        JsonRpcResponse(request.id, null, JsonRpcError.internalError(e.message ?: "Internal error"))
    }
}