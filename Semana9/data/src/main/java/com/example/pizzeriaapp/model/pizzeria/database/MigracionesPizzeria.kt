
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object MigracionesPizzeria {

    // MIGRACIÓN DE VERSIÓN 1 A VERSIÓN 2
    val MIGRATION_1_2 = object : Migration(1, 2) {

        override fun migrate(db: SupportSQLiteDatabase) {

            // CREAR TABLA DE REPARTIDORES
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `repartidores` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `nombre` TEXT NOT NULL,
                    `telefono` TEXT NOT NULL,
                    `disponible` INTEGER NOT NULL
                )
                """.trimIndent()
            )

            // CREAR TABLA DE PEDIDOS
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `pedidos` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `clienteId` INTEGER NOT NULL,
                    `tipoPizza` TEXT NOT NULL,
                    `ingredientes` TEXT NOT NULL,
                    `tamano` TEXT NOT NULL,
                    `cantidad` INTEGER NOT NULL,
                    `preferenciasEntrega` TEXT NOT NULL,
                    `repartidorId` INTEGER,
                    `estado` TEXT NOT NULL,
                    `fechaCreacion` INTEGER NOT NULL,
                    `fechaActualizacion` INTEGER NOT NULL,
                    FOREIGN KEY(`clienteId`)
                        REFERENCES `clientes`(`id`)
                        ON UPDATE NO ACTION
                        ON DELETE RESTRICT
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS
                `index_pedidos_clienteId`
                ON `pedidos` (`clienteId`)
                """.trimIndent()
            )

            // CREAR TABLA DEL HISTORIAL
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `historial_pedidos` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `pedidoId` INTEGER NOT NULL,
                    `estadoAnterior` TEXT,
                    `estadoNuevo` TEXT NOT NULL,
                    `fechaCambio` INTEGER NOT NULL,
                    `responsable` TEXT NOT NULL,
                    `observaciones` TEXT NOT NULL,
                    FOREIGN KEY(`pedidoId`)
                        REFERENCES `pedidos`(`id`)
                        ON UPDATE NO ACTION
                        ON DELETE CASCADE
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS
                `index_historial_pedidos_pedidoId`
                ON `historial_pedidos` (`pedidoId`)
                """.trimIndent()
            )
        }
    }

    // MIGRACIÓN DE VERSIÓN 2 A VERSIÓN 3
    val MIGRATION_2_3 = object : Migration(2, 3) {

        override fun migrate(db: SupportSQLiteDatabase) {

            // CREAR TABLA DE USUARIOS
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `usuarios` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `nombre` TEXT NOT NULL,
                    `correo` TEXT NOT NULL,
                    `contrasenaHash` TEXT NOT NULL,
                    `contrasenaSalt` TEXT NOT NULL,
                    `recuperacionHash` TEXT NOT NULL,
                    `recuperacionSalt` TEXT NOT NULL,
                    `rol` TEXT NOT NULL,
                    `clienteId` INTEGER,
                    `fechaRegistro` INTEGER NOT NULL
                )
                """.trimIndent()
            )

            // EVITAR CORREOS DUPLICADOS
            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS
                `index_usuarios_correo`
                ON `usuarios` (`correo`)
                """.trimIndent()
            )
        }
    }

    // MIGRACIÓN DE VERSIÓN 3 A VERSIÓN 4
    val MIGRATION_3_4 = object : Migration(3, 4) {

        override fun migrate(db: SupportSQLiteDatabase) {

            // CREAR TABLA DE PROMOCIONES
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `promociones` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `titulo` TEXT NOT NULL,
                    `descripcion` TEXT NOT NULL,
                    `descuentoPorcentaje` INTEGER NOT NULL,
                    `activa` INTEGER NOT NULL,
                    `fechaCreacion` INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
    }

}
