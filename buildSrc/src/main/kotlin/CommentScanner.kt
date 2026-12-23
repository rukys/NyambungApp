class CommentScanner(
    private val sourceText: String,
    private val syntax: SourceSyntax,
) {
    private var position = 0
    private var lineNumber = 1
    private val commentLineNumbers = mutableListOf<Int>()

    fun commentLineNumbers(): List<Int> {
        while (hasMoreCharacters()) {
            scanNextToken()
        }
        return commentLineNumbers.distinct()
    }

    private fun scanNextToken() {
        when {
            startsWith(LINE_COMMENT_START) -> recordCommentUntil(LINE_BREAK)
            startsWith(BLOCK_COMMENT_START) -> recordCommentUntil(BLOCK_COMMENT_END)
            isKotlin() && startsWith(RAW_STRING_DELIMITER) -> skipRawString()
            currentCharacter() == STRING_DELIMITER -> skipQuoted(STRING_DELIMITER)
            currentCharacter() == CHARACTER_DELIMITER -> skipQuoted(CHARACTER_DELIMITER)
            isKotlin() && currentCharacter() == BACKTICK_DELIMITER -> skipQuoted(BACKTICK_DELIMITER)
            else -> advance()
        }
    }

    private fun recordCommentUntil(terminator: String) {
        commentLineNumbers.add(lineNumber)
        while (hasMoreCharacters() && !startsWith(terminator)) {
            advance()
        }
        repeat(terminator.length) { advance() }
    }

    private fun skipRawString() {
        repeat(RAW_STRING_DELIMITER.length) { advance() }
        while (hasMoreCharacters() && !startsWith(RAW_STRING_DELIMITER)) {
            advance()
        }
        repeat(RAW_STRING_DELIMITER.length) { advance() }
    }

    private fun skipQuoted(delimiter: Char) {
        advance()
        while (hasMoreCharacters()) {
            val character = currentCharacter()
            if (character == LINE_BREAK.single()) return
            advance()
            if (character == delimiter) return
            if (character == ESCAPE_CHARACTER) advance()
        }
    }

    private fun advance() {
        if (!hasMoreCharacters()) return
        if (currentCharacter() == LINE_BREAK.single()) lineNumber++
        position++
    }

    private fun isKotlin(): Boolean = syntax == SourceSyntax.KOTLIN

    private fun hasMoreCharacters(): Boolean = position < sourceText.length

    private fun currentCharacter(): Char = sourceText[position]

    private fun startsWith(token: String): Boolean = sourceText.startsWith(token, position)

    private companion object {
        const val LINE_COMMENT_START = "//"
        const val BLOCK_COMMENT_START = "/*"
        const val BLOCK_COMMENT_END = "*/"
        const val RAW_STRING_DELIMITER = "\"\"\""
        const val LINE_BREAK = "\n"
        const val STRING_DELIMITER = '"'
        const val CHARACTER_DELIMITER = '\''
        const val BACKTICK_DELIMITER = '`'
        const val ESCAPE_CHARACTER = '\\'
    }
}
