import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

abstract class CheckNoCommentsTask : DefaultTask() {
    @get:InputFiles
    @get:IgnoreEmptyDirectories
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceFiles: ConfigurableFileCollection

    @get:Internal
    abstract val rootDirectory: DirectoryProperty

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun checkNoComments() {
        val violationLines = sourceFiles.files
            .sortedBy { it.path }
            .flatMap { sourceFile -> violationLinesIn(sourceFile) }
        val report = reportFile.get().asFile
        report.parentFile.mkdirs()
        report.writeText(violationLines.joinToString(separator = "\n"))
        if (violationLines.isNotEmpty()) {
            throw GradleException(failureMessage(violationLines))
        }
    }

    private fun violationLinesIn(sourceFile: File): List<String> {
        val syntax = SourceSyntax.forExtensionOrNull(sourceFile.extension) ?: return emptyList()
        val relativePath = sourceFile.relativeTo(rootDirectory.get().asFile).invariantSeparatorsPath
        val sourceText = sourceFile.readText().replace(WINDOWS_LINE_BREAK, UNIX_LINE_BREAK)
        return CommentScanner(sourceText, syntax)
            .commentLineNumbers()
            .map { lineNumber -> "$relativePath:$lineNumber" }
    }

    private fun failureMessage(violationLines: List<String>): String =
        buildString {
            appendLine("Comments are not allowed (CODING_RULES.md section 1). Found ${violationLines.size}:")
            violationLines.forEach { appendLine("  $it") }
        }

    private companion object {
        const val WINDOWS_LINE_BREAK = "\r\n"
        const val UNIX_LINE_BREAK = "\n"
    }
}
