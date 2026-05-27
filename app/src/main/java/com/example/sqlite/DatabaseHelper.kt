package com.example.sqlite

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        private const val NOMBRE_BD = "agenda.db"
        private const val VERSION_BD = 2

        const val TABLA = "contactos"
        const val COL_ID = "id"
        const val COL_NOMBRE = "nombre"
        const val COL_TELEFONO = "telefono"
        const val COL_CORREO = "correo"
        const val COL_CATEGORIA = "categoria"
        const val COL_FAVORITO = "favorito"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOMBRE TEXT NOT NULL,
                $COL_TELEFONO TEXT,
                $COL_CORREO TEXT,
                $COL_CATEGORIA TEXT DEFAULT 'Personal',
                $COL_FAVORITO INTEGER DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Migración no destructiva: añadimos las columnas nuevas si venimos de v1.
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE $TABLA ADD COLUMN $COL_CATEGORIA TEXT DEFAULT 'Personal'")
            db.execSQL("ALTER TABLE $TABLA ADD COLUMN $COL_FAVORITO INTEGER DEFAULT 0")
        }
    }

    // CREATE
    fun insertar(contacto: Contacto): Long {
        val db = writableDatabase
        val id = db.insert(TABLA, null, valoresDe(contacto))
        db.close()
        return id
    }

    // READ: todos los contactos (favoritos primero, luego por nombre),
    // filtrando opcionalmente por texto en nombre/teléfono/correo.
    fun obtenerTodos(filtro: String = ""): List<Contacto> {
        val lista = mutableListOf<Contacto>()
        val db = readableDatabase
        val cursor: Cursor = if (filtro.isBlank()) {
            db.query(TABLA, null, null, null, null, null, "$COL_FAVORITO DESC, $COL_NOMBRE COLLATE NOCASE ASC")
        } else {
            val like = "%$filtro%"
            db.query(
                TABLA, null,
                "$COL_NOMBRE LIKE ? OR $COL_TELEFONO LIKE ? OR $COL_CORREO LIKE ?",
                arrayOf(like, like, like),
                null, null, "$COL_FAVORITO DESC, $COL_NOMBRE COLLATE NOCASE ASC"
            )
        }
        cursor.use {
            while (it.moveToNext()) lista.add(leerFila(it))
        }
        db.close()
        return lista
    }

    // UPDATE
    fun actualizar(contacto: Contacto): Int {
        val db = writableDatabase
        val filas = db.update(TABLA, valoresDe(contacto), "$COL_ID = ?", arrayOf(contacto.id.toString()))
        db.close()
        return filas
    }

    // Alterna el estado "favorito" de un contacto.
    fun alternarFavorito(contacto: Contacto): Int {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_FAVORITO, if (contacto.favorito) 0 else 1)
        }
        val filas = db.update(TABLA, valores, "$COL_ID = ?", arrayOf(contacto.id.toString()))
        db.close()
        return filas
    }

    // DELETE
    fun eliminar(id: Int): Int {
        val db = writableDatabase
        val filas = db.delete(TABLA, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return filas
    }

    // Número total de contactos (consulta de agregación SQL).
    fun contar(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLA", null)
        val total = if (cursor.moveToFirst()) cursor.getInt(0) else 0
        cursor.close()
        db.close()
        return total
    }

    private fun valoresDe(c: Contacto) = ContentValues().apply {
        put(COL_NOMBRE, c.nombre)
        put(COL_TELEFONO, c.telefono)
        put(COL_CORREO, c.correo)
        put(COL_CATEGORIA, c.categoria)
        put(COL_FAVORITO, if (c.favorito) 1 else 0)
    }

    private fun leerFila(c: Cursor) = Contacto(
        id = c.getInt(c.getColumnIndexOrThrow(COL_ID)),
        nombre = c.getString(c.getColumnIndexOrThrow(COL_NOMBRE)),
        telefono = c.getString(c.getColumnIndexOrThrow(COL_TELEFONO)) ?: "",
        correo = c.getString(c.getColumnIndexOrThrow(COL_CORREO)) ?: "",
        categoria = c.getString(c.getColumnIndexOrThrow(COL_CATEGORIA)) ?: Categoria.PERSONAL.etiqueta,
        favorito = c.getInt(c.getColumnIndexOrThrow(COL_FAVORITO)) == 1
    )
}
