package xyz.crearts.iot.registry.rpc.annotation

import org.springframework.beans.factory.config.BeanPostProcessor
import org.springframework.stereotype.Component
import xyz.crearts.iot.registry.rpc.dispatcher.JsonRpcDispatcher
import xyz.crearts.iot.registry.rpc.handler.JsonRpcHandlers
import xyz.crearts.iot.registry.rpc.model.JsonRpcRequest
import java.lang.reflect.Method

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class JsonRpcMethod(val name: String = "")

@Component
class JsonRpcMethodAnnotationProcessor(private val dispatcher: JsonRpcDispatcher) : BeanPostProcessor {
    override fun postProcessAfterInitialization(bean: Any, beanName: String): Any {
        // Ищем аннотации над методами и создаем обработчики
        bean.javaClass.declaredMethods
            .filter { it.isAnnotationPresent(JsonRpcMethod::class.java) }
            .forEach { method ->
                val annotation = method.getAnnotation(JsonRpcMethod::class.java)
                val methodName = annotation.name.ifBlank { "${bean.javaClass.simpleName}.${method.name}" }

                val handler = with(method) {
                    when {
                        parameterCount == 0 && hasReturnType() ->
                            JsonRpcHandlers.consumer() { invoke(bean) as Any }

                        parameterCount > 0 && hasReturnType() ->
                            JsonRpcHandlers.function() { arg: Any -> invoke(bean, arg) as Any }

                        parameterCount > 0 ->
                            JsonRpcHandlers.producer() { arg: Any -> invoke(bean, arg) as Unit }

                        else ->
                            JsonRpcHandlers.consumer() {
                                invoke(bean)
                                "success"
                            }
                    }
                }

                dispatcher.register(methodName, handler)
            }
        return bean
    }

    // Проверка наличия возвращаемого значения
    private fun Method.hasReturnType(): Boolean =
        returnType != Void.TYPE && returnType != Unit::class.java
}