package com.example.multilistview.domain

object SortOrder {
    fun compareLetter(left: String, right: String): Int = when {
        left == "#" && right == "#" -> 0
        right == "#" -> -1
        left == "#" -> 1
        else -> left.compareTo(right)
    }
}

fun List<CatalogNode>.sortedForFirstColumn(): List<CatalogNode> =
    sortedWith { left, right -> SortOrder.compareLetter(left.sortLetter, right.sortLetter) }
