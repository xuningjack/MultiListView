package com.example.multilistview.domain

data class CatalogNode(
    val id: String,
    val name: String,
    val sortLetter: String,
    val children: List<CatalogNode> = emptyList(),
)
