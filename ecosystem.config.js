module.exports = {
  apps: [
    {
      name: "service-registry",
      script: "java",
      args: "-Xms64m -Xmx256m -jar service-registry/target/service-registry-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/service-registry-out.log",
      error_file: "./logs/service-registry-err.log",
      env: {
        PORT: 8761
      }
    },
    {
      name: "user-service",
      script: "java",
      args: "-Xms64m -Xmx256m -jar user-service/target/user-service-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/user-service-out.log",
      error_file: "./logs/user-service-err.log",
      env: {
        PORT: 8081
      }
    },
    {
      name: "product-service",
      script: "java",
      args: "-Xms64m -Xmx256m -jar product-service/target/product-service-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/product-service-out.log",
      error_file: "./logs/product-service-err.log",
      env: {
        PORT: 8082
      }
    },
    {
      name: "inventory-service",
      script: "java",
      args: "-Xms64m -Xmx256m -jar inventory-service/target/inventory-service-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/inventory-service-out.log",
      error_file: "./logs/inventory-service-err.log",
      env: {
        PORT: 8083
      }
    },
    {
      name: "cart-service",
      script: "java",
      args: "-Xms64m -Xmx256m -jar cart-service/target/cart-service-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/cart-service-out.log",
      error_file: "./logs/cart-service-err.log",
      env: {
        PORT: 8084
      }
    },
    {
      name: "order-service",
      script: "java",
      args: "-Xms64m -Xmx256m -jar order-service/target/order-service-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/order-service-out.log",
      error_file: "./logs/order-service-err.log",
      env: {
        PORT: 8085
      }
    },
    {
      name: "payment-service",
      script: "java",
      args: "-Xms64m -Xmx256m -jar payment-service/target/payment-service-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/payment-service-out.log",
      error_file: "./logs/payment-service-err.log",
      env: {
        PORT: 8086
      }
    },
    {
      name: "notification-service",
      script: "java",
      args: "-Xms64m -Xmx256m -jar notification-service/target/notification-service-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/notification-service-out.log",
      error_file: "./logs/notification-service-err.log",
      env: {
        PORT: 8087
      }
    },
    {
      name: "api-gateway",
      script: "java",
      args: "-Xms64m -Xmx256m -jar api-gateway/target/api-gateway-0.1.0-SNAPSHOT.jar",
      watch: false,
      autorestart: true,
      max_memory_restart: "350M",
      out_file: "./logs/api-gateway-out.log",
      error_file: "./logs/api-gateway-err.log",
      env: {
        PORT: 8080
      }
    }
  ]
};
