package com.vocoinvo.nolcano.util

import android.util.Base64
import javax.inject.Inject

class ConfigResolver @Inject constructor() {
    fun resolve(data: String): String {
        val decodedBytes = Base64.decode(data, Base64.DEFAULT)
        return String(decodedBytes, Charsets.UTF_8)
    }
}
