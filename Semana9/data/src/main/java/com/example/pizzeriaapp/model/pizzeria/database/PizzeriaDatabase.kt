
package com.example.pizzeriaapp.model.pizzeria.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClienteEntity::class,
        PedidoEntity::class,
        RepartidorEntity::class,
        HistorialPedidoEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PizzeriaDatabase : RoomDatabase() {

    // DAO de clientes
    abstract fun clienteDao(): ClienteDao

    // DAO de pedidos
    abstract fun pedidoDao(): PedidoDao

    // DAO de repartidores
    abstract fun repartidorDao(): RepartidorDao

    // DAO del historial
    abstract fun historialPedidoDao(): HistorialPedidoDao

    companion object {

        @Volatile
        private var INSTANCE: PizzeriaDatabase? = null

        fun obtenerInstancia(context: Context): PizzeriaDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PizzeriaDatabase::class.java,
                    "pizzeria_database"
                )
                    // Migración de versión 1 a versión 2
                    .addMigrations(
                        MigracionesPizzeria.MIGRATION_1_2
                    )
                    .build()
                    .also { baseDeDatos ->
                        INSTANCE = baseDeDatos
                    }
            }
        }
    }
}
