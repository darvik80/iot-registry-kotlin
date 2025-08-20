package xyz.crearts.iot.registry.rpc.websocket

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler
import xyz.crearts.iot.registry.rpc.dispatcher.JsonRpcDispatcher
import xyz.crearts.iot.registry.rpc.model.JsonRpcRequest
import xyz.crearts.iot.registry.rpc.model.JsonRpcResponse
import xyz.crearts.iot.registry.rpc.model.JsonRpcError
import java.util.concurrent.ConcurrentHashMap

@Component
class JsonRpcWebSocketHandler(private val dispatcher: JsonRpcDispatcher, private val objectMapper: ObjectMapper) :
    TextWebSocketHandler() {

    companion object {
        private val log = LoggerFactory.getLogger(JsonRpcWebSocketHandler::class.java)
    }

    private val sessions = ConcurrentHashMap<String, WebSocketSession>()

    override fun afterConnectionEstablished(session: WebSocketSession) {
        sessions[session.id] = session
        log.info("WebSocket connection established: ${session.id}")
    }

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        try {
            val body = objectMapper.readTree(message.payload)
            val response = if (body.isArray) {
                // Обработка пакетного запроса
                val responses = objectMapper.createArrayNode()
                for (request in body) {
                    responses.add(
                        dispatcher.dispatch(objectMapper.treeToValue(request, JsonRpcRequest::class.java)).let {
                            objectMapper.valueToTree<JsonNode>(it)
                        }
                    )
                }
                responses
            } else if (body.isObject) {
                // Обработка одиночного запроса
                val request = objectMapper.treeToValue(body, JsonRpcRequest::class.java)
                val response = dispatcher.dispatch(request)
                objectMapper.valueToTree<JsonNode>(response)
            } else {
                objectMapper.valueToTree<JsonNode>(
                    JsonRpcResponse(
                        null, null, JsonRpcError.parseError("Invalid request")
                    )
                )
            }

            session.sendMessage(TextMessage(objectMapper.writeValueAsString(response)))
        } catch (e: Exception) {
            try {
                val errorResponse = objectMapper.valueToTree<JsonNode>(
                    JsonRpcResponse(
                        null, null, JsonRpcError.parseError(e.message ?: "Internal error")
                    )
                )
                session.sendMessage(TextMessage(objectMapper.writeValueAsString(errorResponse)))
            } catch (sendException: Exception) {
                log.error("Error sending error response: ${sendException.message}", sendException)
            }
        }
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        sessions.remove(session.id)
        log.info("WebSocket connection closed: ${session.id} with status: ${status.code}")
    }

    override fun handleTransportError(session: WebSocketSession, exception: Throwable) {
        sessions.remove(session.id)
        log.error("WebSocket transport error: ${exception.message}", exception)
    }

    // Метод для отправки уведомлений клиентам
    fun sendNotification(method: String, params: List<Any>?) {
        val notification = JsonRpcRequest(null, method, params)
        val response = dispatcher.dispatch(notification)

        val message = objectMapper.valueToTree<JsonNode>(response)
        val textMessage = TextMessage(objectMapper.writeValueAsString(message))

        sessions.values.forEach { session ->
            try {
                session.sendMessage(textMessage)
            } catch (e: Exception) {
                log.error("Error sending notification to session ${session.id}: ${e.message}", e)
            }
        }
    }
}