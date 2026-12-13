
package com.example.pizzeriaapp

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.pizzeriaapp.model.ContenedorVeterinaria

class ConsultasContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY =
            "com.example.pizzeriaapp.consultas"

        val CONTENT_URI: Uri =
            Uri.parse("content://$AUTHORITY/consultas")

        private const val LISTA = 1
        private const val DETALLE = 2

        private val COLUMNAS = arrayOf(
            "_id",
            "fecha",
            "estado"
        )
    }

    private val uriMatcher =
        UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "consultas", LISTA)
            addURI(AUTHORITY, "consultas/#", DETALLE)
        }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {

        require(
            selection == null &&
                    selectionArgs == null &&
                    sortOrder == null
        ) {
            "Esta versión solo admite consultas sin filtros."
        }

        val columnasSolicitadas =
            projection ?: COLUMNAS

        require(
            columnasSolicitadas.all { it in COLUMNAS }
        ) {
            "Se solicitó una columna no permitida."
        }

        val consultas =
            ContenedorVeterinaria.consultas.obtenerConsultas()

        val registros = when (uriMatcher.match(uri)) {

            LISTA -> consultas

            DETALLE -> {
                val id = uri.lastPathSegment?.toIntOrNull()
                    ?: throw IllegalArgumentException(
                        "Identificador inválido."
                    )

                consultas.filter { it.id == id }
            }

            else -> throw IllegalArgumentException(
                "URI no reconocida: $uri"
            )
        }

        val cursor = MatrixCursor(columnasSolicitadas)

        registros.forEach { consulta ->
            val fila = arrayOfNulls<Any>(columnasSolicitadas.size)

            columnasSolicitadas.forEachIndexed { indice, columna ->
                fila[indice] = when (columna) {
                    "_id" -> consulta.id
                    "fecha" -> consulta.fecha.toString()
                    "estado" -> consulta.estado
                    else -> null
                }
            }

            cursor.addRow(fila)
        }

        return cursor
    }

    override fun getType(uri: Uri): String {
        return when (uriMatcher.match(uri)) {

            LISTA ->
                "vnd.android.cursor.dir/vnd.$AUTHORITY.consulta"

            DETALLE ->
                "vnd.android.cursor.item/vnd.$AUTHORITY.consulta"

            else -> throw IllegalArgumentException(
                "URI no reconocida: $uri"
            )
        }
    }

    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri? {
        throw UnsupportedOperationException(
            "El proveedor es de solo lectura."
        )
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException(
            "El proveedor es de solo lectura."
        )
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException(
            "El proveedor es de solo lectura."
        )
    }
}
