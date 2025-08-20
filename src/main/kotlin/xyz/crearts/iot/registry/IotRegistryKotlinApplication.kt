package xyz.crearts.iot.registry

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class IotRegistryKotlinApplication

fun main(args: Array<String>) {
    runApplication<IotRegistryKotlinApplication>(*args)
}
