package xyz.crearts.iot.registry.service

import org.springframework.stereotype.Service
import xyz.crearts.iot.registry.rpc.dispatcher.JsonRpcDispatcher
import xyz.crearts.iot.registry.rpc.annotation.JsonRpcMethod

/**
 * @author ivan.kishchenko
 * email ivan.kishchenko@lazada.com
 */
@Service
class Maintenance(private val dispatcher: JsonRpcDispatcher) {
    @JsonRpcMethod
    fun jsonRpcMethods(): Collection<String> {
        return dispatcher.methods()
    }
}