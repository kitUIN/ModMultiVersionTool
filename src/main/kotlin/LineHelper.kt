package io.github.kituin.modmultiversiontool

import io.github.kituin.modmultiversioninterpreter.Interpreter


class LineHelper {
    companion object {
        @JvmStatic
        fun isComment(line: String): String? = when {
            line.startsWith("//") -> "//"
            line.startsWith("#") -> "#"
            else -> null
        }


        @JvmStatic
        fun hasKey(line: String, key: Keys, unknownComment: Boolean = false): Boolean {
            val content = if (unknownComment) {
                val prefix = isComment(line) ?: return false
                line.removePrefix(prefix).trimStart()
            } else line
            return when (key) {
                Keys.ONEWAY -> content.takeWhile { !it.isWhitespace() } == key.value
                Keys.END_IF, Keys.ELSE, Keys.PRINT -> content.startsWith(key.value)
                else -> content.startsWith(key.value + " ")
            }
        }

        @JvmStatic
        fun replacement(line: String, key: Keys, replacementMap: Map<String, String>): String {
            var current = line.removePrefix(key.value).trimStart()
            replacementMap.forEach { (replaceKey, value) ->
                current = current.replace(replaceKey, value)
            }
            return current
        }

        @JvmStatic
        fun interpret(line: String, key: Keys, replacementMap: Map<String, String>): Boolean =
            Interpreter(line.removePrefix(key.value), replacementMap).interpret()

    }
}
