package com.ochoschool.app.modelos

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter

class JsonArrayToByteArrayAdapter : TypeAdapter<ByteArray>(){

    override fun write(out: JsonWriter, value: ByteArray?) {
        if (value == null) {
            out.nullValue()
        } else {
            out.beginArray()
            value.forEach { byte -> out.value(byte.toInt()) }
            out.endArray()
        }
    }

    override fun read(`in`: JsonReader): ByteArray {
        val list = mutableListOf<Int>()
        `in`.beginArray()
        while (`in`.hasNext()) {
            list.add(`in`.nextInt())
        }
        `in`.endArray()
        return list.map { it.toByte() }.toByteArray()
    }

}//fin clase