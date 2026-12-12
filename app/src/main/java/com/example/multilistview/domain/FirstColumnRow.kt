package com.example.multilistview.domain

sealed interface FirstColumnRow {
    val key: String

    data class Header(val letter: String) : FirstColumnRow {
        override val key: String = "header-$letter"
    }

    data class Entry(val node: CatalogNode) : FirstColumnRow {
        override val key: String = node.id
    }
}

fun firstColumnRows(nodes: List<CatalogNode>): List<FirstColumnRow> {
    val rows = mutableListOf<FirstColumnRow>()
    var previousLetter = ""
    for (node in nodes) {
        if (node.sortLetter != previousLetter) {
            rows += FirstColumnRow.Header(node.sortLetter)
            previousLetter = node.sortLetter
        }
        rows += FirstColumnRow.Entry(node)
    }
    return rows
}
