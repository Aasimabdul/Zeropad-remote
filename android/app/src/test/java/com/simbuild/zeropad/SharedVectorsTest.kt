package com.simbuild.zeropad

import java.io.File
import java.util.Base64
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

/** Signs exactly what protocol/test-vectors.json says. The receiver repository (zeropad) checks the same file. */
class SharedVectorsTest {
    private fun vectors(): JSONObject {
        val file = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "protocol/test-vectors.json") }
            .first { it.exists() }
        return JSONObject(file.readText())
    }

    @Test fun pinExpandsToTheDocumentedKey() {
        val doc = vectors()
        val key = Protocol.pairingSecret(doc.getString("pin"))
        assertEquals(doc.getString("keyHex"), key.joinToString("") { "%02x".format(it) })
    }

    @Test fun envelopeSigningMatchesEveryValidVector() {
        val doc = vectors()
        val key = Protocol.pairingSecret(doc.getString("pin"))
        val valid = doc.getJSONArray("valid")
        for (i in 0 until valid.length()) {
            val env = valid.getJSONObject(i).getJSONObject("envelope")
            val payloadJson = String(Base64.getDecoder().decode(env.getString("payload")), Charsets.UTF_8)
            val rebuilt = JSONObject(Protocol.envelope(key, env.getString("session"), env.getLong("sentAt"), payloadJson))
            assertEquals(env.getString("payload"), rebuilt.getString("payload"))
            assertEquals(env.getString("mac"), rebuilt.getString("mac"))
        }
    }
}
