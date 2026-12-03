package com.baghammai.rivatask.domain.model

enum class TaskSortMode(val label: String) {
    DUE_DATE("Due Date"),
    PRIORITY("Priority"),
    ALPHABET("A-Z"),
    RECENTLY_CREATED("Recently Created")
}

enum class TaskStatusFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed")
}
