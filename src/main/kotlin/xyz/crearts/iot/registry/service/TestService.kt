package xyz.crearts.iot.registry.service

import org.springframework.stereotype.Service
import xyz.crearts.iot.registry.rpc.annotation.JsonRpcMethod

@Service
class TestService {
    @JsonRpcMethod("")
    fun testMethod(): String {
        return "Test method executed"
    }
    
    @JsonRpcMethod("")
    fun anotherMethod(param: String): String {
        return "Another method executed with param: $param"
    }
}