package com.example.multilistview

import com.example.multilistview.domain.CatalogNode
import com.example.multilistview.domain.FirstColumnRow
import com.example.multilistview.domain.firstColumnRows
import com.example.multilistview.domain.sortedForFirstColumn
import org.junit.Assert.assertEquals
import org.junit.Test

class SortOrderTest {
    @Test
    fun hashLetterSortsAfterLetters() {
        val sorted = listOf(
            CatalogNode("1", "其他", "#"),
            CatalogNode("2", "Beauty", "B"),
        ).sortedForFirstColumn()

        assertEquals(listOf("Beauty", "其他"), sorted.map { it.name })
    }

    @Test
    fun sameLetterKeepsOriginalOrder() {
        val sorted = listOf(
            CatalogNode("1", "Shopping", "S"),
            CatalogNode("2", "Sport", "S"),
            CatalogNode("3", "Fun", "F"),
        ).sortedForFirstColumn()

        assertEquals(listOf("Fun", "Shopping", "Sport"), sorted.map { it.name })
    }

    @Test
    fun sectionHeaderInsertedWhenLetterChanges() {
        val rows = firstColumnRows(
            listOf(
                CatalogNode("1", "Beauty", "B"),
                CatalogNode("2", "Car", "C"),
                CatalogNode("3", "Child", "C"),
            ),
        )

        assertEquals(
            listOf("B", "Beauty", "C", "Car", "Child"),
            rows.map { row ->
                when (row) {
                    is FirstColumnRow.Header -> row.letter
                    is FirstColumnRow.Entry -> row.node.name
                }
            },
        )
    }

    @Test
    fun rowKeysStayUnique() {
        val rows = firstColumnRows(
            listOf(
                CatalogNode("1", "Beauty", "B"),
                CatalogNode("2", "Car", "C"),
                CatalogNode("3", "Child", "C"),
            ),
        )

        assertEquals(rows.size, rows.map { it.key }.toSet().size)
    }
}
