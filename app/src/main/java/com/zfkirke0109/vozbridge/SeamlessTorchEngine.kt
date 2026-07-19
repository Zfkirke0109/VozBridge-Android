package com.zfkirke0109.vozbridge

import org.pytorch.IValue
import org.pytorch.LiteModuleLoader
import org.pytorch.Module
import org.pytorch.Tensor
import java.io.File

class SeamlessTorchEngine(modelFile: File) {
    private val module: Module = LiteModuleLoader.load(modelFile.absolutePath)

    @Synchronized
    fun translatePortugueseToEnglish(samples: FloatArray): String {
        require(samples.isNotEmpty()) { "Cannot translate an empty audio chunk." }

        val firstAttempt = runCatching { forward(samples, longArrayOf(samples.size.toLong())) }
        val output = firstAttempt.getOrElse { firstError ->
            runCatching { forward(samples, longArrayOf(1L, samples.size.toLong())) }
                .getOrElse { secondError ->
                    secondError.addSuppressed(firstError)
                    throw secondError
                }
        }

        return findFirstString(output)?.trim()
            ?: error("The model returned no text value that this V1 adapter understands.")
    }

    private fun forward(samples: FloatArray, shape: LongArray): IValue {
        val tensor = Tensor.fromBlob(samples, shape)
        return module.forward(IValue.from(tensor), IValue.from("eng"))
    }

    private fun findFirstString(value: IValue, depth: Int = 0): String? {
        if (depth > 8) return null
        if (value.isString) return value.toStr()
        if (value.isTuple) {
            for (nested in value.toTuple()) {
                val text = findFirstString(nested, depth + 1)
                if (!text.isNullOrBlank()) return text
            }
        }
        return null
    }
}
