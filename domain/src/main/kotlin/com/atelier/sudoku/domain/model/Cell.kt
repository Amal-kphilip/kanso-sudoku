package com.atelier.sudoku.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CellPosition(
    val row: Int,
    val col: Int
) {
    init {
        require(row in 0..8 && col in 0..8) {
            "CellPosition out of 9x9 bounds: ($row, $col)"
        }
    }

    val index: Int get() = row * 9 + col
    val box: Int get() = (row / 3) * 3 + (col / 3)
    val label: String get() = "R${row + 1}C${col + 1}"

    fun sharesPeerUnitWith(other: CellPosition): Boolean {
        if (this == other) return false
        return row == other.row || col == other.col || box == other.box
    }

    companion object {
        fun fromIndex(index: Int): CellPosition = CellPosition(index / 9, index % 9)

        val ALL: List<CellPosition> = List(81) { fromIndex(it) }
    }
}

/**
 * Zero-allocation 9-bit bitmask helpers for pencil marks (digits 1..9 stored in bits 0..8).
 */
object NotesMask {
    const val EMPTY: Int = 0
    const val ALL_DIGITS: Int = 0x1FF // 9 bits set

    fun bitFor(digit: Int): Int {
        require(digit in 1..9) { "Digit must be in 1..9, got $digit" }
        return 1 shl (digit - 1)
    }

    fun has(mask: Int, digit: Int): Boolean =
        digit in 1..9 && (mask and (1 shl (digit - 1))) != 0

    fun toggle(mask: Int, digit: Int): Int =
        mask xor bitFor(digit)

    fun with(mask: Int, digit: Int): Int =
        mask or bitFor(digit)

    fun without(mask: Int, digit: Int): Int =
        mask and bitFor(digit).inv()

    fun count(mask: Int): Int = Integer.bitCount(mask and ALL_DIGITS)

    fun toDigits(mask: Int): List<Int> {
        if (mask == 0) return emptyList()
        val result = ArrayList<Int>(Integer.bitCount(mask))
        for (d in 1..9) {
            if (has(mask, d)) result.add(d)
        }
        return result
    }

    fun fromDigits(digits: Iterable<Int>): Int {
        var mask = 0
        for (d in digits) {
            if (d in 1..9) mask = mask or bitFor(d)
        }
        return mask
    }
}

@Serializable
data class Cell(
    val position: CellPosition,
    val value: Int = 0,
    val isGiven: Boolean = false,
    val notesMask: Int = NotesMask.EMPTY,
    val isConflict: Boolean = false
) {
    val isEmpty: Boolean get() = value == 0
    val hasNotes: Boolean get() = value == 0 && notesMask != NotesMask.EMPTY

    fun hasNote(digit: Int): Boolean = NotesMask.has(notesMask, digit)
}
