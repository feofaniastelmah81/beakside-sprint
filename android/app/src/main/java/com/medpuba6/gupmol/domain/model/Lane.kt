package com.medpuba6.gupmol.domain.model

enum class Lane {
    LEFT,
    RIGHT;

    fun opposite(): Lane = if (this == LEFT) RIGHT else LEFT

    fun index(): Int = if (this == LEFT) 0 else 1
}
