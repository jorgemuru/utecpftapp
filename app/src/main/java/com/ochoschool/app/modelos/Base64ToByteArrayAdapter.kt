package com.ochoschool.app.modelos

import android.util.Base64
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter

class Base64ToByteArrayAdapter : TypeAdapter<ByteArray>() {
    override fun write(out: JsonWriter, value: ByteArray?) {
        if (value == null) {
            out.nullValue()
        } else {
            val base64 = Base64.encodeToString(value, Base64.NO_WRAP)
            out.value(base64)
        }
    }

    override fun read(`in`: JsonReader): ByteArray {
        val base64 = `in`.nextString()

        // Maneja el caso de cadenas vacías o nulas
        if (base64.isNullOrEmpty()) {
            return ByteArray(0) // Devuelve un array vacío
        }

        return Base64.decode(base64, Base64.NO_WRAP)
    }

}//fin clase