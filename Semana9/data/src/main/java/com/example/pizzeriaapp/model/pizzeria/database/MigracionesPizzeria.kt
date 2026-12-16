
package com.example.pizzeriaapp.model.pizzeria.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object MigracionesPizzeria {

    val MIGRATION_1_2 = object : Migration(1, 2) {

        override fun migrate(db: SupportSQLiteDatabase) {

            // 1. Crear tabla de repartidores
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

            // 2. Crear tabla de pedidos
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

            // Índice para consultar pedidos de un cliente
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS
                `index_pedidos_clienteId`
                ON `pedidos` (`clienteId`)
                """.trimIndent()
            )

            // 3. Crear tabla de historial de pedidos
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

            // Índice para consultar el historial de un pedido
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS
                `index_historial_pedidos_pedidoId`
                ON `historial_pedidos` (`pedidoId`)
                """.trimIndent()
            )
        }
    }
}
