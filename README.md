# JSON-RPC Package Documentation

## Overview
This package provides a complete implementation of JSON-RPC 2.0 protocol with support for both HTTP and WebSocket transports. It includes automatic method registration through annotations and flexible handler creation.

## Package Structure
```
rpc/
├── annotation/     # JSON-RPC method annotation and processor
├── controller/     # HTTP REST controller for JSON-RPC
├── dispatcher/     # Request dispatcher and method registry
├── handler/        # Handler interfaces and factory methods
├── model/          # Data models for requests and responses
└── websocket/      # WebSocket support for JSON-RPC
```

## Core Components

### 1. Models (rpc.model)
- `JsonRpcRequest` - Represents a JSON-RPC request with id, method, and params
- `JsonRpcResponse` - Represents a JSON-RPC response with result or error
- `JsonRpcError` - Sealed class for standardized JSON-RPC errors

### 2. Handlers (rpc.handler)
- `JsonRpcHandler` - Interface for executing JSON-RPC requests
- `JsonRpcHandlers` - Factory object with methods to create different types of handlers:
  - `consumer()` - Methods without parameters that return a value
  - `function()` - Methods with parameters that return a value
  - `producer()` - Methods with parameters that don't return a value (void/Unit)

### 3. Dispatcher (rpc.dispatcher)
- `JsonRpcDispatcher` - Central component that manages method registration and dispatches requests to appropriate handlers

### 4. Annotations (rpc.annotation)
- `@JsonRpcMethod` - Annotation to mark methods as JSON-RPC endpoints
- `JsonRpcMethodAnnotationProcessor` - Automatically registers annotated methods with the dispatcher

### 5. Transport Layers

#### HTTP Controller (rpc.controller)
- `JsonRpcController` - REST controller that handles HTTP JSON-RPC requests
- Endpoint: `POST /rpc`
- Supports both single requests and batch requests

#### WebSocket Handler (rpc.websocket)
- `JsonRpcWebSocketHandler` - Handles WebSocket JSON-RPC connections
- `WebSocketConfig` - Configuration for WebSocket endpoint
- Endpoint: `ws://host:port/ws-rpc`
- Supports both single requests and batch requests
- Includes notification support

## Usage

### 1. Creating JSON-RPC Methods
```kotlin
@Service
class MyService {
    @JsonRpcMethod("my.method")
    fun myMethod(param: String): String {
        return "Hello, $param!"
    }
}
```

### 2. Manual Handler Registration
```kotlin
val dispatcher = JsonRpcDispatcher()
val handler = JsonRpcHandlers.function<String, String> { param -> 
    "Hello, $param!" 
}
dispatcher.register("my.method", handler)
```

### 3. HTTP Requests
Send POST requests to `/rpc` endpoint with JSON-RPC formatted body.

### 4. WebSocket Connections
Connect to `ws://host:port/ws-rpc` endpoint for real-time communication.

## Error Codes
- `-32700` - Parse error
- `-32600` - Invalid request
- `-32601` - Method not found
- `-32602` - Invalid params
- `-32603` - Internal error

## Testing
Unit tests are available in `src/test/kotlin/xyz/crearts/iot/registry/rpc/` directory for each component.
