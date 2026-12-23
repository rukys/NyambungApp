enum class SourceSyntax {
    KOTLIN,
    C,
    ;

    companion object {
        private val kotlinExtensions = setOf("kt", "kts")
        private val cExtensions = setOf("c", "cpp", "h")

        fun forExtensionOrNull(extension: String): SourceSyntax? =
            when (extension) {
                in kotlinExtensions -> KOTLIN
                in cExtensions -> C
                else -> null
            }
    }
}
