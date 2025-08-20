package xyz.crearts.iot.registry.service

import org.springframework.stereotype.Service
import xyz.crearts.iot.registry.rpc.annotation.JsonRpcMethod

data class RegistryDTO(val id: Int, val name: String)

/**
 * @author ivan.kishchenko
 * email ivan.kishchenko@lazada.com
 */
@Service
class RegistryList {

    @JsonRpcMethod("registry.list")
    fun list(): Collection<RegistryDTO> {
        return listOf(
            RegistryDTO(1, "Hello"),
            RegistryDTO(2, "World")
        )
    }
}