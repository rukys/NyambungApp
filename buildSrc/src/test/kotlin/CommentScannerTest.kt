import org.junit.Assert.assertEquals
import org.junit.Test

class CommentScannerTest {
    @Test
    fun `line comment is reported with its line number`() {
        val sourceText = "val first = 1\nval second = 2 // note\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.KOTLIN).commentLineNumbers()

        assertEquals(listOf(2), commentLines)
    }

    @Test
    fun `block comment and kdoc are reported`() {
        val sourceText = "/** doc */\nfun run() {}\n/* block\n spans */\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.KOTLIN).commentLineNumbers()

        assertEquals(listOf(1, 3), commentLines)
    }

    @Test
    fun `comment markers inside strings are ignored`() {
        val sourceText = "val url = \"https://example.com\"\nval glob = \"**/*.kt\"\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.KOTLIN).commentLineNumbers()

        assertEquals(emptyList<Int>(), commentLines)
    }

    @Test
    fun `comment markers inside raw strings are ignored`() {
        val sourceText = "val text = \"\"\"\n// not a comment\n\"\"\"\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.KOTLIN).commentLineNumbers()

        assertEquals(emptyList<Int>(), commentLines)
    }

    @Test
    fun `escaped quote does not end the string`() {
        val sourceText = "val text = \"say \\\"//hi\\\"\"\nval slash = '/'\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.KOTLIN).commentLineNumbers()

        assertEquals(emptyList<Int>(), commentLines)
    }

    @Test
    fun `comment after a string on the same line is reported`() {
        val sourceText = "val text = \"value\" // trailing\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.KOTLIN).commentLineNumbers()

        assertEquals(listOf(1), commentLines)
    }

    @Test
    fun `backtick test name with slashes is ignored`() {
        val sourceText = "fun `input // output`() {}\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.KOTLIN).commentLineNumbers()

        assertEquals(emptyList<Int>(), commentLines)
    }

    @Test
    fun `c comment is reported and c string is ignored`() {
        val sourceText = "const char *path = \"a//b\";\nint value = 1; /* note */\n"

        val commentLines = CommentScanner(sourceText, SourceSyntax.C).commentLineNumbers()

        assertEquals(listOf(2), commentLines)
    }
}
