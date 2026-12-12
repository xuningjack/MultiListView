package com.example.multilistview.ui

import androidx.lifecycle.ViewModel
import com.example.multilistview.data.SampleCatalog
import com.example.multilistview.domain.CatalogNode
import com.example.multilistview.domain.LinkageLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LinkageUiState(
    val level: LinkageLevel = LinkageLevel.Three,
    val roots: List<CatalogNode>,
    val selectedFirstId: String? = null,
    val selectedSecondId: String? = null,
    val selectedThirdId: String? = null,
    val showSecond: Boolean = false,
    val showThird: Boolean = false,
    val activeLetter: String? = null,
    val scrollLetter: String? = null,
    val scrollSerial: Int = 0,
    val announcement: List<String>? = null,
    val announcementSerial: Int = 0,
)

class LinkageViewModel : ViewModel() {
    private val _state = MutableStateFlow(LinkageUiState(roots = SampleCatalog.load()))
    val state: StateFlow<LinkageUiState> = _state.asStateFlow()

    fun setLevel(level: LinkageLevel) {
        _state.update { current ->
            if (current.level == level) {
                current
            } else {
                current.copy(
                    level = level,
                    selectedFirstId = null,
                    selectedSecondId = null,
                    selectedThirdId = null,
                    showSecond = false,
                    showThird = false,
                    activeLetter = null,
                    announcement = null,
                )
            }
        }
    }

    fun selectFirst(id: String) {
        _state.update { current ->
            if (current.roots.none { it.id == id }) {
                current
            } else {
                current.copy(
                    selectedFirstId = id,
                    selectedSecondId = null,
                    selectedThirdId = null,
                    showSecond = true,
                    showThird = false,
                )
            }
        }
    }

    fun selectSecond(id: String) {
        _state.update { current ->
            val first = current.roots.firstOrNull { it.id == current.selectedFirstId }
                ?: return@update current
            val second = first.children.firstOrNull { it.id == id } ?: return@update current
            val leaf = current.level == LinkageLevel.Two || second.children.isEmpty()
            if (leaf) {
                current.copy(
                    selectedSecondId = id,
                    selectedThirdId = null,
                    showThird = false,
                    announcement = listOf(first.name, second.name),
                    announcementSerial = current.announcementSerial + 1,
                )
            } else {
                current.copy(
                    selectedSecondId = id,
                    selectedThirdId = null,
                    showSecond = true,
                    showThird = true,
                )
            }
        }
    }

    fun selectThird(id: String) {
        _state.update { current ->
            val first = current.roots.firstOrNull { it.id == current.selectedFirstId }
                ?: return@update current
            val second = first.children.firstOrNull { it.id == current.selectedSecondId }
                ?: return@update current
            val third = second.children.firstOrNull { it.id == id } ?: return@update current
            current.copy(
                selectedThirdId = id,
                announcement = listOf(first.name, second.name, third.name),
                announcementSerial = current.announcementSerial + 1,
            )
        }
    }

    fun focusLetter(letter: String) {
        _state.update { current ->
            if (current.activeLetter == letter && current.scrollLetter == letter) {
                current
            } else {
                current.copy(
                    activeLetter = letter,
                    scrollLetter = letter,
                    scrollSerial = current.scrollSerial + 1,
                )
            }
        }
    }

    fun releaseLetter() {
        _state.update { current -> current.copy(activeLetter = null) }
    }

    fun consumeAnnouncement() {
        _state.update { current -> current.copy(announcement = null) }
    }
}
