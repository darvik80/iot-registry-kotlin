package xyz.crearts.iot.registry.service

import lombok.extern.slf4j.Slf4j
import org.springframework.stereotype.Service
import xyz.crearts.iot.registry.rpc.annotation.JsonRpcMethod

/**
 * @author ivan.kishchenko
 * email ivan.kishchenko@lazada.com
 */
@Slf4j
@Service
class StubService {
    @JsonRpcMethod("HelloConsumer")
    open fun HelloConsumer(name: String) {
        println("Hello $name")
    }

    @JsonRpcMethod("HelloFunction")
    open fun HelloFunction(name: String): String {
        println("Hello $name")
        return "Hello $name"
    }

    @JsonRpcMethod("HellProducer")
    open fun HelloProducer(name: String): String {
        return "Hello"
    }

    @JsonRpcMethod("TrueProducer")
    open fun TrueProducer(message: String): Unit {
        println("Message: $message")
    }

    @JsonRpcMethod("")
    open fun DefaultNameMethod(param: String): String {
        return "Result: $param"
    }
}