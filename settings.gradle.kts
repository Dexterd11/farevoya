rootProject.name = "farevoya-platform"

include(
    ":services:search-service",
    ":services:chat-adapter",
    ":services:conversation-service",
    ":services:monitoring-service",
    ":services:smm-adapter",
    ":services:user-service",
    ":services:deals-service",
    ":services:notification-service"
)

project(":services:search-service").projectDir = file("services/search-service")
project(":services:chat-adapter").projectDir = file("services/chat-adapter")
project(":services:conversation-service").projectDir = file("services/conversation-service")
project(":services:monitoring-service").projectDir = file("services/monitoring-service")
project(":services:smm-adapter").projectDir = file("services/smm-adapter")
project(":services:user-service").projectDir = file("services/user-service")
project(":services:deals-service").projectDir = file("services/deals-service")
project(":services:notification-service").projectDir = file("services/notification-service")
