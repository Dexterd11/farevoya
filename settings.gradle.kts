rootProject.name = "farevoya-platform"

include(
    ":services:search-service",
    ":services:chat-adapter",
    ":services:ai-service",
    ":services:affiliate-service",
    ":services:smm-adapter",
    ":services:notification-service"
)

project(":services:search-service").projectDir = file("services/search-service")
project(":services:chat-adapter").projectDir = file("services/chat-adapter")
project(":services:affiliate-service").projectDir = file("services/affiliate-service")
project(":services:smm-adapter").projectDir = file("services/smm-adapter")
project(":services:notification-service").projectDir = file("services/notification-service")
