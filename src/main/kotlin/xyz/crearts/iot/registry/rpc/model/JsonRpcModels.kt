package xyz.crearts.iot.registry.rpc.model

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class JsonRpcRequest(val id: Int?, val method: String, val params: List<Any>?) {
    val jsonrpc: String get() = "2.0"
}

@JsonInclude(JsonInclude.Include.NON_NULL)
data class JsonRpcResponse(val id: Int?, val result: Any?, val error: JsonRpcError?) {
    val jsonrpc: String get() = "2.0"
}

sealed class JsonRpcError(val code: Int, val message: String) {
    class Custom(code: Int, message: String) : JsonRpcError(code, message)

    companion object {
        fun parseError(msg: String) = Custom(-32700, msg)
        fun invalidRequest(msg: String) = Custom(-32600, msg)
        fun methodNotFound(msg: String) = Custom(-32601, msg)
        fun invalidParams(msg: String) = Custom(-32602, msg)
        fun internalError(msg: String) = Custom(-32603, msg)
    }
}